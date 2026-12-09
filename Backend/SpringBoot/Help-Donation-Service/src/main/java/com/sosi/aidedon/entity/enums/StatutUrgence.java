package com.sosi.aidedon.entity.enums;

/**
 * Cycle de vie d'une alerte d'urgence :
 * EN_ATTENTE -> EN_COURS -> TRAITEE, ou ANNULEE (depuis EN_ATTENTE / EN_COURS).
 */
public enum StatutUrgence {
    EN_ATTENTE,
    EN_COURS,
    TRAITEE,
    ANNULEE;

    public boolean peutPasserA(StatutUrgence cible) {
        return switch (this) {
            case EN_ATTENTE -> cible == EN_COURS || cible == ANNULEE || cible == TRAITEE;
            case EN_COURS -> cible == TRAITEE || cible == ANNULEE;
            case TRAITEE, ANNULEE -> false;
        };
    }
}
