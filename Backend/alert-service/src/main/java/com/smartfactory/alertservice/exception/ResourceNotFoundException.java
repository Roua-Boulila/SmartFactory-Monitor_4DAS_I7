package com.smartfactory.alertservice.exception;

/**
 * Levée quand une ressource demandée n'existe pas en base (HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s introuvable avec l'identifiant : %d", resourceName, id));
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
