package com.sosi.bienetre.entity;

import com.sosi.bienetre.entity.enums.StressType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Résultat de l'analyse d'un questionnaire (STRESSPREDICTION).
 * Une prédiction par questionnaire : relation @OneToOne.
 */
@Entity
@Table(name = "stress_prediction", indexes = @Index(name = "idx_prediction_user", columnList = "user_id"))
public class StressPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    /** Le questionnaire analysé. Supprimer la prédiction supprime aussi le questionnaire. */
    @OneToOne(optional = false, fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    @JoinColumn(name = "wellbeing_data_id", nullable = false, unique = true)
    private UserWellbeingData wellbeingData;

    @Enumerated(EnumType.STRING)
    @Column(name = "predicted_stress_type", nullable = false, length = 15)
    private StressType predictedStressType;

    @Column(name = "predicted_label", nullable = false, length = 60)
    private String predictedLabel;

    /** Confiance de la prédiction, entre 0 et 1. */
    @Column(name = "confidence_score", nullable = false)
    private Double confidenceScore;

    /** Score de stress global sur 100 (sert à suivre l'évolution). */
    @Column(name = "score_stress", nullable = false)
    private Double scoreStress;

    @Column(name = "model_version", nullable = false, length = 20)
    private String modelVersion;

    @Column(length = 1500)
    private String recommendation;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public StressPrediction() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public UserWellbeingData getWellbeingData() {
        return wellbeingData;
    }

    public void setWellbeingData(UserWellbeingData wellbeingData) {
        this.wellbeingData = wellbeingData;
    }

    public StressType getPredictedStressType() {
        return predictedStressType;
    }

    public void setPredictedStressType(StressType predictedStressType) {
        this.predictedStressType = predictedStressType;
    }

    public String getPredictedLabel() {
        return predictedLabel;
    }

    public void setPredictedLabel(String predictedLabel) {
        this.predictedLabel = predictedLabel;
    }

    public Double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(Double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public Double getScoreStress() {
        return scoreStress;
    }

    public void setScoreStress(Double scoreStress) {
        this.scoreStress = scoreStress;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public void setModelVersion(String modelVersion) {
        this.modelVersion = modelVersion;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
