package com.smartfactory.maintenance.exception;

/** Un service appele en REST (Machine, User, Spare Parts) est indisponible ou a repondu de facon inattendue. */
public class RemoteServiceUnavailableException extends RuntimeException {

    private final String service;

    public RemoteServiceUnavailableException(String service, String detail) {
        super("Le service '" + service + "' est indisponible : " + detail);
        this.service = service;
    }

    public String getService() {
        return service;
    }
}
