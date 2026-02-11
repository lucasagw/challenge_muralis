# 🌊 Stream Manager - Desafio Técnico Muralis

![Java 21](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-green?style=for-the-badge&logo=spring-boot)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-Streams-orange?style=for-the-badge&logo=rabbitmq)
![Docker](https://img.shields.io/badge/Docker-Compose-blue?style=for-the-badge&logo=docker)

Solução de alta performance para ingestão, análise e monitoramento de telemetria IoT (Hidrômetros e Sensores de Pressão), desenhada para suportar alta concorrência e garantir integridade de dados.

---

## 🏗️ Arquitetura da Solução

O sistema foi desenhado visando escalabilidade horizontal e desacoplamento via Event-Driven Architecture. A solução completa compõe-se de **7 módulos estratégicos**:

![Arquitetura da Solução](assets/arch.png)

* **Módulo de Captura de Dados:** Sensores IoT enviando leituras via MQTT.
* **Módulo de Gerenciamento (ESTE PROJETO):** Core do sistema. Paraleliza o processamento, detecta anomalias (vazamentos/sobrepressão) e publica eventos de domínio.
* **Módulo de Notificações:** Consome eventos de anomalia, entrega alertas ao cliente e responsáveis (E-mail/SMS).
* **Módulo de Manutenção (Operacional):** Reação crítica a incidentes. Gera Ordens de Serviço (OS) automaticamente e aciona equipes de campo para reparos.
* **Módulo de Processamento:** Fechamento de faturas e cálculos financeiros (Batch).
* **Módulo de Persistência:** Consumidor responsável pela gravação assíncrona e segura dos dados no Data Lake (NoSQL).
* **Módulo de Histórico:** API REST para consulta de dados, dashboards e analytics.

### 🧠 Decisões Arquiteturais e Estratégia de Dados

Para garantir alta disponibilidade e integridade em cenários de falha parcial, a arquitetura adota dois padrões fundamentais: **Persistência Segregada** e **Saga Pattern**.

#### 1. Persistência Segregada por Domínio (Polyglot Persistence)
Ao invés de um único banco de dados monolítico, adotamos uma estratégia de *Database-per-Service* alinhada ao **Domain-Driven Design (DDD)**. Isso isola falhas e otimiza a performance de escrita vs. leitura:

* **🟦 Telemetry DB (Write-Heavy):** Focado na ingestão massiva de séries temporais (leituras de hidrômetros e pressão). Otimizado para *High Throughput* e imutabilidade dos dados brutos.
* **🟪 Maintenance DB (Transactional):** Gerencia o ciclo de vida das Ordens de Serviço (OS). Armazena estados mutáveis (*Aberto, Em Andamento, Concluído*) e SLAs de atendimento, separando a operação física da ingestão de dados.
* **🟩 Invoices DB (Financial Audit):** Garante a imutabilidade dos registros financeiros. Uma vez gerada, a fatura torna-se um documento fiscal estático (Snapshot), independente de futuras alterações nas tarifas ou leituras, permitindo auditoria e 2ª via rápida.

#### 2. Consistência via Saga Pattern
Como os dados estão distribuídos, não utilizamos transações ACID globais (que bloqueiam recursos). Garantimos a **Consistência Eventual** através do padrão Saga Coreografada, focado nos dois fluxos críticos:

* **Saga Financeira (Billing):**
  * *Fluxo:* O `Spring Batch` gera a fatura no estado **CREATED** -> Publica Evento -> O `Job de Envio` processa a notificação.
  * *Compensação:* O sucesso ou falha no envio do e-mail dispara uma atualização assíncrona no `Invoices DB` para o status **SENT** ou **ERROR_SENDING**. Isso garante que o estado financeiro reflita a realidade da comunicação com o cliente, permitindo retentativas sem duplicidade de cobrança.

* **Saga de Segurança (Safety & Maintenance):**
  * *Fluxo (Fan-out):* Uma anomalia crítica dispara eventos simultâneos para Notificação e Manutenção.
  * *Self-Healing:* Se o módulo de Manutenção falhar ao persistir a Ordem de Serviço (erro técnico), ele publica um evento de **Falha Operacional Crítica**. O sistema reage alertando canais administrativos, garantindo que um vazamento grave nunca seja ignorado por falha sistêmica.

---

## 🚀 Diferenciais Técnicos (MVP)

Este repositório contém a implementação do **Módulo de Gerenciamento**, incorporando práticas modernas de engenharia de software:

* **RabbitMQ Streams:** Uso de filas de *append-only log* para alta taxa de transferência e retenção de histórico.
* **Resiliência & Self-Healing:**
    * **Retry com Backoff Exponencial:** Tratamento automático de falhas transientes.
    * **Dead Letter Queues (DLQ):** Isolamento automático de mensagens com erro (Poison Messages) para evitar perda de dados e loops infinitos.
* **Clean Code & DDD:** Modelagem rica de domínio (`PressureMeasurementEvent`, `HydrantReadingEvent`) e separação clara de responsabilidades.

---

## 🛠️ Pré-requisitos

* **Docker** e **Docker Compose**
* **Java JDK 21**
* **Maven**

---

## ▶️ Como Executar (Ambiente Completo)

A aplicação foi containerizada para facilitar a execução. Não é necessário instalar o RabbitMQ localmente, o Docker fará tudo.

### 1. Gerar o artefato (Build)
Na raiz do projeto, execute:
```bash
mvn clean package -DskipTests

```

### 2. Subir a Infraestrutura

Utilize o Docker Compose para orquestrar o RabbitMQ (com plugins de Management e Stream habilitados) e a API:

```bash
docker-compose up --build

```

### 3. Acessar

* **RabbitMQ Management:** [http://localhost:15672](https://www.google.com/search?q=http://localhost:15672)
* **Usuário:** `guest`
* **Senha:** `guest`

---

## 🧪 Evidências de Teste

Publique mensagens nas filas de entrada e acompanhe o resultado no terminal. Confirme a gravação nas filas de persistência e o envio de alertas para a fila de notificações quando houver anomalias.

![example_1.png](assets%2Fexample_1.png)

![example_2.png](assets%2Fexample_2.png)

![example_3.png](assets%2Fexample_3.png)

![example_4.png](assets%2Fexample_4.png)

![example_5.png](assets%2Fexample_5.png)

![example_6.png](assets%2Fexample_6.png)


