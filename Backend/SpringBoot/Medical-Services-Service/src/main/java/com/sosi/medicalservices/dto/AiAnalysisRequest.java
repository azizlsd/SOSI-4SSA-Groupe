package com.sosi.medicalservices.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiAnalysisRequest(
        @NotBlank @Size(max = 10000) String symptomes,
        @NotBlank @Size(max = 80) String niveauRisque,
        @NotBlank @Size(max = 120) String specialiteRecommandee,
        @NotBlank @Size(max = 500) String decisionProposee) {
}
