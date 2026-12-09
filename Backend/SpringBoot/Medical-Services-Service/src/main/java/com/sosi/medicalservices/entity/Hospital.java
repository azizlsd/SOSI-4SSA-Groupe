package com.sosi.medicalservices.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "hopitaux", indexes = @Index(name = "idx_hopital_nom", columnList = "nom"))
public class Hospital {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(nullable = false, length = 500)
    private String adresse;

    @Column(length = 40)
    private String tel;

    @Column(name = "service_urgence_dispo", nullable = false)
    private boolean serviceUrgenceDispo;

    protected Hospital() {}

    public Hospital(String nom, String adresse, String tel, boolean serviceUrgenceDispo) {
        this.nom = nom;
        this.adresse = adresse;
        this.tel = tel;
        this.serviceUrgenceDispo = serviceUrgenceDispo;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getAdresse() { return adresse; }
    public String getTel() { return tel; }
    public boolean isServiceUrgenceDispo() { return serviceUrgenceDispo; }
    public void update(String nom, String adresse, String tel, boolean serviceUrgenceDispo) {
        this.nom = nom;
        this.adresse = adresse;
        this.tel = tel;
        this.serviceUrgenceDispo = serviceUrgenceDispo;
    }
}
