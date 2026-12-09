package com.sosi.bienetre.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Plan B si le User Service ne répond pas : l'analyse se fait quand même,
 * simplement sans l'âge et le sexe.
 */
@Component
public class UserClientFallback implements UserClient {

    private static final Logger log = LoggerFactory.getLogger(UserClientFallback.class);

    @Override
    public UserDto getUserByKeycloakId(String keycloakId) {
        log.warn("User Service indisponible : profil de {} non récupéré (fallback)", keycloakId);
        return null;
    }
}
