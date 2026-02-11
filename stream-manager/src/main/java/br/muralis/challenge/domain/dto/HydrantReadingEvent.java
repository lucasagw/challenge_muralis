package br.muralis.challenge.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record HydrantReadingEvent(
        String hydrantId,
        String clientId,
        BigDecimal volumeM3,
        LocalDateTime timestamp) {
}
