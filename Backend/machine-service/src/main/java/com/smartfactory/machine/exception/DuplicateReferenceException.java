package com.smartfactory.machine.exception;

/**
 * Exception levée lorsqu'une référence de machine existe déjà
 */
public class DuplicateReferenceException extends RuntimeException {

    public DuplicateReferenceException(String reference) {
        super("Une machine avec la référence '" + reference + "' existe déjà");
    }

    public DuplicateReferenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
