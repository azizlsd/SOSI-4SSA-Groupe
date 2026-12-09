package com.sosi.bienetre.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Publication asynchrone des événements dans RabbitMQ.
 * Si RabbitMQ est indisponible, on journalise l'erreur sans bloquer l'utilisateur :
 * l'analyse est déjà enregistrée en base.
 */
@Component
public class BienEtreEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(BienEtreEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final boolean enabled;

    public BienEtreEventPublisher(RabbitTemplate rabbitTemplate,
                                  @Value("${sosi.messaging.enabled:true}") boolean enabled) {
        this.rabbitTemplate = rabbitTemplate;
        this.enabled = enabled;
    }

    public void publierRecommandation(RecommandationEvent event) {
        if (!enabled) {
            log.info("[RabbitMQ désactivé] Événement non envoyé dans {} : {}", RabbitConfig.RECOMMANDATION_QUEUE, event);
            return;
        }
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.RECOMMANDATION_QUEUE, event);
            log.info("Événement envoyé dans la file {}", RabbitConfig.RECOMMANDATION_QUEUE);
        } catch (Exception ex) {
            log.warn("RabbitMQ indisponible, événement non envoyé : {}", ex.getMessage());
        }
    }
}
