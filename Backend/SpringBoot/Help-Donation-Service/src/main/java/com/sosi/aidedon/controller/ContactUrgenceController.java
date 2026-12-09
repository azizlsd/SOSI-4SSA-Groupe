package com.sosi.aidedon.controller;

import com.sosi.aidedon.dto.ContactUrgenceDtos.ContactUrgenceRequest;
import com.sosi.aidedon.dto.ContactUrgenceDtos.ContactUrgenceResponse;
import com.sosi.aidedon.security.CurrentUser;
import com.sosi.aidedon.service.ContactUrgenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aide-don/contacts")
@Tag(name = "Contacts d'urgence", description = "Personnes à prévenir lors d'un SOS")
public class ContactUrgenceController {

    private final ContactUrgenceService service;
    private final CurrentUser currentUser;

    public ContactUrgenceController(ContactUrgenceService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @GetMapping
    @Operation(summary = "Mes contacts d'urgence")
    public List<ContactUrgenceResponse> mesContacts() {
        return service.mesContacts(currentUser.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter un contact d'urgence (max 5)")
    public ContactUrgenceResponse ajouter(@Valid @RequestBody ContactUrgenceRequest req) {
        return service.ajouter(currentUser.id(), req);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un de mes contacts")
    public ContactUrgenceResponse modifier(@PathVariable Long id, @Valid @RequestBody ContactUrgenceRequest req) {
        return service.modifier(currentUser.id(), id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un de mes contacts")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(currentUser.id(), id);
    }
}
