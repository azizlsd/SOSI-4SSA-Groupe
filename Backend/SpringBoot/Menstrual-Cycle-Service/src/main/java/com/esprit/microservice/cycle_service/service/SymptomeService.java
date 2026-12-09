package com.esprit.microservice.cycle_service.service;

import com.esprit.microservice.cycle_service.config.RabbitConfig;
import com.esprit.microservice.cycle_service.entity.Cycle;
import com.esprit.microservice.cycle_service.entity.Symptome;
import com.esprit.microservice.cycle_service.event.SymptomeIntenseEvent;
import com.esprit.microservice.cycle_service.repository.SymptomeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SymptomeService {

    private static final Logger log = LoggerFactory.getLogger(SymptomeService.class);
    private static final int SEUIL_INTENSE = 8;

    private final SymptomeRepository symptomeRepository;
    private final CycleService cycleService;
    private final RabbitTemplate rabbitTemplate;

    public SymptomeService(SymptomeRepository symptomeRepository,
                           CycleService cycleService,
                           RabbitTemplate rabbitTemplate) {
        this.symptomeRepository = symptomeRepository;
        this.cycleService = cycleService;
        this.rabbitTemplate = rabbitTemplate;
    }

    public List<Symptome> findAll() { return symptomeRepository.findAll(); }

    public List<Symptome> findByCycle(Long cycleId) { return symptomeRepository.findByCycleId(cycleId); }

    public Symptome findById(Long id) {
        return symptomeRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Symptôme " + id + " introuvable"));
    }

    public Symptome create(Symptome symptome) {
        Cycle cycle = cycleService.findById(symptome.getCycleId()); // 404 si le cycle n'existe pas
        symptome.setIdSymptome(null);
        Symptome saved = symptomeRepository.save(symptome);

        // Communication ASYNCHRONE : alerte si le symptôme est intense
        if (saved.getIntensite() >= SEUIL_INTENSE) {
            try {
                rabbitTemplate.convertAndSend(RabbitConfig.SYMPTOME_QUEUE,
                        new SymptomeIntenseEvent(saved.getCycleId(), cycle.getUtilisatriceId(),
                                saved.getType(), saved.getIntensite(), saved.getDateObservation()));
                log.info("Alerte envoyée dans {} (intensité {})", RabbitConfig.SYMPTOME_QUEUE, saved.getIntensite());
            } catch (Exception e) {
                log.warn("RabbitMQ indisponible, alerte non envoyée : {}", e.getMessage());
            }
        }
        return saved;
    }

    public void delete(Long id) {
        symptomeRepository.delete(findById(id));
    }
}