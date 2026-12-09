package com.esprit.microservice.cycle_service.service;

import com.esprit.microservice.cycle_service.client.AideDonClient;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class CentreService {

    private static final Logger log = LoggerFactory.getLogger(CentreService.class);
    private final AideDonClient aideDonClient;

    public CentreService(AideDonClient aideDonClient) {
        this.aideDonClient = aideDonClient;
    }

    public List<Map<String, Object>> centres() {
        try {
            return aideDonClient.listerCentres();            // appel synchrone 1
        } catch (FeignException e) {
            throw indisponible(e);
        }
    }

    public Map<String, Object> centre(Long id) {
        try {
            return aideDonClient.detailCentre(id);           // appel synchrone 2
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Centre " + id + " introuvable");
        } catch (FeignException e) {
            throw indisponible(e);
        }
    }

    public List<Map<String, Object>> centresParRegion(String region) {
        try {
            return aideDonClient.centresParRegion(region);   // appel synchrone 3
        } catch (FeignException e) {
            throw indisponible(e);
        }
    }

    private ResponseStatusException indisponible(FeignException e) {
        log.warn("Service Aide/Don indisponible : {}", e.getMessage());
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Le service Aide/Don est indisponible");
    }
}