package com.sosi.medicalservices.mapper;

import com.sosi.medicalservices.dto.AiAnalysisResponse;
import com.sosi.medicalservices.entity.AiAnalysis;

public final class AiAnalysisMapper {
    private AiAnalysisMapper() {}

    public static AiAnalysisResponse toResponse(AiAnalysis analysis) {
        return new AiAnalysisResponse(analysis.getId(), analysis.getSymptomes(),
                analysis.getNiveauRisque(), analysis.getSpecialiteRecommandee(), analysis.getDecisionProposee());
    }
}
