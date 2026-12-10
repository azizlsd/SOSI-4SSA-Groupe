package com.sosi.treatments.event;
import java.time.LocalTime;
public record RappelEvent(Long rappelId, Long traitementId, String userId, LocalTime heurePrise, String jours, boolean actif) {}
