## 📅 Planejamento de Sprints: Ciclo Completo (Dev + QA + Ops)

### Resumo do Projeto 

* **Total de Sprints:** 8 Sprints.
* **Duração:** ~4 Meses.
* **Fases:** Setup -> Desenvolvimento -> Homologação (QA/UAT) -> Produção (Go-Live).
* **Carga Horária Total Estimada:** **520 Horas**.

---

### 🚀 Sprint 0: Fundação, Repositórios e Pipeline Inicial

**Objetivo:** Preparar o terreno.

| ID | Tarefa | Módulo | Horas |
| --- | --- | --- | --- |
| T0.1 | Criação da Organização e Repositórios no Git (Backend, Infra, Docs) | DevOps | 4h |
| T0.2 | Definição da Estratégia de Branching (Configurar regras de proteção da `main`) | DevOps | 4h |
| T0.3 | Setup do SonarQube/Lint (Qualidade de código) | DevOps | 6h |
| T0.4 | Criação do `Dockerfile` Otimizado (Multi-stage build) para os serviços Java | DevOps | 8h |
| T0.5 | **Pipeline CI (V1):** Build e Testes Unitários automáticos no Pull Request | DevOps | 10h |
| T0.6 | Definição de Variáveis de Ambiente por Stage (application-dev.yml, -prod.yml) | Infra | 6h |
| T0.7 | Setup de Containers de Apoio (RabbitMQ, Bancos) via Docker Compose | Infra | 8h |
| **Total** |  |  | **46h** |

---

### Sprint 1: Ingestão de Dados & Pipeline CD (Dev)

**Objetivo:** O código da ingestão deve rodar e, ao ser mergeado, deve aparecer no ambiente de DEV.

| ID | Tarefa | Módulo | Horas |
| --- | --- | --- | --- |
| T1.1 | Implementação do DTOs/Events e Listeners (Código Java) | Manager | 12h |
| T1.2 | Configuração RabbitMQ (Exchanges/Queues) via Código | Infra | 8h |
| T1.3 | **Pipeline CD (Dev):** Deploy automático no ambiente de DEV após merge na `develop` | DevOps | 10h |
| T1.4 | Script de "Health Check" para verificar se os serviços subiram após deploy | DevOps | 4h |
| T1.5 | Testes de Integração (Gerador -> Rabbit -> Listener) | Test | 10h |
| T1.6 | Mock Sensors (Script gerador de carga) | Test | 6h |
| **Total** |  |  | **50h** |

---

### Sprint 2: Core Business & Qualidade

**Objetivo:** Detectar vazamentos e garantir que código ruim não passe pelo pipeline (Quality Gates).

| ID | Tarefa | Módulo | Horas |
| --- | --- | --- | --- |
| T2.1 | Regras de Negócio: Vazamento e Sobrepressão | Manager | 16h |
| T2.2 | Implementação do Fan-out (RabbitMQ) | Manager | 8h |
| T2.3 | **Pipeline Update:** Bloquear Merge se cobertura de testes < 80% (SonarQube) | DevOps | 6h |
| T2.4 | Setup do Banco NoSQL e Persistence Service | Persistence | 12h |
| T2.5 | Configuração de Logs | DevOps | 8h |
| T2.6 | Criação do Ambiente de HML (Homologação) - Separação lógica | Infra | 6h |
| **Total** |  |  | **56h** |

---

### Sprint 3: Sagas Operacionais & Release HML

**Objetivo:** Implementar a Saga de Manutenção e promover a primeira versão estável para Homologação.

| ID | Tarefa | Módulo | Horas |
| --- | --- | --- | --- |
| T3.1 | Implementação do Listener de Manutenção e Entidade OS | Maintenance | 14h |
| T3.2 | Implementação do Notifier Service | Notifier | 8h |
| T3.3 | **Saga Pattern:** Compensação e Erros Críticos | Core | 20h |
| T3.4 | **Pipeline CD (HML):** Automação de Deploy em HML via Tag Git (ex: `v1.0.0-rc`) | DevOps | 8h |
| T3.5 | Teste de Carga em HML (Validar comportamento do RabbitMQ sob estresse) | Test | 12h |
| T3.6 | Configuração de Alertas de Infra (CPU/Memória dos Containers) | DevOps | 6h |
| **Total** |  |  | **68h** |

---

### Sprint 4: Saga Financeira & Infraestrutura Produtiva

**Objetivo:** Faturamento complexo e preparação do ambiente de Produção (Segurança e Performance).

| ID | Tarefa | Módulo | Horas |
| --- | --- | --- | --- |
| T4.1 | Spring Batch: Leitura, Processamento e Escrita (Faturas) | Billing | 24h |
| T4.2 | Job de Envio de Fatura e Saga de Rollback Financeiro | Billing | 16h |
| T4.3 | Hardening de Segurança (Secrets Management para senhas de banco/broker) | Security | 10h |
| T4.4 | **Pipeline CD (Prod):** Deploy em Produção com aprovação manual | DevOps | 8h |
| T4.5 | Otimização de Índices no Banco de Dados (Performance Tuning) | DBA | 6h |
| T4.6 | Setup de Backup Automático dos Bancos | Infra | 6h |
| **Total** |  |  | **70h** |

---

### Sprint 5: APIs, Observabilidade & Go-Live

**Objetivo:** Entregar as APIs finais, painéis de monitoramento e virada de chave para Produção.

| ID | Tarefa | Módulo | Horas |
| --- | --- | --- | --- |
| T5.1 | APIs REST: Histórico, Faturas e Status OS | History API | 18h |
| T5.2 | Documentação Swagger/OpenAPI (Exposta via Gateway) | Docs | 6h |
| T5.3 | Criação de Dashboard Técnico: Filas, Erros, Vazamentos/min | DevOps | 12h |
| T5.4 | Teste de Disaster Recovery (Simular queda do RabbitMQ e recuperar) | Test | 10h |
| T5.5 | Documentação Final | Docs | 8h |
| T5.6 | Cerimônia de Go-Live (Deploy final e monitoramento assistido) | Mngmt | 4h |
| **Total** |  |  | **58h** |

---

### 🧪 Sprint 6: Homologação (HML), Stress Test & UAT

**Objetivo:** "Quebrar" o sistema antes que o cliente o faça. Validar se o *Saga Pattern* aguenta falhas reais e se o *Fan-out* suporta carga massiva.

| ID | Tarefa | Tipo | Horas |
| --- | --- | --- | --- |
| T6.1 | **Teste de Carga:** Simular 100k sensores enviando dados simultâneos (JMeter) | QA | 16h |
| T6.2 | **Teste de Caos:** Desligar o RabbitMQ e o Banco forçadamente durante o processamento para validar a recuperação | QA | 12h |
| T6.3 | **UAT (User Acceptance Test):** Validação funcional dos relatórios e faturas com dados reais (Massa de dados de HML) | Business | 10h |
| T6.4 | **Penetration Test (Básico):** Verificar se as APIs expostas têm falhas de segurança conhecidas | Security | 8h |
| T6.5 | **Bug Fixing de HML:** Correção de erros encontrados durante os testes de carga e UAT | Dev | 16h |
| T6.6 | **Dry-Run de Deploy:** Simulação exata do passo-a-passo do deploy de produção | DevOps | 6h |
| **Total** |  |  | **68h** |

---

### 🚀 Sprint 7: Go-Live (PROD) & Hypercare

**Objetivo:** Virada de chave oficial e monitoramento intensivo. Garantir que o ambiente produtivo esteja estável nos primeiros dias.

| ID | Tarefa | Tipo | Horas |
| --- | --- | --- | --- |
| T7.1 | **Janela de Deploy (Go-Live):** Execução dos scripts de infra e subida dos containers em PROD | DevOps | 6h |
| T7.2 | **Smoke Test em PROD:** Testes rápidos para garantir que as conexões (Banco/Broker) estão ativas | QA | 4h |
| T7.3 | **Configuração Final de Alertas:** Ajuste de CPU/Memória baseados no comportamento real | DevOps | 6h |
| T7.4 | **Monitoramento Assistido:** Equipe técnica monitorando logs em tempo real durante as primeiras 48h | Team | 16h |
| T7.5 | **Transferência de Conhecimento:** Entrega da documentação final e treinamento para o time de suporte N1 | Docs | 8h |
| T7.6 | **Encerramento do Projeto:** Reunião de Lições Aprendidas e arquivamento de artifacts | Mngmt | 4h |
| **Total** |  |  | **44h** |

---

### 📊 Resumo Executivo Final (Horas por Sprint)

| Sprint | Foco Principal | Perfil Principal | Horas Estimadas |
| --- | --- | --- | --- |
| **Sprint 0** | Setup & Fundação | DevOps/Infra | **46h** |
| **Sprint 1** | Ingestão & CI/CD Dev | Backend/DevOps | **50h** |
| **Sprint 2** | Core & Qualidade | Backend/QA | **56h** |
| **Sprint 3** | Sagas & Release HML | Backend/Arquiteto | **68h** |
| **Sprint 4** | Billing & Segurança | Backend/Sec | **70h** |
| **Sprint 5** | APIs & Dashboards | Frontend/Backend | **58h** |
| **Sprint 6** | **Testes HML & Stress** | **QA/SRE** | **68h** |
| **Sprint 7** | **Go-Live & Prod** | **DevOps/Team** | **44h** |
| **Margem** | **Reserva de Risco (10%)** | **Geral** | **60h** |
| **TOTAL** | **Projeto Completo** |  | **520h** |


> *"O cronograma contempla duas sprints finais dedicadas exclusivamente à Garantia de Qualidade (Sprint 6) e Operação (Sprint 7). Isso mitiga o risco de falhas críticas em produção, dado que o sistema lida com faturamento financeiro e alertas de segurança pública."*