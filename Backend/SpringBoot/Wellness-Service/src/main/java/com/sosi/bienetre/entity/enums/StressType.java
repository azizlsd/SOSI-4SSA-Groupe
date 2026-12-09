package com.sosi.bienetre.entity.enums;

/**
 * Les 3 types de stress prédits :
 * - NO_STRESS : pas de stress significatif
 * - EUSTRESS  : stress "positif" (de la pression, mais motivante, avec peu de symptômes)
 * - DISTRESS  : stress "négatif" (la pression se traduit par des symptômes : sommeil, anxiété, tristesse…)
 */
public enum StressType {
    NO_STRESS("Pas de stress significatif"),
    EUSTRESS("Stress positif (motivant)"),
    DISTRESS("Stress négatif (détresse)");

    private final String label;

    StressType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
