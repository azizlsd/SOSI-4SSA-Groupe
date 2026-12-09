package com.esprit.microservice.cycle_service.repository;

import com.esprit.microservice.cycle_service.entity.Symptome;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SymptomeRepository extends JpaRepository<Symptome, Long> {
    List<Symptome> findByCycleId(Long cycleId);
}