package com.esprit.microservice.cycle_service.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
@Table(name = "symptome")
public class Symptome {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSymptome;

    @NotNull
    private Long cycleId;

    @NotBlank
    private String type;

    @Min(1) @Max(10)
    private int intensite;

    @NotNull
    private LocalDate dateObservation;

    public Long getIdSymptome() { return idSymptome; }
    public void setIdSymptome(Long idSymptome) { this.idSymptome = idSymptome; }
    public Long getCycleId() { return cycleId; }
    public void setCycleId(Long cycleId) { this.cycleId = cycleId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getIntensite() { return intensite; }
    public void setIntensite(int intensite) { this.intensite = intensite; }
    public LocalDate getDateObservation() { return dateObservation; }
    public void setDateObservation(LocalDate dateObservation) { this.dateObservation = dateObservation; }
}