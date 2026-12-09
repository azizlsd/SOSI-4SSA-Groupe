package com.sosi.bienetre.dto;

import com.sosi.bienetre.entity.enums.StressType;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Évolution du stress d'un utilisateur dans le temps (pour un graphique côté front).
 * tendance : EN_BAISSE (ça va mieux), EN_HAUSSE, STABLE, ou PAS_ASSEZ_DE_DONNEES.
 */
public record EvolutionResponse(
        String tendance,
        double variation,
        List<Point> points
) {
    public record Point(LocalDateTime date, double scoreStress, StressType type) {
    }
}
