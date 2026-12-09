package com.esprit.microservice.cycle_service.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String PREDICTION_QUEUE = "predictionQueue";
    public static final String SYMPTOME_QUEUE = "symptomeQueue";

    @Bean
    public Queue predictionQueue() {
        return new Queue(PREDICTION_QUEUE, true);
    }

    @Bean
    public Queue symptomeQueue() {
        return new Queue(SYMPTOME_QUEUE, true);
    }

    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}