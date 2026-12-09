package com.sosi.medicalservices.dto;

public record HospitalResponse(Long id, String nom, String adresse, String tel, boolean serviceUrgenceDispo) {
}
