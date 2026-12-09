package com.sosi.aidedon.messaging;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Événement publié dans Kafka (topic sosi.demandes-don) à la création d'une demande de don.
 * Contient la liste des donneurs compatibles à contacter dans la région.
 */
public record DemandeDonEvent(
        String type,              // DEMANDE_CREEE | DEMANDE_STATUT_CHANGE
        Long idDemande,
        String typeDemande,
        String region,
        String groupeSanguin,
        String typeOrgane,
        String urgence,
        String statut,
        List<DonneurCible> donneursCibles,
        LocalDateTime dateEvenement
) {
    public record DonneurCible(Long idDonneur, String nomComplet, String telephone, String groupeSanguin) {
    }
}
