package br.muralis.challenge.application;

import br.muralis.challenge.application.component.PressureAnomalyDetector;
import br.muralis.challenge.domain.dto.PressureMeasurementEvent;
import br.muralis.challenge.domain.vo.NotificationVO;
import br.muralis.challenge.infra.configs.RabbitQueueConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.function.Consumer;

@Slf4j
@Service
public class PressureTelemetryListener {

    private final ObjectMapper objectMapper;
    private final RabbitTemplate rabbitTemplate;
    private final Queue persistQueue;
    private final Queue notificationQueue;
    private final Queue maintenanceQueue;
    private final PressureAnomalyDetector pressureAnomalyDetector;

    public PressureTelemetryListener(ObjectMapper objectMapper,
                                     RabbitTemplate rabbitTemplate,
                                     @Qualifier(RabbitQueueConfig.QUEUE_PIPE_PRESSURE) Queue persistQueue,
                                     @Qualifier(RabbitQueueConfig.QUEUE_NOTIFICATIONS) Queue notificationQueue,
                                     @Qualifier(RabbitQueueConfig.QUEUE_MAINTENANCE) Queue maintenanceQueue,
                                     PressureAnomalyDetector pressureAnomalyDetector) {
        this.objectMapper = objectMapper;
        this.rabbitTemplate = rabbitTemplate;
        this.persistQueue = persistQueue;
        this.notificationQueue = notificationQueue;
        this.maintenanceQueue = maintenanceQueue;
        this.pressureAnomalyDetector = pressureAnomalyDetector;
    }

    @Bean
    public Consumer<String> processPressureTelemetry() {
        return rawJson -> {
            try {
                var event = objectMapper.readValue(rawJson, PressureMeasurementEvent.class);
                log.info("Processing pressure reading: {}", event);

                rabbitTemplate.convertAndSend(persistQueue.getName(), rawJson);

                pressureAnomalyDetector.analyze(event).ifPresent(notification -> {
                    sendNotification(notification);
                    sendMaintenanceOrder(notification);
                });

            } catch (JsonProcessingException e) {
                log.error("Discarding malformed JSON message: {}", rawJson, e);
            } catch (Exception e) {
                log.error("Unexpected error processing message", e);
                throw new RuntimeException("Requeuing message due to system error", e);
            }
        };
    }

    private void sendNotification(NotificationVO notification) {
        try {
            var json = objectMapper.writeValueAsString(notification);
            rabbitTemplate.convertAndSend(notificationQueue.getName(), json);
            log.info("Notification sent to queue: {}", notification.getType());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize notification", e);
        }
    }

    private void sendMaintenanceOrder(NotificationVO notification) {
        try {
            var json = objectMapper.writeValueAsString(notification);
            rabbitTemplate.convertAndSend(maintenanceQueue.getName(), json);
            log.info("Work Order request sent to maintenance queue for: {}", notification.getType());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize work order", e);
        }
    }
}
