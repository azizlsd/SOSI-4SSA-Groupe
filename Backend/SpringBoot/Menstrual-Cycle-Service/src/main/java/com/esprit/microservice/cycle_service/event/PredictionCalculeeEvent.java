package com.esprit.microservice.cycle_service.event;

import java.time.LocalDate;

public record PredictionCalculeeEvent(Long cycleId,
                                      Long utilisatriceId,
                                      LocalDate dateProchaineMenstruation,
                                      LocalDate dateOvulation) {}