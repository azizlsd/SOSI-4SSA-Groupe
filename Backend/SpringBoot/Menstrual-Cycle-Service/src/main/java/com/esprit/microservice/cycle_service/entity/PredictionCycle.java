package com.esprit.microservice.cycle_service.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "prediction_cycle")
public class PredictionCycle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPrediction;

    private Long cycleId;
    private LocalDate dateProchaineMenstruation;
    private LocalDate dateOvulation;
    private LocalDate periodeFertileDebut;
    private LocalDate periodeFertileFin;

    public Long getIdPrediction() { return idPrediction; }
    public void setIdPrediction(Long idPrediction) { this.idPrediction = idPrediction; }
    public Long getCycleId() { return cycleId; }
    public void setCycleId(Long cycleId) { this.cycleId = cycleId; }
    public LocalDate getDateProchaineMenstruation() { return dateProchaineMenstruation; }
    public void setDateProchaineMenstruation(LocalDate d) { this.dateProchaineMenstruation = d; }
    public LocalDate getDateOvulation() { return dateOvulation; }
    public void setDateOvulation(LocalDate d) { this.dateOvulation = d; }
    public LocalDate getPeriodeFertileDebut() { return periodeFertileDebut; }
    public void setPeriodeFertileDebut(LocalDate d) { this.periodeFertileDebut = d; }
    public LocalDate getPeriodeFertileFin() { return periodeFertileFin; }
    public void setPeriodeFertileFin(LocalDate d) { this.periodeFertileFin = d; }
}