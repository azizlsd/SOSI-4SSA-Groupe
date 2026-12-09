package com.esprit.microservice.cycle_service.repository;

import com.esprit.microservice.cycle_service.entity.PredictionCycle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PredictionCycleRepository extends JpaRepository<PredictionCycle, Long> {
    Optional<PredictionCycle> findTopByCycleIdOrderByIdPredictionDesc(Long cycleId);
}