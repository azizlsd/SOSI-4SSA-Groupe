package com.sosi.medicalservices.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "medical.messaging.rabbitmq", name = "enabled", havingValue = "true")
public class RabbitMqConfiguration {
    @Bean TopicExchange appointmentExchange(@Value("${medical.messaging.rabbitmq.exchange}") String name) {
        return new TopicExchange(name, true, false);
    }

    @Bean Queue appointmentCreatedQueue(@Value("${medical.messaging.rabbitmq.queue}") String name) {
        return new Queue(name, true);
    }

    @Bean Binding appointmentCreatedBinding(Queue appointmentCreatedQueue, TopicExchange appointmentExchange,
            @Value("${medical.messaging.rabbitmq.routing-key}") String routingKey) {
        return BindingBuilder.bind(appointmentCreatedQueue).to(appointmentExchange).with(routingKey);
    }
}
