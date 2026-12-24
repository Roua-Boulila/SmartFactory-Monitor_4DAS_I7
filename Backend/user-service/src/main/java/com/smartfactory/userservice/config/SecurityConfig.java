
package com.smartfactory.userservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

 @Bean
 public SecurityFilterChain securityFilterChain(HttpSecurity http)
         throws Exception {

  JwtGrantedAuthoritiesConverter authoritiesConverter =
          new JwtGrantedAuthoritiesConverter();

  authoritiesConverter.setAuthoritiesClaimName("realm_access.roles");
  authoritiesConverter.setAuthorityPrefix("ROLE_");

  JwtAuthenticationConverter jwtConverter =
          new JwtAuthenticationConverter();

  jwtConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

  return http
          .csrf(csrf -> csrf.disable())
          .sessionManagement(session ->
                  session.sessionCreationPolicy(
                          SessionCreationPolicy.STATELESS))
          .authorizeHttpRequests(auth -> auth
                  .requestMatchers(
                          "/swagger-ui/**",
                          "/swagger-ui.html",
                          "/v3/api-docs/**",
                          "/actuator/health",
                          "/h2-console/**"
                  ).permitAll()
                  .anyRequest().authenticated()
          )
          .headers(headers ->
                  headers.frameOptions(frame -> frame.sameOrigin()))
          .oauth2ResourceServer(oauth2 ->
                  oauth2.jwt(jwt ->
                          jwt.jwtAuthenticationConverter(jwtConverter)))
          .build();
 }
}
