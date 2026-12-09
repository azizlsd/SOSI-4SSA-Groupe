package com.sosi.bienetre.messaging;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Message envoyé dans RabbitMQ (file recommandationQueue) après chaque analyse.
 * Le service de notifications s'en sert pour envoyer des rappels personnalisés.
 * alerte = true quand le stress est négatif (DISTRESS) : notification prioritaire.
 */
public record RecommandationEvent(
        Long idPrediction,
        String userId,
        String typeStress,
        String libelle,
        double scoreStress,
        boolean alerte,
        List<String> recommandations,
        LocalDateTime date
) {
}
