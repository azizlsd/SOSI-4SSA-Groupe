package com.sosi.aidedon.controller;

import com.sosi.aidedon.dto.CentreDonDtos.CentreDonRequest;
import com.sosi.aidedon.dto.CentreDonDtos.CentreDonResponse;
import com.sosi.aidedon.service.CentreDonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aide-don/centres")
@Tag(name = "Centres de don", description = "Centres de transfusion et de prélèvement")
public class CentreDonController {

    private final CentreDonService service;

    public CentreDonController(CentreDonService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les centres (filtre optionnel par région) - public")
    public List<CentreDonResponse> lister(@RequestParam(required = false) String region) {
        return service.lister(region);
    }

    @GetMapping("/proches")
    @Operation(summary = "Centres les plus proches de ma position (géolocalisation) - public")
    public List<CentreDonResponse> proches(@RequestParam double lat,
                                           @RequestParam double lon,
                                           @RequestParam(defaultValue = "30") double rayonKm) {
        return service.proches(lat, lon, rayonKm);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'un centre - public")
    public CentreDonResponse parId(@PathVariable Long id) {
        return service.parId(id);
    }

    @PostMapping
    @PreAuthorize("@currentUser.isAdmin()")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter un centre (admin)")
    public CentreDonResponse creer(@Valid @RequestBody CentreDonRequest req) {
        return service.creer(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@currentUser.isAdmin()")
    @Operation(summary = "Modifier un centre (admin)")
    public CentreDonResponse modifier(@PathVariable Long id, @Valid @RequestBody CentreDonRequest req) {
        return service.modifier(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@currentUser.isAdmin()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un centre (admin)")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
