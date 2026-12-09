package com.sosi.medicalservices.controller;

import com.sosi.medicalservices.dto.AppointmentRequest;
import com.sosi.medicalservices.dto.AppointmentResponse;
import com.sosi.medicalservices.entity.AppointmentStatus;
import com.sosi.medicalservices.service.AppointmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;

@RestController
@Validated
@RequestMapping("/api/rendez-vous")
@Tag(name = "Rendez-vous", description = "Création, consultation, modification et annulation")
public class AppointmentController {
    private final AppointmentService service;
    public AppointmentController(AppointmentService service) { this.service = service; }

    @GetMapping
    public List<AppointmentResponse> findAll(@RequestParam(required = false) @Positive Long patientId,
                                             @RequestParam(required = false) @Positive Long medecinId,
                                             @RequestParam(required = false) @Positive Long hopitalId,
                                             @RequestParam(required = false) AppointmentStatus statut) {
        return service.findAll(patientId, medecinId, hopitalId, statut);
    }

    @GetMapping("/{id}") public AppointmentResponse findById(@PathVariable @Positive Long id) { return service.findById(id); }

    @PostMapping
    public ResponseEntity<AppointmentResponse> create(@Valid @RequestBody AppointmentRequest request) {
        AppointmentResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public AppointmentResponse update(@PathVariable @Positive Long id, @Valid @RequestBody AppointmentRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/annulation")
    public AppointmentResponse cancel(@PathVariable @Positive Long id) { return service.cancel(id); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
