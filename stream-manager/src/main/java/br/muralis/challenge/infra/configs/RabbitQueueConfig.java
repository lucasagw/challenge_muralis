package br.muralis.challenge.infra.configs;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitQueueConfig {

    public static final String QUEUE_HYDRANT_READINGS = "hydrant.readings.persist";
    public static final String QUEUE_PIPE_PRESSURE = "pipe.pressure.persist";
    public static final String QUEUE_NOTIFICATIONS = "notifications";
    public static final String QUEUE_MAINTENANCE = "maintenance.work-orders";

    /**
     * Usei fila Clássica para Manutenção porque ela funciona como um 'To-Do List': assim que a Ordem de Serviço é criada,
     * a mensagem é deletada para evitar duplicidade. Já para as demais, usei Stream porque preciso do histórico
     * para auditoria e replay de eventos.
     *
     */

    @Bean(QUEUE_HYDRANT_READINGS)
    public Queue queueHydrantReadingsPersist() {
        return QueueBuilder.durable(QUEUE_HYDRANT_READINGS)
                .stream()
                .withArgument("x-max-age", "72h")
                .withArgument("x-max-length-bytes", 5_000_000_000L) // 5GB
                .build();
    }

    @Bean(QUEUE_PIPE_PRESSURE)
    public Queue queuePipePressurePersist() {
        return QueueBuilder.durable(QUEUE_PIPE_PRESSURE)
                .stream()
                .withArgument("x-max-age", "72h")
                .withArgument("x-max-length-bytes", 5_000_000_000L)
                .build();
    }

    @Bean(QUEUE_NOTIFICATIONS)
    public Queue queueNotifications() {
        return QueueBuilder.durable(QUEUE_NOTIFICATIONS)
                .stream()
                .withArgument("x-max-age", "24h")
                .withArgument("x-max-length-bytes", 1_000_000_000L) // 1GB
                .build();
    }

    @Bean(QUEUE_MAINTENANCE)
    public Queue queueMaintenance() {
        //Fila durável padrão (não precisa ser stream para ordem de serviço)
        return QueueBuilder.durable(QUEUE_MAINTENANCE).build();
    }
}
