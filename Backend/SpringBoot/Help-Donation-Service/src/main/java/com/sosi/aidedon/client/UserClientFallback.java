package com.sosi.aidedon.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;

/**
 * Plan B si le User Service ne répond pas : l'alerte d'urgence part quand même,
 * simplement sans le nom de l'utilisateur. Une urgence ne doit jamais être bloquée.
 */
@Component
public class UserClientFallback implements UserClient {

    private static final Logger log = LoggerFactory.getLogger(UserClientFallback.class);

    @Override
    public UserDto getUserByKeycloakId(String keycloakId) {
        log.warn("User Service indisponible : utilisateur {} non enrichi (fallback)", keycloakId);
        return null;
    }
}
