package com.sosi.medicalservices.dto;

import com.sosi.medicalservices.entity.AppointmentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AppointmentRequest(
        @NotNull @Positive Long patientId,
        @NotNull @Positive Long medecinId,
        @NotNull @Positive Long hopitalId,
        @NotBlank @Size(max = 120) String typeConsultation,
        AppointmentStatus statut) {
}
