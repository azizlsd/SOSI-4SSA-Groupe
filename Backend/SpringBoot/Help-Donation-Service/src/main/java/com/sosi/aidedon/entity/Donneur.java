package com.sosi.aidedon.entity;

import com.sosi.aidedon.entity.enums.GroupeSanguin;
import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Personne inscrite comme donneur de sang et/ou d'organes.
 */
@Entity
@Table(name = "donneur", indexes = @Index(name = "idx_donneur_groupe_region", columnList = "groupe_sanguin, region"))
public class Donneur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_donneur")
    private Long idDonneur;

    /** Compte SOSI lié (sub Keycloak). Un utilisateur = un seul profil donneur. */
    @Column(name = "user_id", unique = true)
    private String userId;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false, length = 20)
    private String telephone;

    @Enumerated(EnumType.STRING)
    @Column(name = "groupe_sanguin", length = 10)
    private GroupeSanguin groupeSanguin;

    @Column(length = 100)
    private String region;

    /** Accepte aussi le don d'organes. */
    @Column(name = "donneur_organe", nullable = false)
    private boolean donneurOrgane = false;

    /** Le donneur accepte d'être contacté. */
    @Column(nullable = false)
    private boolean disponible = true;

    @Column(name = "date_dernier_don")
    private LocalDate dateDernierDon;

    public Donneur() {
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Construction fluide : Donneur.builder().xxx(...).build() */
    public static class Builder {
        private final Donneur o = new Donneur();

        public Builder idDonneur(Long idDonneur) {
            o.idDonneur = idDonneur;
            return this;
        }

        public Builder userId(String userId) {
            o.userId = userId;
            return this;
        }

        public Builder nom(String nom) {
            o.nom = nom;
            return this;
        }

        public Builder prenom(String prenom) {
            o.prenom = prenom;
            return this;
        }

        public Builder age(Integer age) {
            o.age = age;
            return this;
        }

        public Builder telephone(String telephone) {
            o.telephone = telephone;
            return this;
        }

        public Builder groupeSanguin(GroupeSanguin groupeSanguin) {
            o.groupeSanguin = groupeSanguin;
            return this;
        }

        public Builder region(String region) {
            o.region = region;
            return this;
        }

        public Builder donneurOrgane(boolean donneurOrgane) {
            o.donneurOrgane = donneurOrgane;
            return this;
        }

        public Builder disponible(boolean disponible) {
            o.disponible = disponible;
            return this;
        }

        public Builder dateDernierDon(LocalDate dateDernierDon) {
            o.dateDernierDon = dateDernierDon;
            return this;
        }

        public Donneur build() {
            return o;
        }
    }

    public Long getIdDonneur() {
        return idDonneur;
    }

    public void setIdDonneur(Long idDonneur) {
        this.idDonneur = idDonneur;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public GroupeSanguin getGroupeSanguin() {
        return groupeSanguin;
    }

    public void setGroupeSanguin(GroupeSanguin groupeSanguin) {
        this.groupeSanguin = groupeSanguin;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public boolean isDonneurOrgane() {
        return donneurOrgane;
    }

    public void setDonneurOrgane(boolean donneurOrgane) {
        this.donneurOrgane = donneurOrgane;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public LocalDate getDateDernierDon() {
        return dateDernierDon;
    }

    public void setDateDernierDon(LocalDate dateDernierDon) {
        this.dateDernierDon = dateDernierDon;
    }
}
