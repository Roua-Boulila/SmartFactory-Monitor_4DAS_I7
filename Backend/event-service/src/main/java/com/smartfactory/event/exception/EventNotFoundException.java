package com.smartfactory.event.exception;

public class EventNotFoundException extends RuntimeException {

    public EventNotFoundException(Long id) {
        super("Evenement introuvable : id=" + id);
    }
}
