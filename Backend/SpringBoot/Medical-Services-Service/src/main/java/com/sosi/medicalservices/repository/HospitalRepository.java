package com.sosi.medicalservices.repository;

import com.sosi.medicalservices.entity.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HospitalRepository extends JpaRepository<Hospital, Long> {
    List<Hospital> findByServiceUrgenceDispoTrue();
    List<Hospital> findByNomContainingIgnoreCaseOrAdresseContainingIgnoreCase(String nom, String adresse);
}
