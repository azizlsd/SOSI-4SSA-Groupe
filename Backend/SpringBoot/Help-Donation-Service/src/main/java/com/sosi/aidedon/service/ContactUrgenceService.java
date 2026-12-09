package com.sosi.aidedon.service;

import com.sosi.aidedon.dto.ContactUrgenceDtos.ContactUrgenceRequest;
import com.sosi.aidedon.dto.ContactUrgenceDtos.ContactUrgenceResponse;
import com.sosi.aidedon.entity.ContactUrgence;
import com.sosi.aidedon.exception.BusinessException;
import com.sosi.aidedon.exception.ResourceNotFoundException;
import com.sosi.aidedon.repository.ContactUrgenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Contacts d'urgence : chaque utilisateur ne voit et ne modifie que les siens.
 */
@Service
@Transactional
public class ContactUrgenceService {

    /** Limite raisonnable pour éviter les abus (SMS envoyés à chaque alerte). */
    static final int MAX_CONTACTS = 5;

    private final ContactUrgenceRepository repository;

    public ContactUrgenceService(ContactUrgenceRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ContactUrgenceResponse> mesContacts(String userId) {
        return repository.findByUserId(userId).stream().map(ContactUrgenceResponse::from).toList();
    }

    public ContactUrgenceResponse ajouter(String userId, ContactUrgenceRequest req) {
        if (repository.countByUserId(userId) >= MAX_CONTACTS) {
            throw new BusinessException("Vous ne pouvez pas enregistrer plus de " + MAX_CONTACTS + " contacts d'urgence");
        }
        ContactUrgence c = ContactUrgence.builder()
                .userId(userId)
                .nom(req.nom().trim())
                .lien(req.lien())
                .telephone(req.telephone().trim())
                .email(req.email())
                .build();
        return ContactUrgenceResponse.from(repository.save(c));
    }

    public ContactUrgenceResponse modifier(String userId, Long id, ContactUrgenceRequest req) {
        ContactUrgence c = trouver(userId, id);
        c.setNom(req.nom().trim());
        c.setLien(req.lien());
        c.setTelephone(req.telephone().trim());
        c.setEmail(req.email());
        return ContactUrgenceResponse.from(c);
    }

    public void supprimer(String userId, Long id) {
        repository.delete(trouver(userId, id));
    }

    private ContactUrgence trouver(String userId, Long id) {
        return repository.findByIdContactAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact d'urgence", id));
    }
}
