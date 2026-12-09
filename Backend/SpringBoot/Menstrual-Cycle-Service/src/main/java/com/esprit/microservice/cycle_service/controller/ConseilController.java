package com.esprit.microservice.cycle_service.controller;

import com.esprit.microservice.cycle_service.dto.TraitementDto;
import com.esprit.microservice.cycle_service.service.ConseilService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/symptomes")
public class ConseilController {

    private final ConseilService conseilService;

    public ConseilController(ConseilService conseilService) {
        this.conseilService = conseilService;
    }

    @GetMapping("/{id}/conseils")
    public List<TraitementDto> conseils(@PathVariable Long id) {
        return conseilService.conseilsPourSymptome(id);
    }
}