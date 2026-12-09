package com.sosi.bienetre.repository;

import com.sosi.bienetre.entity.StressPrediction;
import com.sosi.bienetre.entity.enums.StressType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface StressPredictionRepository extends JpaRepository<StressPrediction, Long> {

    /** Historique d'un utilisateur, du plus récent au plus ancien. */
    List<StressPrediction> findByUserIdOrderByCreatedAtDesc(String userId);

    Optional<StressPrediction> findFirstByUserIdOrderByCreatedAtDesc(String userId);

    long countByPredictedStressType(StressType type);

    /** Score de stress moyen de tous les utilisateurs (null s'il n'y a aucune prédiction). */
    @Query("SELECT AVG(p.scoreStress) FROM StressPrediction p")
    Double scoreMoyen();
}
