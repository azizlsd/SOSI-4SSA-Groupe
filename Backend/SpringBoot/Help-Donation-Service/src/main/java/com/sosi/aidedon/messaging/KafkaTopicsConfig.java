package com.sosi.aidedon.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/** Création automatique des topics au démarrage (si Kafka est activé). */
@Configuration
@ConditionalOnProperty(name = "sosi.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class KafkaTopicsConfig {

    @Bean
    public NewTopic topicUrgences(@Value("${sosi.kafka.topics.urgences:sosi.urgences}") String nom) {
        return TopicBuilder.name(nom).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic topicDemandesDon(@Value("${sosi.kafka.topics.demandes-don:sosi.demandes-don}") String nom) {
        return TopicBuilder.name(nom).partitions(3).replicas(1).build();
    }
}
