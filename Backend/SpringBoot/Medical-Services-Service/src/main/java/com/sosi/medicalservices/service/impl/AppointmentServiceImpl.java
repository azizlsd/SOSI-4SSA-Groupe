package com.sosi.medicalservices.service.impl;

import com.sosi.medicalservices.dto.AppointmentRequest;
import com.sosi.medicalservices.dto.AppointmentResponse;
import com.sosi.medicalservices.entity.Appointment;
import com.sosi.medicalservices.entity.AppointmentStatus;
import com.sosi.medicalservices.entity.Hospital;
import com.sosi.medicalservices.exception.ResourceNotFoundException;
import com.sosi.medicalservices.mapper.AppointmentMapper;
import com.sosi.medicalservices.repository.AppointmentRepository;
import com.sosi.medicalservices.repository.HospitalRepository;
import com.sosi.medicalservices.service.AppointmentCreatedEvent;
import com.sosi.medicalservices.service.AppointmentService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class AppointmentServiceImpl implements AppointmentService {
    private final AppointmentRepository appointments;
    private final HospitalRepository hospitals;
    private final ApplicationEventPublisher events;

    public AppointmentServiceImpl(AppointmentRepository appointments, HospitalRepository hospitals,
                                  ApplicationEventPublisher events) {
        this.appointments = appointments;
        this.hospitals = hospitals;
        this.events = events;
    }

    @Override @Transactional(readOnly = true)
    public List<AppointmentResponse> findAll(Long patientId, Long medecinId, Long hopitalId, AppointmentStatus statut) {
        return appointments.search(patientId, medecinId, hopitalId, statut).stream()
                .map(AppointmentMapper::toResponse).toList();
    }

    @Override @Transactional(readOnly = true)
    public AppointmentResponse findById(Long id) { return AppointmentMapper.toResponse(requireAppointment(id)); }

    @Override
    public AppointmentResponse create(AppointmentRequest request) {
        Hospital hospital = requireHospital(request.hopitalId());
        Appointment appointment = new Appointment(request.patientId(), request.medecinId(), hospital,
                request.typeConsultation().trim(), request.statut() == null ? AppointmentStatus.EN_ATTENTE : request.statut());
        Appointment saved = appointments.save(appointment);
        events.publishEvent(AppointmentCreatedEvent.from(saved));
        return AppointmentMapper.toResponse(saved);
    }

    @Override
    public AppointmentResponse update(Long id, AppointmentRequest request) {
        Appointment appointment = requireAppointment(id);
        appointment.update(request.patientId(), request.medecinId(), requireHospital(request.hopitalId()),
                request.typeConsultation().trim(), request.statut() == null ? appointment.getStatut() : request.statut());
        return AppointmentMapper.toResponse(appointment);
    }

    @Override
    public AppointmentResponse cancel(Long id) {
        Appointment appointment = requireAppointment(id);
        appointment.cancel();
        return AppointmentMapper.toResponse(appointment);
    }

    @Override public void delete(Long id) { appointments.delete(requireAppointment(id)); }

    private Appointment requireAppointment(Long id) {
        return appointments.findById(id).orElseThrow(() -> new ResourceNotFoundException("Rendez-vous " + id + " introuvable."));
    }

    private Hospital requireHospital(Long id) {
        return hospitals.findById(id).orElseThrow(() -> new ResourceNotFoundException("Hôpital " + id + " introuvable."));
    }
}
