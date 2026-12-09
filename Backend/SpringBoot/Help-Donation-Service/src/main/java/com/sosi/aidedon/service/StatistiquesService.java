package com.sosi.aidedon.service;

import com.sosi.aidedon.dto.StatistiquesResponse;
import com.sosi.aidedon.entity.enums.GroupeSanguin;
import com.sosi.aidedon.entity.enums.StatutDemande;
import com.sosi.aidedon.entity.enums.StatutUrgence;
import com.sosi.aidedon.entity.enums.TypeDemande;
import com.sosi.aidedon.repository.CentreDonRepository;
import com.sosi.aidedon.repository.DemandeDonRepository;
import com.sosi.aidedon.repository.DonneurRepository;
import com.sosi.aidedon.repository.UrgenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class StatistiquesService {

    private final DonneurRepository donneurRepository;
    private final CentreDonRepository centreRepository;
    private final DemandeDonRepository demandeRepository;
    private final UrgenceRepository urgenceRepository;

    public StatistiquesService(DonneurRepository donneurRepository, CentreDonRepository centreRepository, DemandeDonRepository demandeRepository, UrgenceRepository urgenceRepository) {
        this.donneurRepository = donneurRepository;
        this.centreRepository = centreRepository;
        this.demandeRepository = demandeRepository;
        this.urgenceRepository = urgenceRepository;
    }

    public StatistiquesResponse calculer() {
        Map<String, Long> parGroupe = new LinkedHashMap<>();
        for (GroupeSanguin g : GroupeSanguin.values()) {
            parGroupe.put(g.getLabel(), donneurRepository.countByGroupeSanguin(g));
        }
        return new StatistiquesResponse(
                donneurRepository.count(),
                parGroupe,
                centreRepository.count(),
                demandeRepository.countByStatut(StatutDemande.OUVERTE),
                demandeRepository.countByTypeDemandeAndStatut(TypeDemande.SANG, StatutDemande.OUVERTE),
                demandeRepository.countByTypeDemandeAndStatut(TypeDemande.ORGANE, StatutDemande.OUVERTE),
                urgenceRepository.countByStatut(StatutUrgence.EN_ATTENTE),
                urgenceRepository.countByStatut(StatutUrgence.EN_COURS)
        );
    }
}
