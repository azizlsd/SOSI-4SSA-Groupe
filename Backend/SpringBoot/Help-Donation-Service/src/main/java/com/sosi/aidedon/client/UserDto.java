package com.sosi.aidedon.client;

/**
 * Données utiles du User Service. Les champs supplémentaires renvoyés sont ignorés.
 */
public record UserDto(
        Long id,
        String nom,
        String prenom,
        String email,
        String telephone
) {
    public String nomComplet() {
        String p = prenom == null ? "" : prenom;
        String n = nom == null ? "" : nom;
        String complet = (p + " " + n).trim();
        return complet.isEmpty() ? "Utilisateur SOSI" : complet;
    }
}
