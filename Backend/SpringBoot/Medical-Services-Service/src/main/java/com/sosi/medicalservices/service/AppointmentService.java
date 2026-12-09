package com.sosi.medicalservices.service;

import com.sosi.medicalservices.dto.AppointmentRequest;
import com.sosi.medicalservices.dto.AppointmentResponse;
import com.sosi.medicalservices.entity.AppointmentStatus;
import java.util.List;

public interface AppointmentService {
    List<AppointmentResponse> findAll(Long patientId, Long medecinId, Long hopitalId, AppointmentStatus statut);
    AppointmentResponse findById(Long id);
    AppointmentResponse create(AppointmentRequest request);
    AppointmentResponse update(Long id, AppointmentRequest request);
    AppointmentResponse cancel(Long id);
    void delete(Long id);
}
