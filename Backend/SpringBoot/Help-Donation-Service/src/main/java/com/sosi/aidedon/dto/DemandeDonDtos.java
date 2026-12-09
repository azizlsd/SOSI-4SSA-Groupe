package com.sosi.aidedon.dto;

import com.sosi.aidedon.entity.DemandeDon;
import com.sosi.aidedon.entity.enums.GroupeSanguin;
import com.sosi.aidedon.entity.enums.NiveauUrgence;
import com.sosi.aidedon.entity.enums.StatutDemande;
import com.sosi.aidedon.entity.enums.TypeDemande;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public final class DemandeDonDtos {

    private DemandeDonDtos() {
    }

    /**
     * Règles métier vérifiées dans le service :
     * - SANG   => groupeSanguin obligatoire
     * - ORGANE => typeOrgane obligatoire
     */
    public record DemandeDonRequest(
            @NotNull TypeDemande typeDemande,
            @NotBlank @Size(max = 100) String region,
            @Size(max = 50) String typeOrgane,
            GroupeSanguin groupeSanguin,
            @NotNull NiveauUrgence urgence,
            Long idCentre
    ) {
    }

    public record ChangementStatutDemandeRequest(@NotNull StatutDemande statut) {
    }

    public record DemandeDonResponse(
            Long idDemande,
            TypeDemande typeDemande,
            String region,
            String typeOrgane,
            GroupeSanguin groupeSanguin,
            NiveauUrgence urgence,
            LocalDate dateDemande,
            StatutDemande statut,
            Long idCentre,
            String nomCentre
    ) {
        public static DemandeDonResponse from(DemandeDon d) {
            return new DemandeDonResponse(d.getIdDemande(), d.getTypeDemande(), d.getRegion(), d.getTypeOrgane(),
                    d.getGroupeSanguin(), d.getUrgence(), d.getDateDemande(), d.getStatut(),
                    d.getCentre() == null ? null : d.getCentre().getIdCentre(),
                    d.getCentre() == null ? null : d.getCentre().getNom());
        }
    }
}
