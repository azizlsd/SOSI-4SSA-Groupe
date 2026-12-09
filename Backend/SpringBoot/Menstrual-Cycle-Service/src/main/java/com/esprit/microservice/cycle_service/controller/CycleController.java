package com.esprit.microservice.cycle_service.controller;

import com.esprit.microservice.cycle_service.entity.Cycle;
import com.esprit.microservice.cycle_service.entity.PredictionCycle;
import com.esprit.microservice.cycle_service.service.CycleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cycles")
public class CycleController {

    private final CycleService service;

    public CycleController(CycleService service) { this.service = service; }

    @GetMapping
    public List<Cycle> all(@RequestParam(required = false) Long utilisatriceId) {
        return utilisatriceId == null ? service.findAll() : service.findByUtilisatrice(utilisatriceId);
    }

    @GetMapping("/{id}")
    public Cycle get(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cycle create(@Valid @RequestBody Cycle cycle) { return service.create(cycle); }

    @PutMapping("/{id}")
    public Cycle update(@PathVariable Long id, @Valid @RequestBody Cycle cycle) {
        return service.update(id, cycle);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }

    @PostMapping("/{id}/prediction")
    @ResponseStatus(HttpStatus.CREATED)
    public PredictionCycle predire(@PathVariable Long id) { return service.calculerPrediction(id); }

    @GetMapping("/{id}/prediction")
    public PredictionCycle prediction(@PathVariable Long id) { return service.dernierePrediction(id); }
}