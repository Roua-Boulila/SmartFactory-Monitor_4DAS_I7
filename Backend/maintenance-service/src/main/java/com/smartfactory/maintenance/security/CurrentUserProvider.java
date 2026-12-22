package com.smartfactory.maintenance.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Set;
import java.util.stream.Collectors;

/** Retrouve l'utilisateur courant a partir du JWT Keycloak (ou de l'en-tete X-User-Id en mode dev). */
@Component
public class CurrentUserProvider {

    private final boolean securityEnabled;
    private final String userIdClaim;

    public CurrentUserProvider(@Value("${app.security.enabled:true}") boolean securityEnabled,
                               @Value("${app.security.user-id-claim:user_id}") String userIdClaim) {
        this.securityEnabled = securityEnabled;
        this.userIdClaim = userIdClaim;
    }

    public Actor current() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwt) {
            Object raw = jwt.getToken().getClaim(userIdClaim);
            Set<String> roles = auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .filter(a -> a.startsWith("ROLE_"))
                    .map(a -> a.substring(5))
                    .collect(Collectors.toSet());
            return new Actor(parseLong(raw), roles);
        }
        if (!securityEnabled) {
            // mode dev : tous les droits ; l'en-tete X-User-Id permet de tester /me
            return new Actor(headerUserId(), Set.of("ADMIN"));
        }
        return new Actor(null, Set.of());
    }

    private static Long headerUserId() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return parseLong(attrs.getRequest().getHeader("X-User-Id"));
        }
        return null;
    }

    private static Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.valueOf(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
