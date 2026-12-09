package com.sosi.aidedon;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Microservice "Aide & Don" de SOSI.
 * - Contacts et alertes d'urgence (personnes en situation de handicap / détresse)
 * - Don de sang et d'organes : donneurs, centres de don, demandes de don
 *
 * Il s'enregistre dans Eureka, lit sa config depuis le Config Server,
 * est protégé par Keycloak (JWT), appelle le User Service via OpenFeign
 * et publie des événements dans RabbitMQ.
 */
@SpringBootApplication
@EnableFeignClients
public class AideDonServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AideDonServiceApplication.class, args);
    }
}
