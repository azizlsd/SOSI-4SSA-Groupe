package com.sosi.aidedon.entity;

import jakarta.persistence.*;

/**
 * Centre de transfusion / de prélèvement où l'on peut donner.
 */
@Entity
@Table(name = "centre_don", indexes = @Index(name = "idx_centre_region", columnList = "region"))
public class CentreDon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_centre")
    private Long idCentre;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(length = 255)
    private String adresse;

    @Column(nullable = false, length = 100)
    private String region;

    @Column(length = 20)
    private String telephone;

    /** Ex : "Lun-Ven 08:00-16:00" */
    @Column(length = 100)
    private String horaire;

    private Double latitude;

    private Double longitude;

    public CentreDon() {
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Construction fluide : CentreDon.builder().xxx(...).build() */
    public static class Builder {
        private final CentreDon o = new CentreDon();

        public Builder idCentre(Long idCentre) {
            o.idCentre = idCentre;
            return this;
        }

        public Builder nom(String nom) {
            o.nom = nom;
            return this;
        }

        public Builder adresse(String adresse) {
            o.adresse = adresse;
            return this;
        }

        public Builder region(String region) {
            o.region = region;
            return this;
        }

        public Builder telephone(String telephone) {
            o.telephone = telephone;
            return this;
        }

        public Builder horaire(String horaire) {
            o.horaire = horaire;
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

        public CentreDon build() {
            return o;
        }
    }

    public Long getIdCentre() {
        return idCentre;
    }

    public void setIdCentre(Long idCentre) {
        this.idCentre = idCentre;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getHoraire() {
        return horaire;
    }

    public void setHoraire(String horaire) {
        this.horaire = horaire;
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
}
