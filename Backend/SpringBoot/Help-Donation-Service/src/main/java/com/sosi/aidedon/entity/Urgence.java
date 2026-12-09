package com.sosi.aidedon.entity;

import com.sosi.aidedon.entity.enums.StatutUrgence;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Alerte d'urgence déclenchée par un utilisateur (bouton SOS),
 * avec sa position GPS pour pouvoir être localisé.
 */
@Entity
@Table(name = "urgence", indexes = {
        @Index(name = "idx_urgence_user", columnList = "user_id"),
        @Index(name = "idx_urgence_statut", columnList = "statut")
})
public class Urgence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_urgence")
    private Long idUrgence;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "date_urgence", nullable = false)
    private LocalDate dateUrgence;

    @Column(name = "heure_urgence", nullable = false)
    private LocalTime heureUrgence;

    @Column(length = 500)
    private String message;

    private Double latitude;

    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutUrgence statut;

    public Urgence() {
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Construction fluide : Urgence.builder().xxx(...).build() */
    public static class Builder {
        private final Urgence o = new Urgence();

        public Builder idUrgence(Long idUrgence) {
            o.idUrgence = idUrgence;
            return this;
        }

        public Builder userId(String userId) {
            o.userId = userId;
            return this;
        }

        public Builder dateUrgence(LocalDate dateUrgence) {
            o.dateUrgence = dateUrgence;
            return this;
        }

        public Builder heureUrgence(LocalTime heureUrgence) {
            o.heureUrgence = heureUrgence;
            return this;
        }

        public Builder message(String message) {
            o.message = message;
            return this;
        }

        public Builder latitude(Double latitude) {
            o.latitude = latitude;
            return this;
        }

        public Builder longitude(Double longitude) {
            o.longitude = longitude;
            return this;
        }

        public Builder statut(StatutUrgence statut) {
            o.statut = statut;
            return this;
        }

        public Urgence build() {
            return o;
        }
    }

    public Long getIdUrgence() {
        return idUrgence;
    }

    public void setIdUrgence(Long idUrgence) {
        this.idUrgence = idUrgence;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public LocalDate getDateUrgence() {
        return dateUrgence;
    }

    public void setDateUrgence(LocalDate dateUrgence) {
        this.dateUrgence = dateUrgence;
    }

    public LocalTime getHeureUrgence() {
        return heureUrgence;
    }

    public void setHeureUrgence(LocalTime heureUrgence) {
        this.heureUrgence = heureUrgence;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public StatutUrgence getStatut() {
        return statut;
    }

    public void setStatut(StatutUrgence statut) {
        this.statut = statut;
    }
}
