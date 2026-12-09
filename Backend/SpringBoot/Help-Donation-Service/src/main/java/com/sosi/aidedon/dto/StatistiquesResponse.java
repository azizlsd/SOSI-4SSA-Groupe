package com.sosi.aidedon.dto;

import java.util.Map;

/** Tableau de bord du service (pour l'admin / le front). */
public record StatistiquesResponse(
        long totalDonneurs,
        Map<String, Long> donneursParGroupe,
        long totalCentres,
        long demandesOuvertes,
        long demandesSangOuvertes,
        long demandesOrganeOuvertes,
        long urgencesEnAttente,
        long urgencesEnCours
) {
}
