package com.sosi.medicalservices.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record HospitalRequest(
        @NotBlank @Size(max = 150) String nom,
        @NotBlank @Size(max = 500) String adresse,
        @Pattern(regexp = "^$|^[+0-9(). -]{6,40}$", message = "Le numéro de téléphone est invalide")
        String tel,
        boolean serviceUrgenceDispo) {
}
