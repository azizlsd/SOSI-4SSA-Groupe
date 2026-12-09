package com.sosi.medicalservices.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "rendez_vous", indexes = {
    @Index(name = "idx_rdv_patient", columnList = "patient_id"),
    @Index(name = "idx_rdv_medecin", columnList = "medecin_id"),
    @Index(name = "idx_rdv_statut", columnList = "statut")
})
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "medecin_id", nullable = false)
    private Long medecinId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hopital_id", nullable = false, foreignKey = @ForeignKey(name = "fk_rdv_hopital"))
    private Hospital hopital;

    @Column(name = "type_consultation", nullable = false, length = 120)
    private String typeConsultation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private AppointmentStatus statut;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Appointment() {}

    public Appointment(Long patientId, Long medecinId, Hospital hopital, String typeConsultation,
                       AppointmentStatus statut) {
        this.patientId = patientId;
        this.medecinId = medecinId;
        this.hopital = hopital;
        this.typeConsultation = typeConsultation;
        this.statut = statut;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getPatientId() { return patientId; }
    public Long getMedecinId() { return medecinId; }
    public Hospital getHopital() { return hopital; }
    public String getTypeConsultation() { return typeConsultation; }
    public AppointmentStatus getStatut() { return statut; }
    public Instant getCreatedAt() { return createdAt; }

    public void update(Long patientId, Long medecinId, Hospital hopital, String typeConsultation,
                       AppointmentStatus statut) {
        this.patientId = patientId;
        this.medecinId = medecinId;
        this.hopital = hopital;
        this.typeConsultation = typeConsultation;
        this.statut = statut;
    }

    public void cancel() { this.statut = AppointmentStatus.ANNULE; }
}
