package com.sosi.aidedon.repository;

import com.sosi.aidedon.entity.DemandeDon;
import com.sosi.aidedon.entity.enums.StatutDemande;
import com.sosi.aidedon.entity.enums.TypeDemande;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface DemandeDonRepository extends JpaRepository<DemandeDon, Long>, JpaSpecificationExecutor<DemandeDon> {

    List<DemandeDon> findByUserIdOrderByDateDemandeDesc(String userId);

    long countByStatut(StatutDemande statut);

    long countByTypeDemandeAndStatut(TypeDemande type, StatutDemande statut);

    // ---- Filtres dynamiques (Specifications) : un filtre null est simplement ignoré ----

    static Specification<DemandeDon> avecType(TypeDemande type) {
        return (root, query, cb) -> type == null ? null : cb.equal(root.get("typeDemande"), type);
    }

    static Specification<DemandeDon> avecStatut(StatutDemande statut) {
        return (root, query, cb) -> statut == null ? null : cb.equal(root.get("statut"), statut);
    }

    static Specification<DemandeDon> avecRegion(String region) {
        return (root, query, cb) -> (region == null || region.isBlank())
                ? null
                : cb.equal(cb.lower(root.get("region")), region.trim().toLowerCase());
    }
}
