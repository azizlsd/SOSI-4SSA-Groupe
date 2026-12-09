package com.sosi.medicalservices.controller;

import com.sosi.medicalservices.dto.HospitalRequest;
import com.sosi.medicalservices.dto.HospitalResponse;
import com.sosi.medicalservices.service.HospitalService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/hopitaux")
@Tag(name = "Hôpitaux", description = "Gestion des établissements hospitaliers")
public class HospitalController {
    private final HospitalService service;
    public HospitalController(HospitalService service) { this.service = service; }

    @GetMapping
    public List<HospitalResponse> findAll(@RequestParam(required = false) String q,
                                          @RequestParam(required = false) Boolean serviceUrgenceDispo) {
        return service.findAll(q, serviceUrgenceDispo);
    }

    @GetMapping("/{id}") public HospitalResponse findById(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    public ResponseEntity<HospitalResponse> create(@Valid @RequestBody HospitalRequest request) {
        HospitalResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public HospitalResponse update(@PathVariable Long id, @Valid @RequestBody HospitalRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
