package com.esprit.microservice.cycle_service.service;

import com.esprit.microservice.cycle_service.config.RabbitConfig;
import com.esprit.microservice.cycle_service.entity.Cycle;
import com.esprit.microservice.cycle_service.entity.PredictionCycle;
import com.esprit.microservice.cycle_service.event.PredictionCalculeeEvent;
import com.esprit.microservice.cycle_service.repository.CycleRepository;
import com.esprit.microservice.cycle_service.repository.PredictionCycleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class CycleService {

    private static final Logger log = LoggerFactory.getLogger(CycleService.class);

    private final CycleRepository cycleRepository;
    private final PredictionCycleRepository predictionRepository;
    private final RabbitTemplate rabbitTemplate;

    public CycleService(CycleRepository cycleRepository,
                        PredictionCycleRepository predictionRepository,
                        RabbitTemplate rabbitTemplate) {
        this.cycleRepository = cycleRepository;
        this.predictionRepository = predictionRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public List<Cycle> findAll() { return cycleRepository.findAll(); }

    public List<Cycle> findByUtilisatrice(Long utilisatriceId) {
        return cycleRepository.findByUtilisatriceId(utilisatriceId);
    }

    public Cycle findById(Long id) {
        return cycleRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Cycle " + id + " introuvable"));
    }

    public Cycle create(Cycle cycle) {
        cycle.setIdCycle(null);
        return cycleRepository.save(cycle);
    }

    public Cycle update(Long id, Cycle data) {
        Cycle cycle = findById(id);
        cycle.setUtilisatriceId(data.getUtilisatriceId());
        cycle.setDateDebutM(data.getDateDebutM());
        cycle.setDatefinM(data.getDatefinM());
        return cycleRepository.save(cycle);
    }

    public void delete(Long id) {
        cycleRepository.delete(findById(id));
    }

    public PredictionCycle calculerPrediction(Long idCycle) {
        Cycle cycle = findById(idCycle);
        LocalDate prochaine = cycle.getDateDebutM().plusDays(28);
        LocalDate ovulation = prochaine.minusDays(14);

        PredictionCycle p = new PredictionCycle();
        p.setCycleId(idCycle);
        p.setDateProchaineMenstruation(prochaine);
        p.setDateOvulation(ovulation);
        p.setPeriodeFertileDebut(ovulation.minusDays(5));
        p.setPeriodeFertileFin(ovulation.plusDays(1));
        PredictionCycle saved = predictionRepository.save(p);

        // Communication ASYNCHRONE : on prévient le service de notification
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.PREDICTION_QUEUE,
                    new PredictionCalculeeEvent(idCycle, cycle.getUtilisatriceId(),
                            prochaine, ovulation));
            log.info("Message envoyé dans {} pour le cycle {}", RabbitConfig.PREDICTION_QUEUE, idCycle);
        } catch (Exception e) {
            log.warn("RabbitMQ indisponible, notification non envoyée : {}", e.getMessage());
        }
        return saved;
    }

    public PredictionCycle dernierePrediction(Long idCycle) {
        return predictionRepository.findTopByCycleIdOrderByIdPredictionDesc(idCycle).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucune prédiction pour le cycle " + idCycle));
    }
}