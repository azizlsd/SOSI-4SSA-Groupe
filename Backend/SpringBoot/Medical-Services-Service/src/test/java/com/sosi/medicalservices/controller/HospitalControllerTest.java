package com.sosi.medicalservices.controller;

import com.sosi.medicalservices.dto.HospitalRequest;
import com.sosi.medicalservices.dto.HospitalResponse;
import com.sosi.medicalservices.exception.GlobalExceptionHandler;
import com.sosi.medicalservices.service.HospitalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import java.util.List;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class HospitalControllerTest {
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new HospitalController(new StubHospitalService()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void createsHospitalAndReturns201() throws Exception {
        mvc.perform(post("/api/hopitaux").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"nom":"Hôpital Central","adresse":"Dakar","tel":null,"serviceUrgenceDispo":true}
                            """))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/hopitaux/5"))
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void rejectsBlankHospitalName() throws Exception {
        mvc.perform(post("/api/hopitaux").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"nom":" ","adresse":"Dakar","tel":null,"serviceUrgenceDispo":false}
                            """))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.nom").exists());
    }

    private static final class StubHospitalService implements HospitalService {
        public List<HospitalResponse> findAll(String recherche, Boolean urgence) { return List.of(); }
        public HospitalResponse findById(Long id) { return response(); }
        public HospitalResponse create(HospitalRequest request) { return response(); }
        public HospitalResponse update(Long id, HospitalRequest request) { return response(); }
        public void delete(Long id) { }
        private HospitalResponse response() {
            return new HospitalResponse(5L, "Hôpital Central", "Dakar", null, true);
        }
    }
}
