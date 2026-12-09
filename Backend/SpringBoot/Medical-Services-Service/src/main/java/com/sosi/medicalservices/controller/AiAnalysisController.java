package com.sosi.medicalservices.controller;

import com.sosi.medicalservices.dto.AiAnalysisRequest;
import com.sosi.medicalservices.dto.AiAnalysisResponse;
import com.sosi.medicalservices.service.AiAnalysisService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/analyses")
@Tag(name = "Analyses enregistrées", description = "Gestion de données d'analyse fournies par le client; aucun diagnostic n'est calculé")
public class AiAnalysisController {
    private final AiAnalysisService service;
    public AiAnalysisController(AiAnalysisService service) { this.service = service; }

    @GetMapping public List<AiAnalysisResponse> findAll() { return service.findAll(); }
    @GetMapping("/{id}") public AiAnalysisResponse findById(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    public ResponseEntity<AiAnalysisResponse> create(@Valid @RequestBody AiAnalysisRequest request) {
        AiAnalysisResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public AiAnalysisResponse update(@PathVariable Long id, @Valid @RequestBody AiAnalysisRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
