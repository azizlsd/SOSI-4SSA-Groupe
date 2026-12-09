package com.sosi.medicalservices.dto;

public record AiAnalysisResponse(Long id, String symptomes, String niveauRisque,
                                String specialiteRecommandee, String decisionProposee) {
}
