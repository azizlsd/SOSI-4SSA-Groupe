package com.sosi.aidedon.entity.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Groupes sanguins + règles de compatibilité (qui peut donner à qui).
 */
public enum GroupeSanguin {
    O_NEG("O-"), O_POS("O+"),
    A_NEG("A-"), A_POS("A+"),
    B_NEG("B-"), B_POS("B+"),
    AB_NEG("AB-"), AB_POS("AB+");

    private final String label;

    GroupeSanguin(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Groupes de donneurs compatibles pour un receveur de ce groupe (globules rouges).
     */
    public Set<GroupeSanguin> donneursCompatibles() {
        return switch (this) {
            case O_NEG -> EnumSet.of(O_NEG);
            case O_POS -> EnumSet.of(O_POS, O_NEG);
            case A_NEG -> EnumSet.of(A_NEG, O_NEG);
            case A_POS -> EnumSet.of(A_POS, A_NEG, O_POS, O_NEG);
            case B_NEG -> EnumSet.of(B_NEG, O_NEG);
            case B_POS -> EnumSet.of(B_POS, B_NEG, O_POS, O_NEG);
            case AB_NEG -> EnumSet.of(AB_NEG, A_NEG, B_NEG, O_NEG);
            case AB_POS -> EnumSet.allOf(GroupeSanguin.class);
        };
    }

    public boolean peutDonnerA(GroupeSanguin receveur) {
        return receveur.donneursCompatibles().contains(this);
    }
}
