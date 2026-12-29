package com.smartfactory.alertservice.security;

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
 * Sécurité du alert-service : OAuth2 Resource Server.
 *
 * <p>Permissions par rôle :</p>
 * <ul>
 *   <li>ADMIN : toutes les opérations</li>
 *   <li>OPERATOR : lecture et gestion des alertes et règles</li>
 *   <li>MANAGER : lecture et gestion des alertes et règles</li>
 *   <li>ANALYST : lecture des alertes</li>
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
                        // Règles d'alerte
                        .requestMatchers(HttpMethod.GET, "/api/alert-rules/**")
                                .hasAnyRole("ADMIN", "OPERATOR", "MANAGER", "ANALYST")
                        .requestMatchers(HttpMethod.POST, "/api/alert-rules")
                                .hasAnyRole("ADMIN", "OPERATOR", "MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/api/alert-rules/**")
                                .hasAnyRole("ADMIN", "OPERATOR", "MANAGER")
                        .requestMatchers(HttpMethod.DELETE, "/api/alert-rules/**")
                                .hasAnyRole("ADMIN", "MANAGER")
                        // Alertes
                        .requestMatchers(HttpMethod.GET, "/api/alerts/**")
                                .hasAnyRole("ADMIN", "OPERATOR", "MANAGER", "ANALYST")
                        .requestMatchers(HttpMethod.POST, "/api/alerts")
                                .hasAnyRole("ADMIN", "OPERATOR", "MANAGER")
                        .requestMatchers(HttpMethod.PATCH, "/api/alerts/**")
                                .hasAnyRole("ADMIN", "OPERATOR", "MANAGER")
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
