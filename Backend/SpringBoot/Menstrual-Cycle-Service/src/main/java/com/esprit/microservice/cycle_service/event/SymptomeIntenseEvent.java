package com.esprit.microservice.cycle_service.event;

import java.time.LocalDate;

public record SymptomeIntenseEvent(Long cycleId,
                                   Long utilisatriceId,
                                   String type,
                                   Integer intensite,
                                   LocalDate dateObservation) {}