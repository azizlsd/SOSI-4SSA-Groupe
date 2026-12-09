package com.sosi.aidedon.repository;

import com.sosi.aidedon.entity.Donneur;
import com.sosi.aidedon.entity.enums.GroupeSanguin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DonneurRepository extends JpaRepository<Donneur, Long> {

    Optional<Donneur> findByUserId(String userId);

    boolean existsByUserId(String userId);

    /** Donneurs de sang disponibles, d'un des groupes compatibles, dans une région. */
    @Query("""
            SELECT d FROM Donneur d
            WHERE d.disponible = true
              AND d.groupeSanguin IN :groupes
              AND LOWER(d.region) = LOWER(:region)
            """)
    List<Donneur> findDonneursSangCompatibles(@Param("groupes") Collection<GroupeSanguin> groupes,
                                              @Param("region") String region);

    /** Donneurs d'organes disponibles dans une région. */
    @Query("""
            SELECT d FROM Donneur d
            WHERE d.disponible = true
              AND d.donneurOrgane = true
              AND LOWER(d.region) = LOWER(:region)
            """)
    List<Donneur> findDonneursOrganeDisponibles(@Param("region") String region);

    long countByGroupeSanguin(GroupeSanguin groupeSanguin);
}
