package com.sosi.bienetre.dto;

import com.sosi.bienetre.entity.StressPrediction;
import com.sosi.bienetre.entity.enums.StressType;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/** Résultat d'une analyse, renvoyé au front. */
public record PredictionResponse(
        Long id,
        Long idQuestionnaire,
        StressType predictedStressType,
        String predictedLabel,
        double confidenceScore,
        double scoreStress,
        String modelVersion,
        List<String> recommendations,
        LocalDateTime createdAt
) {
    public static PredictionResponse from(StressPrediction p) {
        List<String> recos = p.getRecommendation() == null || p.getRecommendation().isBlank()
                ? List.of()
                : Arrays.asList(p.getRecommendation().split("\n"));
        return new PredictionResponse(p.getId(), p.getWellbeingData().getId(), p.getPredictedStressType(),
                p.getPredictedLabel(), p.getConfidenceScore(), p.getScoreStress(), p.getModelVersion(),
                recos, p.getCreatedAt());
    }
}
