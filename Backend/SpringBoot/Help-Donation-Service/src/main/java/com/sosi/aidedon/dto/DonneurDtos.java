package com.sosi.aidedon.dto;

import com.sosi.aidedon.entity.Donneur;
import com.sosi.aidedon.entity.enums.GroupeSanguin;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public final class DonneurDtos {

    private DonneurDtos() {
    }

    public record DonneurRequest(
            @NotBlank @Size(max = 100) String nom,
            @NotBlank @Size(max = 100) String prenom,
            @NotNull @Min(value = 18, message = "il faut avoir au moins 18 ans pour donner")
            @Max(value = 65, message = "l'âge maximum pour donner est 65 ans") Integer age,
            @NotBlank @Pattern(regexp = "^\\+?[0-9 ]{8,20}$", message = "numéro de téléphone invalide") String telephone,
            @NotNull GroupeSanguin groupeSanguin,
            @NotBlank @Size(max = 100) String region,
            boolean donneurOrgane,
            Boolean disponible,
            @PastOrPresent LocalDate dateDernierDon
    ) {
    }

    public record DonneurResponse(
            Long idDonneur,
            String nom,
            String prenom,
            Integer age,
            String telephone,
            GroupeSanguin groupeSanguin,
            String groupeSanguinLabel,
            String region,
            boolean donneurOrgane,
            boolean disponible,
            LocalDate dateDernierDon,
            /** Peut redonner son sang (délai de 56 jours depuis le dernier don). */
            boolean eligibleDonSang,
            LocalDate prochainDonPossible
    ) {
        public static DonneurResponse from(Donneur d, boolean eligible, LocalDate prochainDon) {
            return new DonneurResponse(d.getIdDonneur(), d.getNom(), d.getPrenom(), d.getAge(), d.getTelephone(),
                    d.getGroupeSanguin(), d.getGroupeSanguin() == null ? null : d.getGroupeSanguin().getLabel(),
                    d.getRegion(), d.isDonneurOrgane(), d.isDisponible(), d.getDateDernierDon(), eligible, prochainDon);
        }
    }
}
