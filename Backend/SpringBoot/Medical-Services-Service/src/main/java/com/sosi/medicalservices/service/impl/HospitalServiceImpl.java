package com.sosi.medicalservices.service.impl;

import com.sosi.medicalservices.dto.HospitalRequest;
import com.sosi.medicalservices.dto.HospitalResponse;
import com.sosi.medicalservices.entity.Hospital;
import com.sosi.medicalservices.exception.ResourceNotFoundException;
import com.sosi.medicalservices.mapper.HospitalMapper;
import com.sosi.medicalservices.repository.HospitalRepository;
import com.sosi.medicalservices.service.HospitalService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class HospitalServiceImpl implements HospitalService {
    private final HospitalRepository repository;

    public HospitalServiceImpl(HospitalRepository repository) { this.repository = repository; }

    @Override @Transactional(readOnly = true)
    public List<HospitalResponse> findAll(String recherche, Boolean serviceUrgenceDispo) {
        String terme = recherche == null || recherche.isBlank() ? null : recherche.trim().toLowerCase();
        return repository.findAll().stream()
                .filter(h -> terme == null || h.getNom().toLowerCase().contains(terme)
                        || h.getAdresse().toLowerCase().contains(terme))
                .filter(h -> serviceUrgenceDispo == null || h.isServiceUrgenceDispo() == serviceUrgenceDispo)
                .map(HospitalMapper::toResponse).toList();
    }

    @Override @Transactional(readOnly = true)
    public HospitalResponse findById(Long id) { return HospitalMapper.toResponse(requireHospital(id)); }

    @Override
    public HospitalResponse create(HospitalRequest request) {
        Hospital hospital = new Hospital(request.nom().trim(), request.adresse().trim(), trimToNull(request.tel()),
                request.serviceUrgenceDispo());
        return HospitalMapper.toResponse(repository.save(hospital));
    }

    @Override
    public HospitalResponse update(Long id, HospitalRequest request) {
        Hospital hospital = requireHospital(id);
        hospital.update(request.nom().trim(), request.adresse().trim(), trimToNull(request.tel()),
                request.serviceUrgenceDispo());
        return HospitalMapper.toResponse(hospital);
    }

    @Override
    public void delete(Long id) { repository.delete(requireHospital(id)); }

    private Hospital requireHospital(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Hôpital " + id + " introuvable."));
    }

    private String trimToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
