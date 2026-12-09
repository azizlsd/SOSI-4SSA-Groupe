package com.esprit.microservice.cycle_service.service;

import com.esprit.microservice.cycle_service.entity.Symptome;
import com.esprit.microservice.cycle_service.repository.SymptomeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SymptomeService {

    private final SymptomeRepository symptomeRepository;
    private final CycleService cycleService;

    public SymptomeService(SymptomeRepository symptomeRepository, CycleService cycleService) {
        this.symptomeRepository = symptomeRepository;
        this.cycleService = cycleService;
    }

    public List<Symptome> findAll() { return symptomeRepository.findAll(); }

    public List<Symptome> findByCycle(Long cycleId) { return symptomeRepository.findByCycleId(cycleId); }

    public Symptome findById(Long id) {
        return symptomeRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Symptôme " + id + " introuvable"));
    }

    public Symptome create(Symptome symptome) {
        cycleService.findById(symptome.getCycleId()); // 404 si le cycle n'existe pas
        symptome.setIdSymptome(null);
        return symptomeRepository.save(symptome);
    }

    public void delete(Long id) {
        symptomeRepository.delete(findById(id));
    }
}