package com.sosi.bienetre.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ : déclaration de la file et envoi des messages en JSON.
 * La file est "durable" : elle survit à un redémarrage de RabbitMQ.
 */
@Configuration
public class RabbitConfig {

    /** Résultats d'analyse + recommandations, lus par le service de notifications (rappels). */
    public static final String RECOMMANDATION_QUEUE = "recommandationQueue";

    @Bean
    public Queue recommandationQueue() {
        return new Queue(RECOMMANDATION_QUEUE, true);
    }

    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
