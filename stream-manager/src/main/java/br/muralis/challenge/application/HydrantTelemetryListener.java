package br.muralis.challenge.application;

import br.muralis.challenge.domain.dto.HydrantReadingEvent;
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
public class HydrantTelemetryListener {

    private final ObjectMapper objectMapper;
    private final RabbitTemplate rabbitTemplate;
    private final Queue persistQueue;

    public HydrantTelemetryListener(ObjectMapper objectMapper, RabbitTemplate rabbitTemplate, @Qualifier(RabbitQueueConfig.QUEUE_HYDRANT_READINGS) Queue persistQueue) {
        this.objectMapper = objectMapper;
        this.rabbitTemplate = rabbitTemplate;
        this.persistQueue = persistQueue;
    }

    @Bean
    public Consumer<String> hydrantReadings() {
        return rawJson -> {
            try {

                var event = objectMapper.readValue(rawJson, HydrantReadingEvent.class);

                log.info("Processing reading for hydrant: {}", event.hydrantId());

                rabbitTemplate.convertAndSend(this.persistQueue.getName(), rawJson);

            } catch (JsonProcessingException e) {
                log.error("Discarding malformed JSON in hydrant_readings: {}", rawJson, e);

            } catch (Exception e) {
                log.error("Unexpected error processing hydrant reading", e);
                throw new RuntimeException("Requeuing message due to system error", e);
            }
        };
    }
}
