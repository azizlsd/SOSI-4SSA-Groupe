package com.sosi.medicalservices.service;

import com.sosi.medicalservices.dto.HospitalRequest;
import com.sosi.medicalservices.dto.HospitalResponse;
import java.util.List;

public interface HospitalService {
    List<HospitalResponse> findAll(String recherche, Boolean serviceUrgenceDispo);
    HospitalResponse findById(Long id);
    HospitalResponse create(HospitalRequest request);
    HospitalResponse update(Long id, HospitalRequest request);
    void delete(Long id);
}
