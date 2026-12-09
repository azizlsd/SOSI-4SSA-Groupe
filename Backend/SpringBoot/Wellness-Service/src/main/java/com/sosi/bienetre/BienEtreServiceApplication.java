package com.sosi.bienetre;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * SOSI - Microservice Bien-être.
 * L'utilisateur remplit un questionnaire (stress, sommeil, anxiété, pressions…),
 * le service analyse son niveau de stress et lui donne des recommandations personnalisées.
 * Il s'enregistre dans Eureka, appelle le User Service avec OpenFeign
 * et publie ses recommandations dans RabbitMQ.
 */
@SpringBootApplication
@EnableFeignClients
public class BienEtreServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BienEtreServiceApplication.class, args);
    }
}
