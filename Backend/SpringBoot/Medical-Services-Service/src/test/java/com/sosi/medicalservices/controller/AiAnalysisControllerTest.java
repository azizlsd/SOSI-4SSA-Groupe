package com.sosi.medicalservices.controller;

import com.sosi.medicalservices.dto.AiAnalysisRequest;
import com.sosi.medicalservices.dto.AiAnalysisResponse;
import com.sosi.medicalservices.exception.GlobalExceptionHandler;
import com.sosi.medicalservices.service.AiAnalysisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import java.util.List;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AiAnalysisControllerTest {
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new AiAnalysisController(new StubAiAnalysisService()))
                .setControllerAdvice(new GlobalExceptionHandler()).setValidator(validator).build();
    }

    @Test
    void storesProvidedAnalysisFieldsAndReturns201() throws Exception {
        mvc.perform(post("/api/analyses").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"symptomes":"Fatigue","niveauRisque":"non évalué","specialiteRecommandee":"non évaluée","decisionProposee":"Aucune décision générée"}
                            """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/analyses/2"))
                .andExpect(jsonPath("$.decisionProposee").value("Aucune décision générée"));
    }

    private static final class StubAiAnalysisService implements AiAnalysisService {
        private AiAnalysisResponse response() {
            return new AiAnalysisResponse(2L, "Fatigue", "non évalué", "non évaluée", "Aucune décision générée");
        }
        public List<AiAnalysisResponse> findAll() { return List.of(response()); }
        public AiAnalysisResponse findById(Long id) { return response(); }
        public AiAnalysisResponse create(AiAnalysisRequest request) { return response(); }
        public AiAnalysisResponse update(Long id, AiAnalysisRequest request) { return response(); }
        public void delete(Long id) { }
    }
}
