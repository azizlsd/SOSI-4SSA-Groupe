package com.sosi.treatments.entity;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "rappels")
public class Rappel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long idRappel;
    @ManyToOne(optional = false) @JoinColumn(name = "traitement_id") private Traitement traitement;
    private LocalTime heurePrise;
    private String jours;
    private boolean actif = true;
    public Rappel() {}
    public Long getIdRappel(){return idRappel;} public void setIdRappel(Long v){idRappel=v;}
    public Traitement getTraitement(){return traitement;} public void setTraitement(Traitement v){traitement=v;}
    public LocalTime getHeurePrise(){return heurePrise;} public void setHeurePrise(LocalTime v){heurePrise=v;}
    public String getJours(){return jours;} public void setJours(String v){jours=v;}
    public boolean isActif(){return actif;} public void setActif(boolean v){actif=v;}
}
