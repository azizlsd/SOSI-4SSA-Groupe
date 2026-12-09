package com.sosi.aidedon.service;

import com.sosi.aidedon.dto.DonneurDtos.DonneurRequest;
import com.sosi.aidedon.dto.DonneurDtos.DonneurResponse;
import com.sosi.aidedon.entity.Donneur;
import com.sosi.aidedon.entity.enums.GroupeSanguin;
import com.sosi.aidedon.exception.BusinessException;
import com.sosi.aidedon.exception.ResourceNotFoundException;
import com.sosi.aidedon.repository.DonneurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Inscription et gestion des donneurs.
 * Règle d'éligibilité au don de sang : 56 jours minimum entre deux dons.
 */
@Service
@Transactional
public class DonneurService {

    static final int DELAI_ENTRE_DONS_JOURS = 56;

    private final DonneurRepository repository;

    public DonneurService(DonneurRepository repository) {
        this.repository = repository;
    }

    /** L'utilisateur connecté s'inscrit comme donneur (un seul profil par compte). */
    public DonneurResponse inscrire(String userId, DonneurRequest req) {
        if (repository.existsByUserId(userId)) {
            throw new BusinessException("Vous êtes déjà inscrit comme donneur", true);
        }
        Donneur d = new Donneur();
        d.setUserId(userId);
        appliquer(d, req);
        return toResponse(repository.save(d));
    }

    @Transactional(readOnly = true)
    public DonneurResponse monProfil(String userId) {
        return toResponse(repository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profil donneur de l'utilisateur", userId)));
    }

    public DonneurResponse modifierMonProfil(String userId, DonneurRequest req) {
        Donneur d = repository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profil donneur de l'utilisateur", userId));
        appliquer(d, req);
        return toResponse(d);
    }

    /** Le donneur signale qu'il vient de donner son sang (remet le compteur à zéro). */
    public DonneurResponse enregistrerDon(String userId) {
        Donneur d = repository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profil donneur de l'utilisateur", userId));
        if (!estEligible(d, LocalDate.now())) {
            throw new BusinessException("Dernier don trop récent : prochain don possible le " + prochainDon(d));
        }
        d.setDateDernierDon(LocalDate.now());
        return toResponse(d);
    }

    public void desinscrire(String userId) {
        repository.findByUserId(userId).ifPresent(repository::delete);
    }

    // ---- Administration ----

    @Transactional(readOnly = true)
    public List<DonneurResponse> tous() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DonneurResponse parId(Long id) {
        return toResponse(repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Donneur", id)));
    }

    public void supprimer(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Donneur", id);
        }
        repository.deleteById(id);
    }

    /** Donneurs de sang compatibles avec le groupe du receveur, dans la région, et éligibles aujourd'hui. */
    @Transactional(readOnly = true)
    public List<Donneur> donneursSangCompatibles(GroupeSanguin receveur, String region) {
        LocalDate today = LocalDate.now();
        return repository.findDonneursSangCompatibles(receveur.donneursCompatibles(), region).stream()
                .filter(d -> estEligible(d, today))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Donneur> donneursOrgane(String region) {
        return repository.findDonneursOrganeDisponibles(region);
    }

    @Transactional(readOnly = true)
    public List<DonneurResponse> rechercherCompatibles(GroupeSanguin receveur, String region) {
        return donneursSangCompatibles(receveur, region).stream().map(this::toResponse).toList();
    }

    // ---- Règles métier ----

    static boolean estEligible(Donneur d, LocalDate aujourdhui) {
        return d.getDateDernierDon() == null
                || !d.getDateDernierDon().plusDays(DELAI_ENTRE_DONS_JOURS).isAfter(aujourdhui);
    }

    static LocalDate prochainDon(Donneur d) {
        return d.getDateDernierDon() == null ? LocalDate.now() : d.getDateDernierDon().plusDays(DELAI_ENTRE_DONS_JOURS);
    }

    private void appliquer(Donneur d, DonneurRequest req) {
        d.setNom(req.nom().trim());
        d.setPrenom(req.prenom().trim());
        d.setAge(req.age());
        d.setTelephone(req.telephone().trim());
        d.setGroupeSanguin(req.groupeSanguin());
        d.setRegion(req.region().trim());
        d.setDonneurOrgane(req.donneurOrgane());
        if (req.disponible() != null) {
            d.setDisponible(req.disponible());
        }
        d.setDateDernierDon(req.dateDernierDon());
    }

    private DonneurResponse toResponse(Donneur d) {
        LocalDate prochain = prochainDon(d);
        boolean eligible = estEligible(d, LocalDate.now());
        return DonneurResponse.from(d, eligible, eligible ? LocalDate.now() : prochain);
    }
}
