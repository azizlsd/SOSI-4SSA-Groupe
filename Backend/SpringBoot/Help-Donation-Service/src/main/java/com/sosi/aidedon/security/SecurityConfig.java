package com.sosi.aidedon.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import java.util.*;

/**
 * Sécurité : le service est un "resource server" OAuth2.
 * Chaque requête doit porter un JWT émis par Keycloak (Authorization: Bearer ...).
 * Les rôles du realm Keycloak (realm_access.roles) deviennent des ROLE_xxx Spring.
 *
 * sosi.security.enabled=false permet de tester en local sans Keycloak (tout est ouvert).
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    public static final String ROLE_ADMIN = "ADMIN";

    @Value("${sosi.security.enabled:true}")
    private boolean securityEnabled;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        if (!securityEnabled) {
            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
            return http.build();
        }

        http.authorizeHttpRequests(auth -> auth
                        // Documentation et supervision
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        // Consultation publique des centres de don
                        .requestMatchers(HttpMethod.GET, "/api/aide-don/centres/**").permitAll()
                        // Gestion des centres : admin uniquement
                        .requestMatchers("/api/aide-don/centres/**").hasRole(ROLE_ADMIN)
                        .requestMatchers("/api/aide-don/statistiques").hasRole(ROLE_ADMIN)
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakConverter())));

        return http.build();
    }

    /**
     * Lit les rôles Keycloak : realm_access.roles + resource_access.<client>.roles
     * (volontairement PAS un @Bean : Spring MVC enregistrerait ce lambda comme Converter global
     * et le démarrage échouerait avec "Unable to determine source type <S> and target type <T>").
     */
    private Converter<Jwt, AbstractAuthenticationToken> keycloakConverter() {
        return jwt -> {
            Set<GrantedAuthority> authorities = new HashSet<>();

            Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
            if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> roles) {
                roles.forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r.toString().toUpperCase())));
            }

            Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
            if (resourceAccess != null) {
                resourceAccess.values().forEach(client -> {
                    if (client instanceof Map<?, ?> c && c.get("roles") instanceof Collection<?> roles) {
                        roles.forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r.toString().toUpperCase())));
                    }
                });
            }

            String nom = Optional.ofNullable(jwt.getClaimAsString("preferred_username")).orElse(jwt.getSubject());
            return new JwtAuthenticationToken(jwt, authorities, nom);
        };
    }
}
