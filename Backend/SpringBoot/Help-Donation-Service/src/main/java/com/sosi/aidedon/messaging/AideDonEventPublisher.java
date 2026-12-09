package com.sosi.aidedon.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Publication asynchrone des événements dans RabbitMQ.
 * Si RabbitMQ est indisponible, on journalise l'erreur sans bloquer l'utilisateur :
 * la donnée est déjà enregistrée en base.
 */
@Component
public class AideDonEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(AideDonEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final boolean enabled;

    public AideDonEventPublisher(RabbitTemplate rabbitTemplate,
                                 @Value("${sosi.messaging.enabled:true}") boolean enabled) {
        this.rabbitTemplate = rabbitTemplate;
        this.enabled = enabled;
    }

    public void publierUrgence(UrgenceEvent event) {
        envoyer(RabbitConfig.URGENCE_QUEUE, event);
    }

    public void publierDemandeDon(DemandeDonEvent event) {
        envoyer(RabbitConfig.DEMANDE_DON_QUEUE, event);
    }

    private void envoyer(String queue, Object event) {
        if (!enabled) {
            log.info("[RabbitMQ désactivé] Événement non envoyé dans {} : {}", queue, event);
            return;
        }
        try {
            rabbitTemplate.convertAndSend(queue, event);
            log.info("Événement envoyé dans la file {}", queue);
        } catch (Exception ex) {
            log.warn("RabbitMQ indisponible, événement non envoyé dans {} : {}", queue, ex.getMessage());
        }
    }
}
