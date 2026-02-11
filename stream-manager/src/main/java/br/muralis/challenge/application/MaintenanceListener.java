package br.muralis.challenge.application;

import br.muralis.challenge.infra.configs.RabbitQueueConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MaintenanceListener {

    /**
     * Este Listener simula o Módulo de Manutenção externo.
     * Ele escuta a fila 'maintenance.work-orders' e simula a criação de uma OS.
     */
    @RabbitListener(queues = RabbitQueueConfig.QUEUE_MAINTENANCE)
    public void processWorkOrder(String payload) {
        log.info("----------------------------------------------------------------");
        log.info("[MAINTENANCE MODULE] 🚨 Critical Anomaly Event Received!");
        log.info("[MAINTENANCE MODULE] ⚙️ Processing payload: {}", payload);

        // Simulação de delay de processamento (banco de dados, despacho de equipe, etc)
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Gera um número de protocolo aleatório para dar realidade ao log
        long protocol = (long) (Math.random() * 100000);

        log.info("[MAINTENANCE MODULE] ✅ Emergency Work Order (OS) #{} created successfully.", protocol);
        log.info("[MAINTENANCE MODULE] 👷 Field Team dispatched to location.");
        log.info("----------------------------------------------------------------");
    }
}