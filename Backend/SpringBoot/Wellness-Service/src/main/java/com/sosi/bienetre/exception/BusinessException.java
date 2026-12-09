package com.sosi.bienetre.exception;

/** Violation d'une règle métier (=> HTTP 400 ou 409). */
public class BusinessException extends RuntimeException {

    private final boolean conflict;

    public BusinessException(String message) {
        this(message, false);
    }

    public BusinessException(String message, boolean conflict) {
        super(message);
        this.conflict = conflict;
    }

    public boolean isConflict() {
        return conflict;
    }
}
