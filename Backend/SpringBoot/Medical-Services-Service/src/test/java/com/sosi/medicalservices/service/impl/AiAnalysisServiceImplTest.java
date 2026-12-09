package com.sosi.medicalservices.service.impl;

import com.sosi.medicalservices.dto.AiAnalysisRequest;
import com.sosi.medicalservices.repository.AiAnalysisRepository;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Proxy;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AiAnalysisServiceImplTest {
    @Test
    void storesAnalysisDataWithoutGeneratingMedicalAdvice() {
        AiAnalysisRepository repository = (AiAnalysisRepository) Proxy.newProxyInstance(
                AiAnalysisRepository.class.getClassLoader(), new Class<?>[]{AiAnalysisRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("save")) return args[0];
                    throw new UnsupportedOperationException(method.getName());
                });
        var result = new AiAnalysisServiceImpl(repository)
                .create(new AiAnalysisRequest("fatigue", "faible", "médecine générale", "suivi"));
        assertEquals("fatigue", result.symptomes());
        assertEquals("suivi", result.decisionProposee());
    }
}
