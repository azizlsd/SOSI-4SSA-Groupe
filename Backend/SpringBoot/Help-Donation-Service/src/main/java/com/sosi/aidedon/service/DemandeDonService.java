package com.sosi.aidedon.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sosi.aidedon.dto.DemandeDonDtos.DemandeDonRequest;
import com.sosi.aidedon.dto.DemandeDonDtos.DemandeDonResponse;
import com.sosi.aidedon.entity.DemandeDon;
import com.sosi.aidedon.entity.Donneur;
import com.sosi.aidedon.entity.enums.StatutDemande;
import com.sosi.aidedon.entity.enums.TypeDemande;
import com.sosi.aidedon.exception.BusinessException;
import com.sosi.aidedon.exception.ResourceNotFoundException;
import com.sosi.aidedon.messaging.AideDonEventPublisher;
import com.sosi.aidedon.messaging.DemandeDonEvent;
import com.sosi.aidedon.repository.DemandeDonRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Demandes de don de sang / d'organes.
 * À la création : validation métier, recherche automatique des donneurs compatibles
 * dans la région, puis publication d'un événement RabbitMQ pour les alerter.
 */
@Service
@Transactional
public class DemandeDonService {

    private static final Logger log = LoggerFactory.getLogger(DemandeDonService.class);

    private final DemandeDonRepository repository;
    private final CentreDonService centreService;
    private final DonneurService donneurService;
    private final AideDonEventPublisher publisher;

    public DemandeDonService(DemandeDonRepository repository, CentreDonService centreService, DonneurService donneurService, AideDonEventPublisher publisher) {
        this.repository = repository;
        this.centreService = centreService;
        this.donneurService = donneurService;
        this.publisher = publisher;
    }

    public DemandeDonResponse creer(String userId, DemandeDonRequest req) {
        valider(req);

        DemandeDon d = DemandeDon.builder()
                .userId(userId)
                .typeDemande(req.typeDemande())
                .region(req.region().trim())
                .typeOrgane(req.typeDemande() == TypeDemande.ORGANE ? req.typeOrgane().trim() : null)
                .groupeSanguin(req.groupeSanguin())
                .urgence(req.urgence())
                .dateDemande(LocalDate.now())
                .statut(StatutDemande.OUVERTE)
                .centre(req.idCentre() == null ? null : centreService.trouver(req.idCentre()))
                .build();
        d = repository.save(d);

        List<Donneur> cibles = donneursCibles(d);
        publisher.publierDemandeDon(construireEvent("DEMANDE_CREEE", d, cibles));
        log.info("Demande de don {} créée ({}), {} donneurs compatibles alertés", d.getIdDemande(),
                d.getTypeDemande(), cibles.size());
        return DemandeDonResponse.from(d);
    }

    @Transactional(readOnly = true)
    public List<DemandeDonResponse> rechercher(TypeDemande type, StatutDemande statut, String region) {
        Specification<DemandeDon> spec = Specification.where(DemandeDonRepository.avecType(type))
                .and(DemandeDonRepository.avecStatut(statut))
                .and(DemandeDonRepository.avecRegion(region));
        // Tri : les plus urgentes d'abord, puis les plus récentes.
        return repository.findAll(spec).stream()
                .sorted(Comparator.comparing((DemandeDon x) -> x.getUrgence().ordinal()).reversed()
                        .thenComparing(DemandeDon::getDateDemande, Comparator.reverseOrder()))
                .map(DemandeDonResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DemandeDonResponse> mesDemandes(String userId) {
        return repository.findByUserIdOrderByDateDemandeDesc(userId).stream().map(DemandeDonResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DemandeDonResponse parId(Long id) {
        return DemandeDonResponse.from(trouver(id));
    }

    public DemandeDonResponse changerStatut(Long id, StatutDemande statut, String userId, boolean admin) {
        DemandeDon d = trouverModifiable(id, userId, admin);
        if (d.getStatut() == StatutDemande.FERMEE) {
            throw new BusinessException("Cette demande est déjà fermée", true);
        }
        d.setStatut(statut);
        publisher.publierDemandeDon(construireEvent("DEMANDE_STATUT_CHANGE", d, List.of()));
        return DemandeDonResponse.from(d);
    }

    public void supprimer(Long id, String userId, boolean admin) {
        repository.delete(trouverModifiable(id, userId, admin));
    }

    // ---- interne ----

    private void valider(DemandeDonRequest req) {
        if (req.typeDemande() == TypeDemande.SANG && req.groupeSanguin() == null) {
            throw new BusinessException("Le groupe sanguin du receveur est obligatoire pour une demande de sang");
        }
        if (req.typeDemande() == TypeDemande.ORGANE && (req.typeOrgane() == null || req.typeOrgane().isBlank())) {
            throw new BusinessException("Le type d'organe est obligatoire pour une demande d'organe");
        }
    }

    private List<Donneur> donneursCibles(DemandeDon d) {
        if (d.getTypeDemande() == TypeDemande.SANG) {
            return donneurService.donneursSangCompatibles(d.getGroupeSanguin(), d.getRegion());
        }
        return donneurService.donneursOrgane(d.getRegion());
    }

    private DemandeDon trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande de don", id));
    }

    private DemandeDon trouverModifiable(Long id, String userId, boolean admin) {
        DemandeDon d = trouver(id);
        if (!admin && !d.getUserId().equals(userId)) {
            throw new BusinessException("Seul l'auteur de la demande ou un administrateur peut la modifier");
        }
        return d;
    }

    private DemandeDonEvent construireEvent(String type, DemandeDon d, List<Donneur> cibles) {
        List<DemandeDonEvent.DonneurCible> liste = cibles.stream()
                .map(x -> new DemandeDonEvent.DonneurCible(x.getIdDonneur(), x.getPrenom() + " " + x.getNom(),
                        x.getTelephone(), x.getGroupeSanguin() == null ? null : x.getGroupeSanguin().getLabel()))
                .toList();
        return new DemandeDonEvent(type, d.getIdDemande(), d.getTypeDemande().name(), d.getRegion(),
                d.getGroupeSanguin() == null ? null : d.getGroupeSanguin().getLabel(),
                d.getTypeOrgane(), d.getUrgence().name(), d.getStatut().name(), liste, LocalDateTime.now());
    }
}
