package com.sosi.aidedon.dto;

import com.sosi.aidedon.entity.CentreDon;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class CentreDonDtos {

    private CentreDonDtos() {
    }

    public record CentreDonRequest(
            @NotBlank @Size(max = 150) String nom,
            @Size(max = 255) String adresse,
            @NotBlank @Size(max = 100) String region,
            @Size(max = 20) String telephone,
            @Size(max = 100) String horaire,
            @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
            @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude
    ) {
    }

    public record CentreDonResponse(
            Long idCentre,
            String nom,
            String adresse,
            String region,
            String telephone,
            String horaire,
            Double latitude,
            Double longitude,
            /** Rempli uniquement par la recherche "centres proches" (en km). */
            Double distanceKm
    ) {
        public static CentreDonResponse from(CentreDon c, Double distanceKm) {
            return new CentreDonResponse(c.getIdCentre(), c.getNom(), c.getAdresse(), c.getRegion(), c.getTelephone(),
                    c.getHoraire(), c.getLatitude(), c.getLongitude(), distanceKm);
        }

        public static CentreDonResponse from(CentreDon c) {
            return from(c, null);
        }
    }
}
