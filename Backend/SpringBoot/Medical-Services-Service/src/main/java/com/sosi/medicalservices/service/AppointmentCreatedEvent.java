package com.sosi.medicalservices.service;

import com.sosi.medicalservices.entity.Appointment;
import java.time.Instant;
import java.util.UUID;

public record AppointmentCreatedEvent(UUID eventId, Long appointmentId, Long patientId, Long medecinId,
                                      Long hopitalId, String typeConsultation, Instant createdAt) {
    public static AppointmentCreatedEvent from(Appointment appointment) {
        return new AppointmentCreatedEvent(UUID.randomUUID(), appointment.getId(), appointment.getPatientId(),
                appointment.getMedecinId(), appointment.getHopital().getId(), appointment.getTypeConsultation(),
                appointment.getCreatedAt());
    }
}
