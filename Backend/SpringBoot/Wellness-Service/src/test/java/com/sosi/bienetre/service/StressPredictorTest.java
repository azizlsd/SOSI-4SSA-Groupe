package com.sosi.bienetre.service;

import com.sosi.bienetre.entity.UserWellbeingData;
import com.sosi.bienetre.entity.enums.StressType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Tests du "modèle" de prédiction (règles pures, sans base ni RabbitMQ). */
class StressPredictorTest {

    private final StressPredictor predictor = new StressPredictor();

    /** Questionnaire où toutes les notes valent "symptomes" ou "pressions". */
    static UserWellbeingData questionnaire(int ressenti, int symptomes, int pressions) {
        UserWellbeingData d = new UserWellbeingData();
        d.setStressExperience(ressenti);
        d.setAnxietyTension(symptomes);
        d.setSleepProblems(symptomes);
        d.setRestlessness(symptomes);
        d.setHeadaches(symptomes);
        d.setIrritability(symptomes);
        d.setConcentrationProblems(symptomes);
        d.setSadnessLowMood(symptomes);
        d.setHealthIssues(symptomes);
        d.setLonelinessIsolation(symptomes);
        d.setWeightChanges(symptomes);
        d.setAcademicOverload(pressions);
        d.setPeerCompetition(pressions);
        d.setRelationshipStress(pressions);
        d.setWorkEnvironment(pressions);
        d.setLackRelaxationTime(pressions);
        d.setHomeEnvironment(pressions);
        d.setClassAttendance(5);
        return d;
    }

    @Test
    void toutVaBienDonnePasDeStress() {
        StressPredictor.Resultat r = predictor.analyser(questionnaire(1, 1, 1));
        assertThat(r.type()).isEqualTo(StressType.NO_STRESS);
        assertThat(r.scoreStress()).isEqualTo(0.0);
        assertThat(r.confiance()).isEqualTo(0.95);
    }

    @Test
    void beaucoupDeSymptomesDonneDetresse() {
        StressPredictor.Resultat r = predictor.analyser(questionnaire(5, 5, 4));
        assertThat(r.type()).isEqualTo(StressType.DISTRESS);
        assertThat(r.scoreStress()).isGreaterThan(80);
    }

    @Test
    void pressionSansSymptomesDonneStressPositif() {
        // beaucoup de pression (5) mais peu de symptômes (2) : stress motivant
        StressPredictor.Resultat r = predictor.analyser(questionnaire(4, 2, 5));
        assertThat(r.type()).isEqualTo(StressType.EUSTRESS);
    }

    @Test
    void scoreToujoursEntre0Et100EtConfianceEntre055Et095() {
        for (int s = 1; s <= 5; s++) {
            for (int p = 1; p <= 5; p++) {
                StressPredictor.Resultat r = predictor.analyser(questionnaire(3, s, p));
                assertThat(r.scoreStress()).isBetween(0.0, 100.0);
                assertThat(r.confiance()).isBetween(0.55, 0.95);
            }
        }
    }

    @Test
    void detresseAvecTristesseConseilleUnProfessionnel() {
        StressPredictor.Resultat r = predictor.analyser(questionnaire(5, 5, 5));
        assertThat(r.recommandations().get(0)).contains("professionnel de santé");
        assertThat(r.recommandations()).hasSizeLessThanOrEqualTo(5);
    }

    @Test
    void sommeilDifficileDonneUnConseilSommeil() {
        UserWellbeingData d = questionnaire(2, 1, 1);
        d.setSleepProblems(5);
        assertThat(predictor.analyser(d).recommandations()).anyMatch(c -> c.startsWith("Sommeil"));
    }

    @Test
    void sansProblemeOnEncourageAContinuer() {
        assertThat(predictor.analyser(questionnaire(1, 1, 1)).recommandations())
                .anyMatch(c -> c.startsWith("Continuez"));
    }
}
