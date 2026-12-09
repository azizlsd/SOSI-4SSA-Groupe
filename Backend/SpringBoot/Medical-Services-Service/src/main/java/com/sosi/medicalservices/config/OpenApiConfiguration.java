package com.sosi.medicalservices.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "SOSI — Gestion des services médicaux",
        version = "1.0.0",
        description = "API de gestion des hôpitaux, rendez-vous et données d'analyse enregistrées. " +
                "Les analyses sont des données saisies et ne constituent pas un diagnostic médical."))
public class OpenApiConfiguration {
}
