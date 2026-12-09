package com.sosi.aidedon.entity;

import com.sosi.aidedon.entity.enums.GroupeSanguin;
import com.sosi.aidedon.entity.enums.NiveauUrgence;
import com.sosi.aidedon.entity.enums.StatutDemande;
import com.sosi.aidedon.entity.enums.TypeDemande;
import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Demande de don (sang ou organe) publiée par un patient, un proche ou un centre.
 */
@Entity
@Table(name = "demande_don", indexes = {
        @Index(name = "idx_demande_statut", columnList = "statut"),
        @Index(name = "idx_demande_region", columnList = "region")
})
public class DemandeDon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_demande")
    private Long idDemande;

    /** Auteur de la demande (sub Keycloak). */
    @Column(name = "user_id", nullable = false)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_demande", nullable = false, length = 10)
    private TypeDemande typeDemande;

    @Column(nullable = false, length = 100)
    private String region;

    /** Obligatoire si typeDemande = ORGANE (rein, foie, cornée...). */
    @Column(name = "type_organe", length = 50)
    private String typeOrgane;

    /** Groupe sanguin du receveur (obligatoire si typeDemande = SANG). */
    @Enumerated(EnumType.STRING)
    @Column(name = "groupe_sanguin", length = 10)
    private GroupeSanguin groupeSanguin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private NiveauUrgence urgence;

    @Column(name = "date_demande", nullable = false)
    private LocalDate dateDemande;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatutDemande statut;

    /** Centre où le don doit être effectué (facultatif). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_centre")
    private CentreDon centre;

    public DemandeDon() {
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Construction fluide : DemandeDon.builder().xxx(...).build() */
    public static class Builder {
        private final DemandeDon o = new DemandeDon();

        public Builder idDemande(Long idDemande) {
            o.idDemande = idDemande;
            return this;
        }

        public Builder userId(String userId) {
            o.userId = userId;
            return this;
        }

        public Builder typeDemande(TypeDemande typeDemande) {
            o.typeDemande = typeDemande;
            return this;
        }

        public Builder region(String region) {
            o.region = region;
            return this;
        }

        public Builder typeOrgane(String typeOrgane) {
            o.typeOrgane = typeOrgane;
            return this;
        }

        public Builder groupeSanguin(GroupeSanguin groupeSanguin) {
            o.groupeSanguin = groupeSanguin;
            return this;
        }

        public Builder urgence(NiveauUrgence urgence) {
            o.urgence = urgence;
            return this;
        }

        public Builder dateDemande(LocalDate dateDemande) {
            o.dateDemande = dateDemande;
            return this;
        }

        public Builder statut(StatutDemande statut) {
            o.statut = statut;
            return this;
        }

        public Builder centre(CentreDon centre) {
            o.centre = centre;
            return this;
        }

        public DemandeDon build() {
            return o;
        }
    }

    public Long getIdDemande() {
        return idDemande;
    }

    public void setIdDemande(Long idDemande) {
        this.idDemande = idDemande;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public TypeDemande getTypeDemande() {
        return typeDemande;
    }

    public void setTypeDemande(TypeDemande typeDemande) {
        this.typeDemande = typeDemande;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getTypeOrgane() {
        return typeOrgane;
    }

    public void setTypeOrgane(String typeOrgane) {
        this.typeOrgane = typeOrgane;
    }

    public GroupeSanguin getGroupeSanguin() {
        return groupeSanguin;
    }

    public void setGroupeSanguin(GroupeSanguin groupeSanguin) {
        this.groupeSanguin = groupeSanguin;
    }

    public NiveauUrgence getUrgence() {
        return urgence;
    }

    public void setUrgence(NiveauUrgence urgence) {
        this.urgence = urgence;
    }

    public LocalDate getDateDemande() {
        return dateDemande;
    }

    public void setDateDemande(LocalDate dateDemande) {
        this.dateDemande = dateDemande;
    }

    public StatutDemande getStatut() {
        return statut;
    }

    public void setStatut(StatutDemande statut) {
        this.statut = statut;
    }

    public CentreDon getCentre() {
        return centre;
    }

    public void setCentre(CentreDon centre) {
        this.centre = centre;
    }
}
