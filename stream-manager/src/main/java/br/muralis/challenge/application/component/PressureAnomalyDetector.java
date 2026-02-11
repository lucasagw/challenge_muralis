package br.muralis.challenge.application.component;

import br.muralis.challenge.domain.dto.PressureMeasurementEvent;
import br.muralis.challenge.domain.enums.PressureAnomalyType;
import br.muralis.challenge.domain.vo.NotificationVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Component
public class PressureAnomalyDetector {

    private final BigDecimal minLimit;
    private final BigDecimal maxLimit;

    public PressureAnomalyDetector(@Value("${app.pipe.pressure.limits.min}") BigDecimal minLimit,
                                   @Value("${app.pipe.pressure.limits.max}") BigDecimal maxLimit) {
        this.minLimit = minLimit;
        this.maxLimit = maxLimit;
    }

    public Optional<NotificationVO> analyze(PressureMeasurementEvent event) {
        if (Objects.isNull(event) || Objects.isNull(event.pressureMca())) {
            log.warn("Invalid or null reading received: {}", event);
            return Optional.empty();
        }

        log.info("Analyze pressure anomaly from: {}", event);

        BigDecimal pressure = event.pressureMca();
        PressureAnomalyType anomalyType = null;

        if (isPressureTooLow(pressure)) {
            log.warn("Anomaly detected (LOW PRESSURE): Sensor={}, Value={}", event.sensorId(), pressure);
            anomalyType = PressureAnomalyType.POSSIBLE_LEAK;

        } else if (isPressureTooHigh(pressure)) {
            log.warn("Anomaly detected (HIGH PRESSURE): Sensor={}, Value={}", event.sensorId(), pressure);
            anomalyType = PressureAnomalyType.OVER_PRESSURE;

        } else {
            log.info("Normal pressure: Sensor={}, Value={}", event.sensorId(), pressure);
        }

        return Optional.ofNullable(anomalyType)
                .map(type -> buildNotification(type, event));
    }

    private boolean isPressureTooLow(BigDecimal pressure) {
        return pressure.compareTo(minLimit) < 0;
    }

    private boolean isPressureTooHigh(BigDecimal pressure) {
        return pressure.compareTo(maxLimit) > 0;
    }

    private NotificationVO buildNotification(PressureAnomalyType type, PressureMeasurementEvent event) {
        return NotificationVO.builder()
                .message(type.getDefaultMessage())
                .type(type)
                .value(event)
                .build();
    }
}
