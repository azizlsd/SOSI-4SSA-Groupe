package com.sosi.medicalservices.repository;

import com.sosi.medicalservices.entity.Appointment;
import com.sosi.medicalservices.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    @Query("""
        select a from Appointment a
        where (:patientId is null or a.patientId = :patientId)
          and (:medecinId is null or a.medecinId = :medecinId)
          and (:hopitalId is null or a.hopital.id = :hopitalId)
          and (:statut is null or a.statut = :statut)
        order by a.id
        """)
    List<Appointment> search(@Param("patientId") Long patientId,
                             @Param("medecinId") Long medecinId,
                             @Param("hopitalId") Long hopitalId,
                             @Param("statut") AppointmentStatus statut);
}
