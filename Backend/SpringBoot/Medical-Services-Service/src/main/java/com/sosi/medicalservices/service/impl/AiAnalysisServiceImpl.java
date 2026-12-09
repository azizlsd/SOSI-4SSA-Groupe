package com.sosi.medicalservices.service.impl;

import com.sosi.medicalservices.dto.AiAnalysisRequest;
import com.sosi.medicalservices.dto.AiAnalysisResponse;
import com.sosi.medicalservices.entity.AiAnalysis;
import com.sosi.medicalservices.exception.ResourceNotFoundException;
import com.sosi.medicalservices.mapper.AiAnalysisMapper;
import com.sosi.medicalservices.repository.AiAnalysisRepository;
import com.sosi.medicalservices.service.AiAnalysisService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class AiAnalysisServiceImpl implements AiAnalysisService {
    private final AiAnalysisRepository repository;
    public AiAnalysisServiceImpl(AiAnalysisRepository repository) { this.repository = repository; }

    @Override @Transactional(readOnly = true)
    public List<AiAnalysisResponse> findAll() {
        return repository.findAll().stream().map(AiAnalysisMapper::toResponse).toList();
    }

    @Override @Transactional(readOnly = true)
    public AiAnalysisResponse findById(Long id) { return AiAnalysisMapper.toResponse(requireAnalysis(id)); }

    @Override
    public AiAnalysisResponse create(AiAnalysisRequest request) {
        AiAnalysis analysis = new AiAnalysis(request.symptomes().trim(), request.niveauRisque().trim(),
                request.specialiteRecommandee().trim(), request.decisionProposee().trim());
        return AiAnalysisMapper.toResponse(repository.save(analysis));
    }

    @Override
    public AiAnalysisResponse update(Long id, AiAnalysisRequest request) {
        AiAnalysis analysis = requireAnalysis(id);
        analysis.update(request.symptomes().trim(), request.niveauRisque().trim(),
                request.specialiteRecommandee().trim(), request.decisionProposee().trim());
        return AiAnalysisMapper.toResponse(analysis);
    }

    @Override public void delete(Long id) { repository.delete(requireAnalysis(id)); }

    private AiAnalysis requireAnalysis(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Analyse " + id + " introuvable."));
    }
}
