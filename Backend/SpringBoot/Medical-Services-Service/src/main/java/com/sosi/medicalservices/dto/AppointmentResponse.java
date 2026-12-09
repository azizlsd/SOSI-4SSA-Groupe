package com.sosi.medicalservices.dto;

import com.sosi.medicalservices.entity.AppointmentStatus;
import java.time.Instant;

public record AppointmentResponse(Long id, Long patientId, Long medecinId, Long hopitalId,
                                 String hopitalNom, String typeConsultation,
                                 AppointmentStatus statut, Instant createdAt) {
}
