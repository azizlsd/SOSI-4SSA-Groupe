package com.sosi.medicalservices.service.impl;

import com.sosi.medicalservices.dto.AppointmentRequest;
import com.sosi.medicalservices.entity.AppointmentStatus;
import com.sosi.medicalservices.entity.Hospital;
import com.sosi.medicalservices.repository.AppointmentRepository;
import com.sosi.medicalservices.repository.HospitalRepository;
import com.sosi.medicalservices.service.AppointmentCreatedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AppointmentServiceImplTest {
    @Test
    void createsAppointmentWithPendingStatusAndEmitsEvent() {
        Hospital hospital = new Hospital("Central", "Dakar", null, true);
        HospitalRepository hospitals = (HospitalRepository) Proxy.newProxyInstance(
                HospitalRepository.class.getClassLoader(), new Class<?>[]{HospitalRepository.class},
                (proxy, method, args) -> method.getName().equals("findById") ? Optional.of(hospital)
                        : throwUnsupported(method.getName()));
        AppointmentRepository appointments = (AppointmentRepository) Proxy.newProxyInstance(
                AppointmentRepository.class.getClassLoader(), new Class<?>[]{AppointmentRepository.class},
                (proxy, method, args) -> method.getName().equals("save") ? args[0]
                        : throwUnsupported(method.getName()));
        List<Object> published = new ArrayList<>();
        ApplicationEventPublisher events = new ApplicationEventPublisher() {
            @Override public void publishEvent(ApplicationEvent event) { published.add(event); }
            @Override public void publishEvent(Object event) { published.add(event); }
        };

        var response = new AppointmentServiceImpl(appointments, hospitals, events)
                .create(new AppointmentRequest(3L, 4L, 7L, " générale ", null));

        assertEquals(AppointmentStatus.EN_ATTENTE, response.statut());
        AppointmentCreatedEvent event = (AppointmentCreatedEvent) published.get(0);
        assertEquals(3L, event.patientId());
        assertEquals(4L, event.medecinId());
        org.junit.jupiter.api.Assertions.assertNotNull(event.eventId());
    }

    private static UnsupportedOperationException throwUnsupported(String method) {
        return new UnsupportedOperationException(method);
    }
}
