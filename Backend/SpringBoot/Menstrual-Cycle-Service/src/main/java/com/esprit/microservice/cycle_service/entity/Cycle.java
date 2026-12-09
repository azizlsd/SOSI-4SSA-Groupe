package com.esprit.microservice.cycle_service.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@Table(name = "cycle")
public class Cycle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCycle;

    @NotNull
    private Long utilisatriceId;

    @NotNull
    private LocalDate dateDebutM;

    private LocalDate datefinM;

    public Long getIdCycle() { return idCycle; }
    public void setIdCycle(Long idCycle) { this.idCycle = idCycle; }
    public Long getUtilisatriceId() { return utilisatriceId; }
    public void setUtilisatriceId(Long utilisatriceId) { this.utilisatriceId = utilisatriceId; }
    public LocalDate getDateDebutM() { return dateDebutM; }
    public void setDateDebutM(LocalDate dateDebutM) { this.dateDebutM = dateDebutM; }
    public LocalDate getDatefinM() { return datefinM; }
    public void setDatefinM(LocalDate datefinM) { this.datefinM = datefinM; }
}