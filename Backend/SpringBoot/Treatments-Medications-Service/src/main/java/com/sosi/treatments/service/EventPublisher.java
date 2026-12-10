package com.sosi.treatments.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sosi.treatments.entity.Rappel;
import com.sosi.treatments.event.RappelEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class EventPublisher {
    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);
    private final KafkaTemplate<String,String> kafkaTemplate;
    private final ObjectMapper mapper;
    public EventPublisher(KafkaTemplate<String,String> kafkaTemplate, ObjectMapper mapper){this.kafkaTemplate=kafkaTemplate;this.mapper=mapper;}
    public void publish(Rappel rappel) {
        try {
            RappelEvent event = new RappelEvent(rappel.getIdRappel(), rappel.getTraitement().getIdTraitement(), rappel.getTraitement().getUserId(), rappel.getHeurePrise(), rappel.getJours(), rappel.isActif());
            kafkaTemplate.send("rappel-notifications", mapper.writeValueAsString(event)).whenComplete((result,error)->{if(error!=null) log.warn("Kafka reminder publication failed: {}",error.getMessage());});
        } catch (Exception e) { log.warn("Reminder event serialization/publication failed: {}", e.getMessage()); }
    }
}
