package com.sosi.bienetre.dto;

import com.sosi.bienetre.entity.UserWellbeingData;
import com.sosi.bienetre.entity.enums.Gender;

import java.time.LocalDateTime;
import java.util.Map;

/** Un questionnaire rempli, avec toutes ses réponses. */
public record QuestionnaireResponse(
        Long id,
        Gender gender,
        Integer age,
        Map<String, Integer> indicateurs,
        LocalDateTime createdAt
) {
    public static QuestionnaireResponse from(UserWellbeingData d) {
        return new QuestionnaireResponse(d.getId(), d.getGender(), d.getAge(), d.indicateurs(), d.getCreatedAt());
    }
}
