package com.sosi.treatments.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity
@Table(name = "traitements")
public class Traitement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long idTraitement;
    @NotBlank private String userId;
    @NotBlank private String medecinId;
    @ManyToOne(optional = false) @JoinColumn(name = "medicament_id") private Medicament medicament;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Integer quantite;
    @Enumerated(EnumType.STRING) private StatutTraitement statut = StatutTraitement.EN_COURS;
    @Column(length = 2000) private String instructions;
    public Traitement() {}
    public Long getIdTraitement(){return idTraitement;} public void setIdTraitement(Long v){idTraitement=v;}
    public String getUserId(){return userId;} public void setUserId(String v){userId=v;}
    public String getMedecinId(){return medecinId;} public void setMedecinId(String v){medecinId=v;}
    public Medicament getMedicament(){return medicament;} public void setMedicament(Medicament v){medicament=v;}
    public LocalDate getDateDebut(){return dateDebut;} public void setDateDebut(LocalDate v){dateDebut=v;}
    public LocalDate getDateFin(){return dateFin;} public void setDateFin(LocalDate v){dateFin=v;}
    public Integer getQuantite(){return quantite;} public void setQuantite(Integer v){quantite=v;}
    public StatutTraitement getStatut(){return statut;} public void setStatut(StatutTraitement v){statut=v;}
    public String getInstructions(){return instructions;} public void setInstructions(String v){instructions=v;}
}
