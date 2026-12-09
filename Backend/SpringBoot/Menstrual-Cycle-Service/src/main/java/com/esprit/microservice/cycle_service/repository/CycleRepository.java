package com.esprit.microservice.cycle_service.repository;

import com.esprit.microservice.cycle_service.entity.Cycle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CycleRepository extends JpaRepository<Cycle, Long> {
    List<Cycle> findByUtilisatriceId(Long utilisatriceId);
}