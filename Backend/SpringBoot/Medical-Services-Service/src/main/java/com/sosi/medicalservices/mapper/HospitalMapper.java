package com.sosi.medicalservices.mapper;

import com.sosi.medicalservices.dto.HospitalResponse;
import com.sosi.medicalservices.entity.Hospital;

public final class HospitalMapper {
    private HospitalMapper() {}

    public static HospitalResponse toResponse(Hospital hospital) {
        return new HospitalResponse(hospital.getId(), hospital.getNom(), hospital.getAdresse(),
                hospital.getTel(), hospital.isServiceUrgenceDispo());
    }
}
