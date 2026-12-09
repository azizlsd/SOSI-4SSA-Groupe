package com.sosi.medicalservices.controller;

import com.sosi.medicalservices.dto.AppointmentRequest;
import com.sosi.medicalservices.dto.AppointmentResponse;
import com.sosi.medicalservices.entity.AppointmentStatus;
import com.sosi.medicalservices.exception.GlobalExceptionHandler;
import com.sosi.medicalservices.service.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import java.time.Instant;
import java.util.List;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AppointmentControllerTest {
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new AppointmentController(new StubAppointmentService()))
                .setControllerAdvice(new GlobalExceptionHandler()).setValidator(validator).build();
    }

    @Test
    void createsAppointmentAndReturnsLocation() throws Exception {
        mvc.perform(post("/api/rendez-vous").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"patientId":101,"medecinId":27,"hopitalId":1,"typeConsultation":"Consultation générale"}
                            """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/rendez-vous/8"))
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"));
    }

    @Test
    void rejectsNonPositivePatientId() throws Exception {
        mvc.perform(post("/api/rendez-vous").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"patientId":0,"medecinId":27,"hopitalId":1,"typeConsultation":"Consultation générale"}
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.patientId").exists());
    }

    private static final class StubAppointmentService implements AppointmentService {
        private AppointmentResponse response() {
            return new AppointmentResponse(8L, 101L, 27L, 1L, "Hôpital Central",
                    "Consultation générale", AppointmentStatus.EN_ATTENTE, Instant.parse("2026-01-01T10:00:00Z"));
        }
        public List<AppointmentResponse> findAll(Long patientId, Long medecinId, Long hopitalId, AppointmentStatus statut) { return List.of(response()); }
        public AppointmentResponse findById(Long id) { return response(); }
        public AppointmentResponse create(AppointmentRequest request) { return response(); }
        public AppointmentResponse update(Long id, AppointmentRequest request) { return response(); }
        public AppointmentResponse cancel(Long id) { return response(); }
        public void delete(Long id) { }
    }
}
