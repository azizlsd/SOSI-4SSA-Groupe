package com.sosi.aidedon.controller;

import com.sosi.aidedon.dto.DonneurDtos.DonneurRequest;
import com.sosi.aidedon.dto.DonneurDtos.DonneurResponse;
import com.sosi.aidedon.entity.enums.GroupeSanguin;
import com.sosi.aidedon.security.CurrentUser;
import com.sosi.aidedon.service.DonneurService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aide-don/donneurs")
@Tag(name = "Donneurs", description = "Inscription des donneurs de sang / d'organes")
public class DonneurController {

    private final DonneurService service;
    private final CurrentUser currentUser;

    public DonneurController(DonneurService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    // ---- Espace du donneur connecté ----

    @PostMapping("/moi")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "M'inscrire comme donneur")
    public DonneurResponse inscrire(@Valid @RequestBody DonneurRequest req) {
        return service.inscrire(currentUser.id(), req);
    }

    @GetMapping("/moi")
    @Operation(summary = "Mon profil donneur (avec mon éligibilité)")
    public DonneurResponse monProfil() {
        return service.monProfil(currentUser.id());
    }

    @PutMapping("/moi")
    @Operation(summary = "Modifier mon profil donneur")
    public DonneurResponse modifier(@Valid @RequestBody DonneurRequest req) {
        return service.modifierMonProfil(currentUser.id(), req);
    }

    @PostMapping("/moi/don")
    @Operation(summary = "Déclarer que je viens de donner mon sang")
    public DonneurResponse enregistrerDon() {
        return service.enregistrerDon(currentUser.id());
    }

    @DeleteMapping("/moi")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Me désinscrire")
    public void desinscrire() {
        service.desinscrire(currentUser.id());
    }

    // ---- Recherche ----

    @GetMapping("/compatibles")
    @Operation(summary = "Donneurs éligibles compatibles avec un groupe sanguin, dans une région")
    public List<DonneurResponse> compatibles(@RequestParam GroupeSanguin groupe, @RequestParam String region) {
        return service.rechercherCompatibles(groupe, region);
    }

    // ---- Administration ----

    @GetMapping
    @PreAuthorize("@currentUser.isAdmin()")
    @Operation(summary = "Tous les donneurs (admin)")
    public List<DonneurResponse> tous() {
        return service.tous();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@currentUser.isAdmin()")
    @Operation(summary = "Un donneur (admin)")
    public DonneurResponse parId(@PathVariable Long id) {
        return service.parId(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@currentUser.isAdmin()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un donneur (admin)")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
