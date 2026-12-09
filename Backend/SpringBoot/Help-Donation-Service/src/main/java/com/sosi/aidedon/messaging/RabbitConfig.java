package com.sosi.aidedon.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ : déclaration des files (queues) et envoi des messages en JSON.
 * Les files sont "durables" : elles survivent à un redémarrage de RabbitMQ.
 */
@Configuration
public class RabbitConfig {

    /** SOS déclenchés / changements de statut (lue par le service de notifications). */
    public static final String URGENCE_QUEUE = "urgenceQueue";
    /** Nouvelles demandes de don, avec la liste des donneurs compatibles à alerter. */
    public static final String DEMANDE_DON_QUEUE = "demandeDonQueue";

    @Bean
    public Queue urgenceQueue() {
        return new Queue(URGENCE_QUEUE, true);
    }

    @Bean
    public Queue demandeDonQueue() {
        return new Queue(DEMANDE_DON_QUEUE, true);
    }

    /** Les événements (records Java) sont convertis en JSON. */
    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
