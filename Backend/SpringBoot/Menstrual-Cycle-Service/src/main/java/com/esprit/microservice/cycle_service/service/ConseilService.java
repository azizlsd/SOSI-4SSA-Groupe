package com.esprit.microservice.cycle_service.service;

import com.esprit.microservice.cycle_service.client.TraitementClient;
import com.esprit.microservice.cycle_service.dto.TraitementDto;
import com.esprit.microservice.cycle_service.entity.Symptome;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ConseilService {

    private static final Logger log = LoggerFactory.getLogger(ConseilService.class);

    private final SymptomeService symptomeService;
    private final TraitementClient traitementClient;

    public ConseilService(SymptomeService symptomeService, TraitementClient traitementClient) {
        this.symptomeService = symptomeService;
        this.traitementClient = traitementClient;
    }

    public List<TraitementDto> conseilsPourSymptome(Long symptomeId) {
        Symptome s = symptomeService.findById(symptomeId);
        try {
            return traitementClient.parSymptome(s.getType());   // appel synchrone
        } catch (FeignException.NotFound e) {
            return List.of();
        } catch (FeignException e) {
            log.warn("Service traitements indisponible : {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le service Traitements est indisponible");
        }
    }
}