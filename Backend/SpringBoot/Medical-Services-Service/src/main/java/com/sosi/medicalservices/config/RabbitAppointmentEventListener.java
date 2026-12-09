package com.sosi.medicalservices.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sosi.medicalservices.service.AppointmentCreatedEvent;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "medical.messaging.rabbitmq", name = "enabled", havingValue = "true")
public class RabbitAppointmentEventListener {
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final String exchange;
    private final String routingKey;

    public RabbitAppointmentEventListener(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper,
            @Value("${medical.messaging.rabbitmq.exchange}") String exchange,
            @Value("${medical.messaging.rabbitmq.routing-key}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(AppointmentCreatedEvent event) throws JsonProcessingException {
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        properties.setMessageId(event.eventId().toString());
        rabbitTemplate.send(exchange, routingKey, new Message(objectMapper.writeValueAsBytes(event), properties));
    }
}
