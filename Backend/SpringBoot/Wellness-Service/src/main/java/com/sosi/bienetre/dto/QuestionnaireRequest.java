package com.sosi.bienetre.dto;

import com.sosi.bienetre.entity.UserWellbeingData;
import com.sosi.bienetre.entity.enums.Gender;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Questionnaire envoyé par le front. Chaque indicateur : note de 1 (jamais) à 5 (très souvent).
 * gender et age sont optionnels : s'ils manquent, on les demande au User Service (Feign).
 */
public record QuestionnaireRequest(
        Gender gender,
        @Min(value = 10, message = "âge minimum : 10 ans") @Max(value = 100, message = "âge maximum : 100 ans") Integer age,
        @NotNull @Min(1) @Max(5) Integer stressExperience,
        @NotNull @Min(1) @Max(5) Integer anxietyTension,
        @NotNull @Min(1) @Max(5) Integer sleepProblems,
        @NotNull @Min(1) @Max(5) Integer restlessness,
        @NotNull @Min(1) @Max(5) Integer headaches,
        @NotNull @Min(1) @Max(5) Integer irritability,
        @NotNull @Min(1) @Max(5) Integer concentrationProblems,
        @NotNull @Min(1) @Max(5) Integer sadnessLowMood,
        @NotNull @Min(1) @Max(5) Integer healthIssues,
        @NotNull @Min(1) @Max(5) Integer lonelinessIsolation,
        @NotNull @Min(1) @Max(5) Integer academicOverload,
        @NotNull @Min(1) @Max(5) Integer peerCompetition,
        @NotNull @Min(1) @Max(5) Integer relationshipStress,
        @NotNull @Min(1) @Max(5) Integer workEnvironment,
        @NotNull @Min(1) @Max(5) Integer lackRelaxationTime,
        @NotNull @Min(1) @Max(5) Integer homeEnvironment,
        @NotNull @Min(1) @Max(5) Integer classAttendance,
        @NotNull @Min(1) @Max(5) Integer weightChanges
) {

    /** Recopie les réponses dans une nouvelle entité (sans userId ni date). */
    public UserWellbeingData versEntite() {
        UserWellbeingData d = new UserWellbeingData();
        d.setGender(gender);
        d.setAge(age);
        d.setStressExperience(stressExperience);
        d.setAnxietyTension(anxietyTension);
        d.setSleepProblems(sleepProblems);
        d.setRestlessness(restlessness);
        d.setHeadaches(headaches);
        d.setIrritability(irritability);
        d.setConcentrationProblems(concentrationProblems);
        d.setSadnessLowMood(sadnessLowMood);
        d.setHealthIssues(healthIssues);
        d.setLonelinessIsolation(lonelinessIsolation);
        d.setAcademicOverload(academicOverload);
        d.setPeerCompetition(peerCompetition);
        d.setRelationshipStress(relationshipStress);
        d.setWorkEnvironment(workEnvironment);
        d.setLackRelaxationTime(lackRelaxationTime);
        d.setHomeEnvironment(homeEnvironment);
        d.setClassAttendance(classAttendance);
        d.setWeightChanges(weightChanges);
        return d;
    }
}
