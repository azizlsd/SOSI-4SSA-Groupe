package com.sosi.bienetre.dto;

import java.util.Map;

/** Tableau de bord global (admin). */
public record StatistiquesResponse(
        long totalAnalyses,
        Map<String, Long> analysesParType,
        double scoreStressMoyen
) {
}
