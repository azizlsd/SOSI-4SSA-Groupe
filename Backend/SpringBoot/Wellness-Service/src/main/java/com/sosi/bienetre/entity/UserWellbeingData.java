package com.sosi.bienetre.entity;

import com.sosi.bienetre.entity.enums.Gender;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Questionnaire de bien-être rempli par l'utilisateur (USERWELLBEINGDATA).
 * Chaque indicateur est une note de 1 (jamais / pas du tout) à 5 (très souvent / énormément),
 * sauf classAttendance où 5 = toujours présent en cours.
 */
@Entity
@Table(name = "user_wellbeing_data", indexes = @Index(name = "idx_wellbeing_user", columnList = "user_id"))
public class UserWellbeingData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identifiant Keycloak de l'utilisateur (l'utilisateur appartient au User Service). */
    @Column(name = "user_id", nullable = false)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Gender gender;

    private Integer age;
    /** Ressenti général de stress (1 à 5) */
    @Column(name = "stress_experience", nullable = false)
    private Integer stressExperience;
    /** Anxiété / tension (1 à 5) */
    @Column(name = "anxiety_tension", nullable = false)
    private Integer anxietyTension;
    /** Problèmes de sommeil (1 à 5) */
    @Column(name = "sleep_problems", nullable = false)
    private Integer sleepProblems;
    /** Agitation / nervosité (1 à 5) */
    @Column(name = "restlessness", nullable = false)
    private Integer restlessness;
    /** Maux de tête (1 à 5) */
    @Column(name = "headaches", nullable = false)
    private Integer headaches;
    /** Irritabilité (1 à 5) */
    @Column(name = "irritability", nullable = false)
    private Integer irritability;
    /** Difficultés de concentration (1 à 5) */
    @Column(name = "concentration_problems", nullable = false)
    private Integer concentrationProblems;
    /** Tristesse / moral bas (1 à 5) */
    @Column(name = "sadness_low_mood", nullable = false)
    private Integer sadnessLowMood;
    /** Problèmes de santé (1 à 5) */
    @Column(name = "health_issues", nullable = false)
    private Integer healthIssues;
    /** Solitude / isolement (1 à 5) */
    @Column(name = "loneliness_isolation", nullable = false)
    private Integer lonelinessIsolation;
    /** Surcharge d'études (1 à 5) */
    @Column(name = "academic_overload", nullable = false)
    private Integer academicOverload;
    /** Compétition entre camarades (1 à 5) */
    @Column(name = "peer_competition", nullable = false)
    private Integer peerCompetition;
    /** Stress relationnel (1 à 5) */
    @Column(name = "relationship_stress", nullable = false)
    private Integer relationshipStress;
    /** Environnement de travail stressant (1 à 5) */
    @Column(name = "work_environment", nullable = false)
    private Integer workEnvironment;
    /** Manque de temps de détente (1 à 5) */
    @Column(name = "lack_relaxation_time", nullable = false)
    private Integer lackRelaxationTime;
    /** Environnement familial stressant (1 à 5) */
    @Column(name = "home_environment", nullable = false)
    private Integer homeEnvironment;
    /** Assiduité en cours (5 = toujours présent) (1 à 5) */
    @Column(name = "class_attendance", nullable = false)
    private Integer classAttendance;
    /** Changements de poids (1 à 5) */
    @Column(name = "weight_changes", nullable = false)
    private Integer weightChanges;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public UserWellbeingData() {
    }

    /** Tous les indicateurs (nom lisible -> note), dans l'ordre du questionnaire. */
    public Map<String, Integer> indicateurs() {
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("stressExperience", stressExperience);
        m.put("anxietyTension", anxietyTension);
        m.put("sleepProblems", sleepProblems);
        m.put("restlessness", restlessness);
        m.put("headaches", headaches);
        m.put("irritability", irritability);
        m.put("concentrationProblems", concentrationProblems);
        m.put("sadnessLowMood", sadnessLowMood);
        m.put("healthIssues", healthIssues);
        m.put("lonelinessIsolation", lonelinessIsolation);
        m.put("academicOverload", academicOverload);
        m.put("peerCompetition", peerCompetition);
        m.put("relationshipStress", relationshipStress);
        m.put("workEnvironment", workEnvironment);
        m.put("lackRelaxationTime", lackRelaxationTime);
        m.put("homeEnvironment", homeEnvironment);
        m.put("classAttendance", classAttendance);
        m.put("weightChanges", weightChanges);
        return m;
    }

    // ---- getters / setters ----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Integer getStressExperience() {
        return stressExperience;
    }

    public void setStressExperience(Integer stressExperience) {
        this.stressExperience = stressExperience;
    }

    public Integer getAnxietyTension() {
        return anxietyTension;
    }

    public void setAnxietyTension(Integer anxietyTension) {
        this.anxietyTension = anxietyTension;
    }

    public Integer getSleepProblems() {
        return sleepProblems;
    }

    public void setSleepProblems(Integer sleepProblems) {
        this.sleepProblems = sleepProblems;
    }

    public Integer getRestlessness() {
        return restlessness;
    }

    public void setRestlessness(Integer restlessness) {
        this.restlessness = restlessness;
    }

    public Integer getHeadaches() {
        return headaches;
    }

    public void setHeadaches(Integer headaches) {
        this.headaches = headaches;
    }

    public Integer getIrritability() {
        return irritability;
    }

    public void setIrritability(Integer irritability) {
        this.irritability = irritability;
    }

    public Integer getConcentrationProblems() {
        return concentrationProblems;
    }

    public void setConcentrationProblems(Integer concentrationProblems) {
        this.concentrationProblems = concentrationProblems;
    }

    public Integer getSadnessLowMood() {
        return sadnessLowMood;
    }

    public void setSadnessLowMood(Integer sadnessLowMood) {
        this.sadnessLowMood = sadnessLowMood;
    }

    public Integer getHealthIssues() {
        return healthIssues;
    }

    public void setHealthIssues(Integer healthIssues) {
        this.healthIssues = healthIssues;
    }

    public Integer getLonelinessIsolation() {
        return lonelinessIsolation;
    }

    public void setLonelinessIsolation(Integer lonelinessIsolation) {
        this.lonelinessIsolation = lonelinessIsolation;
    }

    public Integer getAcademicOverload() {
        return academicOverload;
    }

    public void setAcademicOverload(Integer academicOverload) {
        this.academicOverload = academicOverload;
    }

    public Integer getPeerCompetition() {
        return peerCompetition;
    }

    public void setPeerCompetition(Integer peerCompetition) {
        this.peerCompetition = peerCompetition;
    }

    public Integer getRelationshipStress() {
        return relationshipStress;
    }

    public void setRelationshipStress(Integer relationshipStress) {
        this.relationshipStress = relationshipStress;
    }

    public Integer getWorkEnvironment() {
        return workEnvironment;
    }

    public void setWorkEnvironment(Integer workEnvironment) {
        this.workEnvironment = workEnvironment;
    }

    public Integer getLackRelaxationTime() {
        return lackRelaxationTime;
    }

    public void setLackRelaxationTime(Integer lackRelaxationTime) {
        this.lackRelaxationTime = lackRelaxationTime;
    }

    public Integer getHomeEnvironment() {
        return homeEnvironment;
    }

    public void setHomeEnvironment(Integer homeEnvironment) {
        this.homeEnvironment = homeEnvironment;
    }

    public Integer getClassAttendance() {
        return classAttendance;
    }

    public void setClassAttendance(Integer classAttendance) {
        this.classAttendance = classAttendance;
    }

    public Integer getWeightChanges() {
        return weightChanges;
    }

    public void setWeightChanges(Integer weightChanges) {
        this.weightChanges = weightChanges;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
