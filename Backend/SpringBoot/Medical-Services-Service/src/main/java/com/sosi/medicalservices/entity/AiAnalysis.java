package com.sosi.medicalservices.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "analyse_ai")
public class AiAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String symptomes;

    @Column(name = "niveau_risque", nullable = false, length = 80)
    private String niveauRisque;

    @Column(name = "specialite_recommandee", nullable = false, length = 120)
    private String specialiteRecommandee;

    @Column(name = "decision_proposee", nullable = false, length = 500)
    private String decisionProposee;

    protected AiAnalysis() {}

    public AiAnalysis(String symptomes, String niveauRisque, String specialiteRecommandee,
                      String decisionProposee) {
        update(symptomes, niveauRisque, specialiteRecommandee, decisionProposee);
    }

    public Long getId() { return id; }
    public String getSymptomes() { return symptomes; }
    public String getNiveauRisque() { return niveauRisque; }
    public String getSpecialiteRecommandee() { return specialiteRecommandee; }
    public String getDecisionProposee() { return decisionProposee; }

    public void update(String symptomes, String niveauRisque, String specialiteRecommandee,
                       String decisionProposee) {
        this.symptomes = symptomes;
        this.niveauRisque = niveauRisque;
        this.specialiteRecommandee = specialiteRecommandee;
        this.decisionProposee = decisionProposee;
    }
}
