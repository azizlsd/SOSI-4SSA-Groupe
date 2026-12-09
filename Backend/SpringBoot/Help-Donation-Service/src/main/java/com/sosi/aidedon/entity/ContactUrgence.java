package com.sosi.aidedon.entity;

import jakarta.persistence.*;

/**
 * Personne à prévenir en cas d'urgence (proche, aidant, médecin...).
 * Chaque contact appartient à un utilisateur (userId = "sub" du token Keycloak).
 */
@Entity
@Table(name = "contact_urgence", indexes = @Index(name = "idx_contact_user", columnList = "user_id"))
public class ContactUrgence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_contact")
    private Long idContact;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(nullable = false, length = 100)
    private String nom;

    /** Lien avec l'utilisateur : parent, conjoint, aidant, médecin... */
    @Column(length = 50)
    private String lien;

    @Column(nullable = false, length = 20)
    private String telephone;

    @Column(length = 150)
    private String email;

    public ContactUrgence() {
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Construction fluide : ContactUrgence.builder().xxx(...).build() */
    public static class Builder {
        private final ContactUrgence o = new ContactUrgence();

        public Builder idContact(Long idContact) {
            o.idContact = idContact;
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

        public Builder lien(String lien) {
            o.lien = lien;
            return this;
        }

        public Builder telephone(String telephone) {
            o.telephone = telephone;
            return this;
        }

        public Builder email(String email) {
            o.email = email;
            return this;
        }

        public ContactUrgence build() {
            return o;
        }
    }

    public Long getIdContact() {
        return idContact;
    }

    public void setIdContact(Long idContact) {
        this.idContact = idContact;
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

    public String getLien() {
        return lien;
    }

    public void setLien(String lien) {
        this.lien = lien;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
