package com.esprit.microservice.cycle_service.controller;

import com.esprit.microservice.cycle_service.entity.Symptome;
import com.esprit.microservice.cycle_service.service.SymptomeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/symptomes")
public class SymptomeController {

    private final SymptomeService service;

    public SymptomeController(SymptomeService service) { this.service = service; }

    @GetMapping
    public List<Symptome> all(@RequestParam(required = false) Long cycleId) {
        return cycleId == null ? service.findAll() : service.findByCycle(cycleId);
    }

    @GetMapping("/{id}")
    public Symptome get(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Symptome create(@Valid @RequestBody Symptome symptome) { return service.create(symptome); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}