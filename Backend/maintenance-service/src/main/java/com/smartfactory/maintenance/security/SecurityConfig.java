package com.smartfactory.maintenance.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Securite : le service est un "resource server" qui valide le JWT emis par Keycloak
 * (en plus de la validation faite par l'API Gateway). Les roles viennent de realm_access.roles.
 * Avec app.security.enabled=false (profil dev), tout est ouvert.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] PUBLIC = {
            "/actuator/health/**", "/actuator/info", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html"
    };

    @Bean
    @ConditionalOnProperty(name = "app.security.enabled", havingValue = "true", matchIfMissing = true)
    SecurityFilterChain securedChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(PUBLIC).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/interventions").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.GET, "/api/interventions").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.GET, "/api/interventions/me").hasRole("TECHNICIAN")
                        .requestMatchers(HttpMethod.GET, "/api/interventions/stats").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.GET, "/api/interventions/{id}")
                        .hasAnyRole("ADMIN", "MANAGER", "TECHNICIAN")
                        .requestMatchers(HttpMethod.PUT, "/api/interventions/{id}").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.PATCH, "/api/interventions/{id}/assign").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.PATCH, "/api/interventions/{id}/start").hasRole("TECHNICIAN")
                        .requestMatchers(HttpMethod.PATCH, "/api/interventions/{id}/complete").hasRole("TECHNICIAN")
                        .requestMatchers(HttpMethod.PATCH, "/api/interventions/{id}/cancel").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.POST, "/api/interventions/{id}/reservation")
                        .hasAnyRole("MANAGER", "TECHNICIAN")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(keycloakConverter())));
        return http.build();
    }

    @Bean
    @ConditionalOnProperty(name = "app.security.enabled", havingValue = "false")
    SecurityFilterChain openChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(a -> a.anyRequest().permitAll());
        return http.build();
    }

    /** Transforme realm_access.roles (Keycloak) en autorites ROLE_ADMIN, ROLE_MANAGER, ROLE_TECHNICIAN. */
    private static JwtAuthenticationConverter keycloakConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            List<GrantedAuthority> authorities = new ArrayList<>();
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> roles) {
                for (Object role : roles) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toString().toUpperCase()));
                }
            }
            return authorities;
        });
        return converter;
    }
}
