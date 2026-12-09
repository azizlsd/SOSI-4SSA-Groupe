package com.sosi.aidedon.controller;

import com.sosi.aidedon.dto.DemandeDonDtos.ChangementStatutDemandeRequest;
import com.sosi.aidedon.dto.DemandeDonDtos.DemandeDonRequest;
import com.sosi.aidedon.dto.DemandeDonDtos.DemandeDonResponse;
import com.sosi.aidedon.entity.enums.StatutDemande;
import com.sosi.aidedon.entity.enums.TypeDemande;
import com.sosi.aidedon.security.CurrentUser;
import com.sosi.aidedon.service.DemandeDonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aide-don/demandes")
@Tag(name = "Demandes de don", description = "Demandes de sang ou d'organes")
public class DemandeDonController {

    private final DemandeDonService service;
    private final CurrentUser currentUser;

    public DemandeDonController(DemandeDonService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Publier une demande de don",
            description = "Alerte automatiquement (RabbitMQ) les donneurs compatibles de la région")
    public DemandeDonResponse creer(@Valid @RequestBody DemandeDonRequest req) {
        return service.creer(currentUser.id(), req);
    }

    @GetMapping
    @Operation(summary = "Rechercher des demandes (filtres optionnels), les plus urgentes d'abord")
    public List<DemandeDonResponse> rechercher(@RequestParam(required = false) TypeDemande type,
                                               @RequestParam(required = false) StatutDemande statut,
                                               @RequestParam(required = false) String region) {
        return service.rechercher(type, statut, region);
    }

    @GetMapping("/mes")
    @Operation(summary = "Mes demandes")
    public List<DemandeDonResponse> mesDemandes() {
        return service.mesDemandes(currentUser.id());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'une demande")
    public DemandeDonResponse parId(@PathVariable Long id) {
        return service.parId(id);
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Changer le statut (auteur ou admin)")
    public DemandeDonResponse changerStatut(@PathVariable Long id, @Valid @RequestBody ChangementStatutDemandeRequest req) {
        return service.changerStatut(id, req.statut(), currentUser.id(), currentUser.isAdmin());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une demande (auteur ou admin)")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id, currentUser.id(), currentUser.isAdmin());
    }
}
