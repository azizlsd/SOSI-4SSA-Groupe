package com.sosi.aidedon.controller;

import com.sosi.aidedon.dto.StatistiquesResponse;
import com.sosi.aidedon.service.StatistiquesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aide-don/statistiques")
@Tag(name = "Statistiques", description = "Tableau de bord du service (admin)")
public class StatistiquesController {

    private final StatistiquesService service;

    public StatistiquesController(StatistiquesService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("@currentUser.isAdmin()")
    @Operation(summary = "Chiffres clés : donneurs par groupe, demandes ouvertes, urgences actives")
    public StatistiquesResponse statistiques() {
        return service.calculer();
    }
}
