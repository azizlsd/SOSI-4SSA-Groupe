package com.sosi.bienetre.controller;

import com.sosi.bienetre.dto.*;
import com.sosi.bienetre.security.CurrentUser;
import com.sosi.bienetre.service.BienEtreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bien-etre")
@Tag(name = "Bien-être", description = "Questionnaire, prédiction du stress et recommandations")
public class BienEtreController {

    private final BienEtreService service;
    private final CurrentUser currentUser;

    public BienEtreController(BienEtreService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @PostMapping("/questionnaires")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Remplir le questionnaire de bien-être",
            description = "Analyse le stress, enregistre le résultat et envoie les recommandations (RabbitMQ)")
    public PredictionResponse soumettre(@Valid @RequestBody QuestionnaireRequest req) {
        return service.soumettre(currentUser.id(), req);
    }

    @GetMapping("/questionnaires/mes")
    @Operation(summary = "Mes questionnaires (réponses détaillées)")
    public List<QuestionnaireResponse> mesQuestionnaires() {
        return service.mesQuestionnaires(currentUser.id());
    }

    @GetMapping("/predictions/mes")
    @Operation(summary = "Historique de mes analyses")
    public List<PredictionResponse> mesPredictions() {
        return service.mesPredictions(currentUser.id());
    }

    @GetMapping("/predictions/mes/derniere")
    @Operation(summary = "Ma dernière analyse")
    public PredictionResponse maDernierePrediction() {
        return service.maDernierePrediction(currentUser.id());
    }

    @GetMapping("/predictions/mes/evolution")
    @Operation(summary = "Évolution de mon stress dans le temps (pour un graphique)")
    public EvolutionResponse monEvolution() {
        return service.monEvolution(currentUser.id());
    }

    @GetMapping("/predictions/{id}")
    @Operation(summary = "Détail d'une analyse (la mienne, ou toutes pour l'admin)")
    public PredictionResponse detail(@PathVariable Long id) {
        return service.detail(id, currentUser.id(), currentUser.isAdmin());
    }

    @DeleteMapping("/predictions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une analyse et son questionnaire")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id, currentUser.id(), currentUser.isAdmin());
    }

    @GetMapping("/statistiques")
    @PreAuthorize("@currentUser.isAdmin()")
    @Operation(summary = "Statistiques globales (admin)")
    public StatistiquesResponse statistiques() {
        return service.statistiques();
    }
}
