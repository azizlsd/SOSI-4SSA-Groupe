package com.sosi.bienetre.service;

import com.sosi.bienetre.client.UserClient;
import com.sosi.bienetre.client.UserDto;
import com.sosi.bienetre.dto.*;
import com.sosi.bienetre.entity.StressPrediction;
import com.sosi.bienetre.entity.UserWellbeingData;
import com.sosi.bienetre.entity.enums.Gender;
import com.sosi.bienetre.entity.enums.StressType;
import com.sosi.bienetre.exception.ResourceNotFoundException;
import com.sosi.bienetre.messaging.BienEtreEventPublisher;
import com.sosi.bienetre.messaging.RecommandationEvent;
import com.sosi.bienetre.repository.StressPredictionRepository;
import com.sosi.bienetre.repository.UserWellbeingDataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Logique du service bien-être.
 * Scénario : l'utilisateur remplit le questionnaire -> on complète son profil (Feign, User Service)
 * -> on enregistre ses réponses -> le StressPredictor analyse -> on enregistre la prédiction
 * -> on envoie les recommandations dans RabbitMQ (rappels) -> on renvoie le résultat.
 */
@Service
@Transactional
public class BienEtreService {

    private static final Logger log = LoggerFactory.getLogger(BienEtreService.class);

    /** Écart de score (sur 100) en dessous duquel on considère que le stress est stable. */
    static final double SEUIL_VARIATION = 5.0;

    private final UserWellbeingDataRepository questionnaireRepository;
    private final StressPredictionRepository predictionRepository;
    private final StressPredictor predictor;
    private final UserClient userClient;
    private final BienEtreEventPublisher publisher;

    public BienEtreService(UserWellbeingDataRepository questionnaireRepository,
                           StressPredictionRepository predictionRepository,
                           StressPredictor predictor,
                           UserClient userClient,
                           BienEtreEventPublisher publisher) {
        this.questionnaireRepository = questionnaireRepository;
        this.predictionRepository = predictionRepository;
        this.predictor = predictor;
        this.userClient = userClient;
        this.publisher = publisher;
    }

    /** Enregistre un questionnaire et renvoie l'analyse du stress. */
    public PredictionResponse soumettre(String userId, QuestionnaireRequest req) {
        UserWellbeingData data = req.versEntite();
        data.setUserId(userId);
        data.setCreatedAt(LocalDateTime.now());
        completerProfil(data);
        data = questionnaireRepository.save(data);

        StressPredictor.Resultat r = predictor.analyser(data);

        StressPrediction p = new StressPrediction();
        p.setUserId(userId);
        p.setWellbeingData(data);
        p.setPredictedStressType(r.type());
        p.setPredictedLabel(r.type().getLabel());
        p.setConfidenceScore(r.confiance());
        p.setScoreStress(r.scoreStress());
        p.setModelVersion(StressPredictor.MODEL_VERSION);
        p.setRecommendation(r.recommandationTexte());
        p.setCreatedAt(LocalDateTime.now());
        p = predictionRepository.save(p);

        publisher.publierRecommandation(new RecommandationEvent(p.getId(), userId, r.type().name(),
                r.type().getLabel(), r.scoreStress(), r.type() == StressType.DISTRESS, r.recommandations(),
                p.getCreatedAt()));

        log.info("Analyse {} pour {} : {} (score {}, confiance {})", p.getId(), userId, r.type(),
                r.scoreStress(), r.confiance());
        return PredictionResponse.from(p);
    }

    @Transactional(readOnly = true)
    public List<QuestionnaireResponse> mesQuestionnaires(String userId) {
        return questionnaireRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(QuestionnaireResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PredictionResponse> mesPredictions(String userId) {
        return predictionRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(PredictionResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PredictionResponse maDernierePrediction(String userId) {
        return predictionRepository.findFirstByUserIdOrderByCreatedAtDesc(userId)
                .map(PredictionResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Analyse de l'utilisateur", userId));
    }

    /** Évolution du score de stress, du plus ancien au plus récent, avec la tendance. */
    @Transactional(readOnly = true)
    public EvolutionResponse monEvolution(String userId) {
        List<StressPrediction> historique = new ArrayList<>(predictionRepository.findByUserIdOrderByCreatedAtDesc(userId));
        Collections.reverse(historique);
        List<EvolutionResponse.Point> points = historique.stream()
                .map(p -> new EvolutionResponse.Point(p.getCreatedAt(), p.getScoreStress(), p.getPredictedStressType()))
                .toList();
        if (points.size() < 2) {
            return new EvolutionResponse("PAS_ASSEZ_DE_DONNEES", 0, points);
        }
        double variation = points.get(points.size() - 1).scoreStress() - points.get(points.size() - 2).scoreStress();
        return new EvolutionResponse(tendance(variation), Math.round(variation * 100.0) / 100.0, points);
    }

    @Transactional(readOnly = true)
    public PredictionResponse detail(Long id, String userId, boolean admin) {
        return PredictionResponse.from(trouverAutorisee(id, userId, admin));
    }

    /** Supprime une analyse et son questionnaire (cascade). */
    public void supprimer(Long id, String userId, boolean admin) {
        predictionRepository.delete(trouverAutorisee(id, userId, admin));
    }

    @Transactional(readOnly = true)
    public StatistiquesResponse statistiques() {
        Map<String, Long> parType = new LinkedHashMap<>();
        for (StressType t : StressType.values()) {
            parType.put(t.name(), predictionRepository.countByPredictedStressType(t));
        }
        Double moyenne = predictionRepository.scoreMoyen();
        return new StatistiquesResponse(predictionRepository.count(), parType,
                moyenne == null ? 0 : Math.round(moyenne * 100.0) / 100.0);
    }

    // ---- interne ----

    static String tendance(double variation) {
        if (Math.abs(variation) < SEUIL_VARIATION) {
            return "STABLE";
        }
        return variation < 0 ? "EN_BAISSE" : "EN_HAUSSE";
    }

    /** Âge / sexe absents du questionnaire : on les demande au User Service (appel Feign). */
    private void completerProfil(UserWellbeingData data) {
        if (data.getAge() != null && data.getGender() != null) {
            return;
        }
        try {
            UserDto user = userClient.getUserByKeycloakId(data.getUserId());
            if (user == null) {
                return;
            }
            if (data.getAge() == null) {
                data.setAge(user.age());
            }
            if (data.getGender() == null) {
                data.setGender(convertirSexe(user.sexe()));
            }
        } catch (Exception e) {
            log.warn("Impossible de joindre le User Service : {}", e.getMessage());
        }
    }

    static Gender convertirSexe(String sexe) {
        if (sexe == null) {
            return null;
        }
        String s = sexe.trim().toUpperCase();
        if (s.startsWith("F")) {
            return Gender.FEMME;
        }
        if (s.startsWith("H") || s.startsWith("M")) {
            return Gender.HOMME;
        }
        return null;
    }

    private StressPrediction trouverAutorisee(Long id, String userId, boolean admin) {
        StressPrediction p = predictionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Analyse", id));
        if (!admin && !p.getUserId().equals(userId)) {
            // On ne révèle pas l'existence des données de santé d'un autre utilisateur.
            throw new ResourceNotFoundException("Analyse", id);
        }
        return p;
    }
}
