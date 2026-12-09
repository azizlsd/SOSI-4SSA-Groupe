package com.sosi.medicalservices.service;

import com.sosi.medicalservices.dto.AiAnalysisRequest;
import com.sosi.medicalservices.dto.AiAnalysisResponse;
import java.util.List;

public interface AiAnalysisService {
    List<AiAnalysisResponse> findAll();
    AiAnalysisResponse findById(Long id);
    AiAnalysisResponse create(AiAnalysisRequest request);
    AiAnalysisResponse update(Long id, AiAnalysisRequest request);
    void delete(Long id);
}
