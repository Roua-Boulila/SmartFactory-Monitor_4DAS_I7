package com.smartfactory.maintenance.security;

import java.util.Set;

/** Utilisateur qui effectue la requete : identifiant numerique (User Service) et roles (ADMIN, MANAGER, TECHNICIAN). */
public record Actor(Long userId, Set<String> roles) {

    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }

    /** Un technicien simple : il ne peut agir que sur ses propres interventions. */
    public boolean isTechnicianOnly() {
        return hasRole("TECHNICIAN") && !hasRole("MANAGER") && !hasRole("ADMIN");
    }
}
