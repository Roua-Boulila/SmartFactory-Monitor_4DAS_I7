package com.example.spare_parts_service.security;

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
 * Sécurité du spare-parts-service : OAuth2 Resource Server.
 *
 * <p>Permissions :</p>
 * <ul>
 *   <li>ADMIN : toutes les opérations</li>
 *   <li>MANAGER, TECHNICIAN : lecture et gestion des pièces</li>
 *   <li>OPERATOR, ANALYST : lecture uniquement</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] PUBLIC_PATHS = {
            "/actuator/health/**", "/actuator/info",
            "/v3/api-docs/**", "/api-docs/**",
            "/swagger-ui/**", "/swagger-ui.html"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC_PATHS).permitAll()
                        // Lecture des pièces
                        .requestMatchers(HttpMethod.GET, "/api/pieces/**", "/api/reservations/**")
                                .hasAnyRole("ADMIN", "MANAGER", "TECHNICIAN", "OPERATOR", "ANALYST")
                        // Gestion des pièces et réservations
                        .requestMatchers(HttpMethod.POST, "/api/pieces/**", "/api/reservations/**")
                                .hasAnyRole("ADMIN", "MANAGER", "TECHNICIAN")
                        .requestMatchers(HttpMethod.PUT, "/api/pieces/**")
                                .hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.DELETE, "/api/pieces/**")
                                .hasRole("ADMIN")
                        // Mouvements de stock
                        .requestMatchers("/api/mouvements/**")
                                .hasAnyRole("ADMIN", "MANAGER", "TECHNICIAN")
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakConverter()))
                )
                .build();
    }

    static JwtAuthenticationConverter keycloakConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            List<GrantedAuthority> authorities = new ArrayList<>();
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess instanceof Map && realmAccess.get("roles") instanceof Collection<?> roles) {
                for (Object role : roles) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toString().toUpperCase()));
                }
            }
            return authorities;
        });
        return converter;
    }
}
