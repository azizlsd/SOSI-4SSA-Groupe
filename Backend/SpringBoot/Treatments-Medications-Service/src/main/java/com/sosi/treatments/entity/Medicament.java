package com.sosi.treatments.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "medicaments")
public class Medicament {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long idMed;
    @NotBlank private String nom;
    @Column(length = 2000) private String description;
    private String dosage;
    private String forme;
    private String categorie;
    public Medicament() {}
    public Long getIdMed(){return idMed;} public void setIdMed(Long v){idMed=v;}
    public String getNom(){return nom;} public void setNom(String v){nom=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getDosage(){return dosage;} public void setDosage(String v){dosage=v;}
    public String getForme(){return forme;} public void setForme(String v){forme=v;}
    public String getCategorie(){return categorie;} public void setCategorie(String v){categorie=v;}
}
