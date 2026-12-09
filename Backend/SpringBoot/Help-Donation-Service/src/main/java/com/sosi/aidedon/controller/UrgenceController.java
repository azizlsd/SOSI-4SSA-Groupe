package com.sosi.aidedon.controller;

import com.sosi.aidedon.dto.UrgenceDtos.ChangementStatutRequest;
import com.sosi.aidedon.dto.UrgenceDtos.UrgenceRequest;
import com.sosi.aidedon.dto.UrgenceDtos.UrgenceResponse;
import com.sosi.aidedon.security.CurrentUser;
import com.sosi.aidedon.service.UrgenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aide-don/urgences")
@Tag(name = "Urgences (SOS)", description = "Déclenchement et suivi des alertes d'urgence")
public class UrgenceController {

    private final UrgenceService service;
    private final CurrentUser currentUser;

    public UrgenceController(UrgenceService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Déclencher un SOS", description = "Enregistre l'alerte et prévient les contacts via RabbitMQ")
    public UrgenceResponse declencher(@Valid @RequestBody UrgenceRequest req) {
        return service.declencher(currentUser.id(), req);
    }

    @GetMapping("/mes")
    @Operation(summary = "Historique de mes alertes")
    public List<UrgenceResponse> mesUrgences() {
        return service.mesUrgences(currentUser.id());
    }

    @GetMapping("/actives")
    @PreAuthorize("@currentUser.isAdmin()")
    @Operation(summary = "Alertes en attente / en cours (admin)")
    public List<UrgenceResponse> actives() {
        return service.urgencesActives();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'une alerte (la mienne, ou toutes pour l'admin)")
    public UrgenceResponse detail(@PathVariable Long id) {
        return service.detail(id, currentUser.id(), currentUser.isAdmin());
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Changer le statut", description = "L'utilisateur peut annuler ; l'admin peut prendre en charge / clôturer")
    public UrgenceResponse changerStatut(@PathVariable Long id, @Valid @RequestBody ChangementStatutRequest req) {
        return service.changerStatut(id, req.statut(), currentUser.id(), currentUser.isAdmin());
    }
}
