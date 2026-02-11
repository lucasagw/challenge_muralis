package br.muralis.challenge.application.component;

import br.muralis.challenge.domain.dto.PressureMeasurementEvent;
import br.muralis.challenge.domain.enums.PressureAnomalyType;
import br.muralis.challenge.domain.vo.NotificationVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PressureAnomalyDetectorTest {

    private PressureAnomalyDetector detector;

    private final BigDecimal MIN_LIMIT = new BigDecimal("10.0");
    private final BigDecimal MAX_LIMIT = new BigDecimal("35.0");

    @Mock
    private PressureMeasurementEvent event;

    @BeforeEach
    void setUp() {
        detector = new PressureAnomalyDetector(MIN_LIMIT, MAX_LIMIT);
    }

    @Test
    @DisplayName("Should detect POSSIBLE_LEAK when pressure is below minimum limit")
    void analyze_ShouldReturnPossibleLeak_WhenPressureIsLow() {
        BigDecimal lowPressure = new BigDecimal("9.9");
        when(event.pressureMca()).thenReturn(lowPressure);
        when(event.sensorId()).thenReturn("SENSOR-01");


        Optional<NotificationVO> result = detector.analyze(event);

        assertTrue(result.isPresent());
        assertEquals(PressureAnomalyType.POSSIBLE_LEAK, result.get().getType());
        assertEquals(event, result.get().getValue());
    }

    @Test
    @DisplayName("Should detect OVER_PRESSURE when pressure is above maximum limit")
    void analyze_ShouldReturnOverPressure_WhenPressureIsHigh() {
        BigDecimal highPressure = new BigDecimal("35.1");
        when(event.pressureMca()).thenReturn(highPressure);
        when(event.sensorId()).thenReturn("SENSOR-02");

        Optional<NotificationVO> result = detector.analyze(event);

        assertTrue(result.isPresent());
        assertEquals(PressureAnomalyType.OVER_PRESSURE, result.get().getType());
        assertEquals(event, result.get().getValue());
    }

    @Test
    @DisplayName("Should return Empty when pressure is within normal range")
    void analyze_ShouldReturnEmpty_WhenPressureIsNormal() {
        BigDecimal normalPressure = new BigDecimal("15.0");
        when(event.pressureMca()).thenReturn(normalPressure);
        when(event.sensorId()).thenReturn("SENSOR-03");

        Optional<NotificationVO> result = detector.analyze(event);

        assertTrue(result.isEmpty(), "Should not return notification for normal pressure");
    }

    @Test
    @DisplayName("Should return Empty when pressure is exactly the MIN limit")
    void analyze_ShouldReturnEmpty_WhenPressureIsExactlyMinLimit() {
        when(event.pressureMca()).thenReturn(MIN_LIMIT);
        when(event.sensorId()).thenReturn("SENSOR-04");

        Optional<NotificationVO> result = detector.analyze(event);

        assertTrue(result.isEmpty(), "Boundary value (exact min) should be considered normal");
    }

    @Test
    @DisplayName("Should return Empty when pressure is exactly the MAX limit")
    void analyze_ShouldReturnEmpty_WhenPressureIsExactlyMaxLimit() {
        when(event.pressureMca()).thenReturn(MAX_LIMIT);
        when(event.sensorId()).thenReturn("SENSOR-05");

        Optional<NotificationVO> result = detector.analyze(event);

        assertTrue(result.isEmpty(), "Boundary value (exact max) should be considered normal");
    }

    @Test
    @DisplayName("Should return Empty when input event is null")
    void analyze_ShouldReturnEmpty_WhenEventIsNull() {
        Optional<NotificationVO> result = detector.analyze(null);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should return Empty when pressure value inside event is null")
    void analyze_ShouldReturnEmpty_WhenPressureIsNull() {
        when(event.pressureMca()).thenReturn(null);

        Optional<NotificationVO> result = detector.analyze(event);

        assertTrue(result.isEmpty());
    }
}