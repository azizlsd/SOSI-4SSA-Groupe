package com.sosi.aidedon.dto;

import com.sosi.aidedon.entity.ContactUrgence;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class ContactUrgenceDtos {

    private ContactUrgenceDtos() {
    }

    public record ContactUrgenceRequest(
            @NotBlank @Size(max = 100) String nom,
            @Size(max = 50) String lien,
            @NotBlank @Pattern(regexp = "^\\+?[0-9 ]{8,20}$", message = "numéro de téléphone invalide") String telephone,
            @Email @Size(max = 150) String email
    ) {
    }

    public record ContactUrgenceResponse(
            Long idContact,
            String nom,
            String lien,
            String telephone,
            String email
    ) {
        public static ContactUrgenceResponse from(ContactUrgence c) {
            return new ContactUrgenceResponse(c.getIdContact(), c.getNom(), c.getLien(), c.getTelephone(), c.getEmail());
        }
    }
}
