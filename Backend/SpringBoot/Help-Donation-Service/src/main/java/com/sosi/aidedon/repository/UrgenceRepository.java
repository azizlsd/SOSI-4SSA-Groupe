package com.sosi.aidedon.repository;

import com.sosi.aidedon.entity.Urgence;
import com.sosi.aidedon.entity.enums.StatutUrgence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface UrgenceRepository extends JpaRepository<Urgence, Long> {

    List<Urgence> findByUserIdOrderByDateUrgenceDescHeureUrgenceDesc(String userId);

    List<Urgence> findByStatutInOrderByDateUrgenceDescHeureUrgenceDesc(Collection<StatutUrgence> statuts);

    long countByStatut(StatutUrgence statut);
}
