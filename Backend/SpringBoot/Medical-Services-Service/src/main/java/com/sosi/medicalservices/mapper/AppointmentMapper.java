package com.sosi.medicalservices.mapper;

import com.sosi.medicalservices.dto.AppointmentResponse;
import com.sosi.medicalservices.entity.Appointment;

public final class AppointmentMapper {
    private AppointmentMapper() {}

    public static AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(appointment.getId(), appointment.getPatientId(),
                appointment.getMedecinId(), appointment.getHopital().getId(),
                appointment.getHopital().getNom(), appointment.getTypeConsultation(),
                appointment.getStatut(), appointment.getCreatedAt());
    }
}
