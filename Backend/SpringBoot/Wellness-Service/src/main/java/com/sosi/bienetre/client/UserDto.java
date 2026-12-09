package com.sosi.bienetre.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Données utiles du User Service (profil : âge, sexe). Les autres champs renvoyés sont ignorés.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserDto(
        Long id,
        String nom,
        String prenom,
        Integer age,
        String sexe
) {
}
