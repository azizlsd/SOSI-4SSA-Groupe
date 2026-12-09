package com.sosi.aidedon.dto;

import com.sosi.aidedon.entity.Urgence;
import com.sosi.aidedon.entity.enums.StatutUrgence;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public final class UrgenceDtos {

    private UrgenceDtos() {
    }

    /** Déclenchement d'une alerte SOS. La date et l'heure sont fixées par le serveur. */
    public record UrgenceRequest(
            @Size(max = 500) String message,
            @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
            @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude
    ) {
    }

    public record ChangementStatutRequest(@NotNull StatutUrgence statut) {
    }

    public record UrgenceResponse(
            Long idUrgence,
            String userId,
            LocalDate dateUrgence,
            LocalTime heureUrgence,
            String message,
            Double latitude,
            Double longitude,
            StatutUrgence statut,
            /** Nombre de contacts d'urgence prévenus via RabbitMQ. */
            int contactsPrevenus
    ) {
        public static UrgenceResponse from(Urgence u, int contactsPrevenus) {
            return new UrgenceResponse(u.getIdUrgence(), u.getUserId(), u.getDateUrgence(), u.getHeureUrgence(),
                    u.getMessage(), u.getLatitude(), u.getLongitude(), u.getStatut(), contactsPrevenus);
        }

        public static UrgenceResponse from(Urgence u) {
            return from(u, 0);
        }
    }
}
