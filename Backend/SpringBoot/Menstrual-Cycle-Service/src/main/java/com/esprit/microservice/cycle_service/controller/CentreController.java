package com.esprit.microservice.cycle_service.controller;

import com.esprit.microservice.cycle_service.service.CentreService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/symptomes/centres")
public class CentreController {

    private final CentreService centreService;

    public CentreController(CentreService centreService) {
        this.centreService = centreService;
    }

    @GetMapping
    public List<Map<String, Object>> centres() {
        return centreService.centres();
    }

    @GetMapping("/{id}")
    public Map<String, Object> centre(@PathVariable Long id) {
        return centreService.centre(id);
    }

    @GetMapping("/region/{region}")
    public List<Map<String, Object>> parRegion(@PathVariable String region) {
        return centreService.centresParRegion(region);
    }
}