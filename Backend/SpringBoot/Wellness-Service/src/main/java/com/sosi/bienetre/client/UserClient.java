package com.sosi.bienetre.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Communication synchrone (REST) avec le User Service, trouvé grâce à Eureka (par son nom).
 * Sert à compléter l'âge et le sexe quand le questionnaire ne les donne pas.
 * fallback : réponse de secours si le User Service est indisponible (Circuit Breaker Resilience4j).
 */
@FeignClient(
        name = "${sosi.clients.user-service.name:user-service}",
        fallback = UserClientFallback.class
)
public interface UserClient {

    @GetMapping("${sosi.clients.user-service.path}")
    UserDto getUserByKeycloakId(@PathVariable("keycloakId") String keycloakId);
}
