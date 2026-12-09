package com.sosi.aidedon.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI : http://localhost:8084/swagger-ui.html
 * Bouton "Authorize" : coller le token JWT obtenu depuis Keycloak.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "SOSI - Service Aide & Don",
                version = "1.0.0",
                description = "Contacts et alertes d'urgence, donneurs, centres et demandes de don de sang / d'organes"
        ),
        security = @SecurityRequirement(name = "keycloak")
)
@SecurityScheme(name = "keycloak", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
