package com.sosi.aidedon.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Communication synchrone (REST) avec le User Service, découvert via Eureka.
 * - name : nom du service dans Eureka (configurable)
 * - path : URL de l'endpoint "utilisateur par id Keycloak" (configurable, à aligner avec l'équipe)
 * - fallback : réponse de secours si le User Service est indisponible (Circuit Breaker Resilience4j)
 */
@FeignClient(
        name = "${sosi.clients.user-service.name:user-service}",
        fallback = UserClientFallback.class
)
public interface UserClient {

    @GetMapping("${sosi.clients.user-service.path}")
    UserDto getUserByKeycloakId(@PathVariable("keycloakId") String keycloakId);
}
