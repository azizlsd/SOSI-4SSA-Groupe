package com.sosi.bienetre.client;

import com.sosi.bienetre.security.CurrentUser;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Propage le token JWT de l'utilisateur vers les autres microservices appelés via Feign,
 * pour qu'ils puissent eux aussi vérifier l'identité auprès de Keycloak.
 */
@Configuration
public class FeignTokenRelayConfig {

    @Bean
    public RequestInterceptor bearerTokenRelay(CurrentUser currentUser) {
        return template -> {
            String token = currentUser.bearerToken();
            if (token != null) {
                template.header("Authorization", "Bearer " + token);
            }
        };
    }
}
