package com.sosi.bienetre.service;

import com.sosi.bienetre.entity.UserWellbeingData;
import com.sosi.bienetre.entity.enums.StressType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * "Modèle" de prédiction du stress, basé sur des règles simples et explicables.
 *
 * 1. On calcule deux moyennes (notes de 1 à 5) :
 *    - SYMPTÔMES : ce que la personne ressent (anxiété, sommeil, maux de tête, tristesse…)
 *    - PRESSIONS : ce qui pèse sur elle (études, compétition, relations, environnement…)
 * 2. Score global = 50 % symptômes + 30 % pressions + 20 % ressenti de stress, ramené sur 100.
 * 3. Type de stress :
 *    - score < 35                 -> NO_STRESS (pas de stress significatif)
 *    - sinon, symptômes >= 3      -> DISTRESS  (le stress fait du mal : il y a des symptômes)
 *    - sinon                      -> EUSTRESS  (de la pression, mais peu de symptômes : stress motivant)
 * 4. Confiance : plus on est loin des seuils, plus la prédiction est sûre (entre 0,55 et 0,95).
 * 5. Recommandations personnalisées selon les indicateurs les plus élevés.
 *
 * La version du modèle est enregistrée avec chaque prédiction : si on remplace plus tard ces règles
 * par un vrai modèle d'IA (entraîné sur des données), on saura quelle version a produit quel résultat.
 */
@Component
public class StressPredictor {

    public static final String MODEL_VERSION = "regles-v1";

    static final double SEUIL_STRESS = 35.0;
    static final double SEUIL_SYMPTOMES = 3.0;
    static final int NOTE_ELEVEE = 4;

    /** Résultat d'une analyse. */
    public record Resultat(StressType type, double scoreStress, double confiance, List<String> recommandations) {
        public String recommandationTexte() {
            return String.join("\n", recommandations);
        }
    }

    public Resultat analyser(UserWellbeingData d) {
        double symptomes = moyenneSymptomes(d);
        double pressions = moyennePressions(d);

        double global = 0.5 * symptomes + 0.3 * pressions + 0.2 * d.getStressExperience(); // entre 1 et 5
        double score = arrondir((global - 1) / 4 * 100);                                   // entre 0 et 100

        StressType type;
        double marge;
        if (score < SEUIL_STRESS) {
            type = StressType.NO_STRESS;
            marge = (SEUIL_STRESS - score) / SEUIL_STRESS;
        } else if (symptomes >= SEUIL_SYMPTOMES) {
            type = StressType.DISTRESS;
            marge = Math.min((score - SEUIL_STRESS) / 30, (symptomes - SEUIL_SYMPTOMES) / 1.5);
        } else {
            type = StressType.EUSTRESS;
            marge = Math.min((score - SEUIL_STRESS) / 30, (SEUIL_SYMPTOMES - symptomes) / 1.5);
        }
        double confiance = arrondir(0.55 + 0.40 * Math.min(1.0, Math.max(0.0, marge)));

        return new Resultat(type, score, confiance, recommandations(d, type));
    }

    static double moyenneSymptomes(UserWellbeingData d) {
        return moyenne(d.getAnxietyTension(), d.getSleepProblems(), d.getRestlessness(), d.getHeadaches(),
                d.getIrritability(), d.getConcentrationProblems(), d.getSadnessLowMood(), d.getHealthIssues(),
                d.getLonelinessIsolation(), d.getWeightChanges());
    }

    static double moyennePressions(UserWellbeingData d) {
        return moyenne(d.getAcademicOverload(), d.getPeerCompetition(), d.getRelationshipStress(),
                d.getWorkEnvironment(), d.getLackRelaxationTime(), d.getHomeEnvironment());
    }

    /** Conseils concrets, du plus important au plus général (5 au maximum). */
    static List<String> recommandations(UserWellbeingData d, StressType type) {
        List<String> r = new ArrayList<>();

        if (type == StressType.DISTRESS && d.getSadnessLowMood() >= NOTE_ELEVEE) {
            r.add("Important : parlez de ce que vous ressentez à un professionnel de santé "
                    + "(prise de rendez-vous possible via le service Médical de SOSI).");
        }
        if (d.getSleepProblems() >= NOTE_ELEVEE) {
            r.add("Sommeil : couchez-vous à heure fixe et évitez les écrans 1 heure avant de dormir.");
        }
        if (d.getAnxietyTension() >= NOTE_ELEVEE || d.getRestlessness() >= NOTE_ELEVEE) {
            r.add("Respiration : 5 minutes de cohérence cardiaque (inspirer 5 s, expirer 5 s), 3 fois par jour.");
        }
        if (d.getAcademicOverload() >= NOTE_ELEVEE || d.getWorkEnvironment() >= NOTE_ELEVEE) {
            r.add("Organisation : découpez le travail en petites tâches (25 minutes de travail, 5 minutes de pause).");
        }
        if (d.getLackRelaxationTime() >= NOTE_ELEVEE) {
            r.add("Détente : gardez 30 minutes par jour sans travail (marche, musique, lecture).");
        }
        if (d.getLonelinessIsolation() >= NOTE_ELEVEE) {
            r.add("Lien social : rejoignez un groupe de soutien de la communauté SOSI.");
        }
        if (d.getWeightChanges() >= NOTE_ELEVEE || d.getHealthIssues() >= NOTE_ELEVEE) {
            r.add("Alimentation : 3 repas réguliers, 1,5 L d'eau par jour, moins de sucre et de caféine.");
        }
        if (d.getHeadaches() >= NOTE_ELEVEE) {
            r.add("Maux de tête : faites une pause écran toutes les heures et hydratez-vous.");
        }
        if (d.getClassAttendance() <= 2) {
            r.add("Rythme : reprendre une présence régulière en cours aide à réduire la pression.");
        }
        r.add("Activité physique : 30 minutes de marche ou de sport par jour.");
        if (type == StressType.NO_STRESS && r.size() == 1) {
            r.add("Continuez vos bonnes habitudes et refaites le questionnaire chaque semaine.");
        }
        return List.copyOf(r.size() > 5 ? r.subList(0, 5) : r);
    }

    private static double moyenne(Integer... notes) {
        double somme = 0;
        for (Integer n : notes) {
            somme += n;
        }
        return somme / notes.length;
    }

    private static double arrondir(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
