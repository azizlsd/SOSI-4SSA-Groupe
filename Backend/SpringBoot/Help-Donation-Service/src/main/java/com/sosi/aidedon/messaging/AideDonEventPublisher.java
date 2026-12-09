package com.sosi.aidedon.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publication asynchrone des événements dans Kafka.
 * Si Kafka est indisponible, on journalise l'erreur sans bloquer l'utilisateur :
 * la donnée est déjà enregistrée en base.
 */
@Component
public class AideDonEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(AideDonEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final boolean enabled;
    private final String topicUrgences;
    private final String topicDemandes;

    public AideDonEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                                 @Value("${sosi.kafka.enabled:true}") boolean enabled,
                                 @Value("${sosi.kafka.topics.urgences:sosi.urgences}") String topicUrgences,
                                 @Value("${sosi.kafka.topics.demandes-don:sosi.demandes-don}") String topicDemandes) {
        this.kafkaTemplate = kafkaTemplate;
        this.enabled = enabled;
        this.topicUrgences = topicUrgences;
        this.topicDemandes = topicDemandes;
    }

    public void publierUrgence(UrgenceEvent event) {
        envoyer(topicUrgences, String.valueOf(event.idUrgence()), event);
    }

    public void publierDemandeDon(DemandeDonEvent event) {
        envoyer(topicDemandes, String.valueOf(event.idDemande()), event);
    }

    private void envoyer(String topic, String cle, Object event) {
        if (!enabled) {
            log.info("[Kafka désactivé] Événement non envoyé sur {} : {}", topic, event);
            return;
        }
        try {
            kafkaTemplate.send(topic, cle, event).whenComplete((res, ex) -> {
                if (ex != null) {
                    log.error("Échec d'envoi Kafka sur {} (clé {}) : {}", topic, cle, ex.getMessage());
                } else {
                    log.info("Événement envoyé sur {} [partition {}, offset {}]", topic,
                            res.getRecordMetadata().partition(), res.getRecordMetadata().offset());
                }
            });
        } catch (Exception ex) {
            log.error("Kafka indisponible, événement non envoyé sur {} : {}", topic, ex.getMessage());
        }
    }
}
