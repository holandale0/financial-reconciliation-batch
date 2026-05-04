# 💰 Financial Reconciliation Batch

Sistema de **conciliação financeira em batch** que compara transações internas (banco de dados) com dados de um sistema externo (SOAP), classifica divergências e gera relatórios automáticos.

Desenvolvido com **Java 21**, **Spring Boot 3** e **Spring Batch**, seguindo princípios de **Clean Architecture** e **Hexagonal Architecture**.

---

## 📊 Diagrama de Fluxo

![Diagrama de fluxo](src/main/resources/images/fluxo.png)

---

## 🚀 Sobre o Projeto

O sistema realiza a conciliação ponta a ponta em 7 etapas:

1. **Leitura do CSV** — lê um arquivo com IDs de transações externas via `FlatFileItemReader`
2. **Validação e enriquecimento** — busca a transação interna correspondente no PostgreSQL
3. **Consulta ao sistema externo** — chama um serviço SOAP (`GetTransaction`) para obter os dados externos
4. **Comparação** — confronta valor, status e data entre os dois sistemas
5. **Classificação** — aplica as regras de negócio e define o resultado da conciliação
6. **Persistência** — salva o resultado na tabela `reconciliation_results`
7. **Relatório CSV** — gera um arquivo de saída com todos os resultados da execução

O job é disparado sob demanda via endpoint REST (`POST /batch/run`), sem execução automática na inicialização.

---

## 🧠 Arquitetura

O projeto segue **Clean Architecture + Hexagonal Architecture**, organizando o código em camadas com dependências apontando sempre para o centro (domínio).

```
┌─────────────────────────────────────────────┐
│               entrypoint                    │  ← Controllers REST
├─────────────────────────────────────────────┤
│               application                   │  ← Use Cases, DTOs, Mappers
├─────────────────────────────────────────────┤
│                 domain                      │  ← Modelos, Enums, Serviços, Interfaces
├─────────────────────────────────────────────┤
│              infrastructure                 │  ← Batch, JPA, SOAP, Config
└─────────────────────────────────────────────┘
```

### Camadas

| Camada | Responsabilidade |
|--------|-----------------|
| `entrypoint` | Expõe endpoints REST para acionar o batch |
| `application` | Orquestra casos de uso; contém DTOs e mappers |
| `domain` | Regras de negócio puras, modelos e interfaces de repositório/gateway |
| `infrastructure` | Implementações de persistência (JPA), cliente SOAP, configuração do Spring Batch |
| `shared` | Exceções e utilitários transversais |

---

## 🔄 Fluxo do Batch

```
POST /batch/run
      │
      ▼
 JobLauncher → ReconciliationJob
                     │
                     ▼
             ReconciliationStep
            ┌────────────────────────────────────────┐
            │  Reader      →  Processor  →  Writer   │
            │  (CSV)          (UseCase)    (DB + CSV) │
            └────────────────────────────────────────┘
                  │               │              │
            Lê external_id   Busca no DB    Persiste resultado
                              Consulta SOAP  Gera relatório
                              Reconcilia
```

**Configuração do Step:**
- Chunk size: `100` registros por transação
- Retry: até `3` tentativas por item
- Skip: até `10` erros tolerados (`BusinessException`)

---

## 📋 Regras de Conciliação

| Situação | Resultado |
|----------|-----------|
| Valores iguais e data dentro de 24h | `CONCILIADO` |
| Valores iguais mas data com diferença > 24h | `CONCILIADO_COM_DIVERGENCIA` |
| Transação interna com status `CANCELLED` | `CANCELADO` |
| Diferença de valor superior a R$ 0,01 | `DIVERGENCIA_VALOR` |
| Transação não encontrada no sistema externo (SOAP) | `TRANSACAO_NAO_ENCONTRADA` |
| Transação não encontrada no banco interno | `REGISTRO_NAO_ENCONTRADO` |

---

## 📂 Formato dos Arquivos

### CSV de Entrada (`input/transactions.csv`)

```csv
id,amount,status,date
EXT-0001,100.00,PAID,2025-01-15
EXT-0002,250.00,PAID,2025-01-15
```

| Campo | Descrição |
|-------|-----------|
| `id` | Identificador externo da transação |
| `amount` | Valor da transação |
| `status` | Status no sistema de origem |
| `date` | Data da transação |

### CSV de Saída (`output/reconciliation-result.csv`)

```csv
TRANSACTION_ID,EXTERNAL_ID,AMOUNT_INTERNAL,AMOUNT_EXTERNAL,STATUS_INTERNAL,STATUS_EXTERNAL,RESULT,REASON,DATE
abc-123,EXT-0001,100.00,100.00,PAID,PAID,CONCILIADO,Transação conciliada com sucesso,2025-01-15T10:00:00
```

---

## 🧰 Tecnologias

| Tecnologia | Versão | Uso |
|------------|--------|-----|
| Java | 21 | Linguagem principal |
| Spring Boot | 3.3.5 | Framework base |
| Spring Batch | 5.x | Processamento em lote |
| Spring Data JPA | 3.x | Persistência |
| Spring Web Services | 4.x | Cliente SOAP |
| PostgreSQL | 16 | Banco de dados |
| Flyway | 10.x | Migrations de banco |
| JAXB (Jakarta) | 4.x | Marshalling SOAP |
| OpenCSV | 5.9 | Leitura de CSV |
| Lombok | — | Redução de boilerplate |
| JUnit 5 + Mockito | — | Testes unitários |
| Testcontainers | — | Testes de integração |
| Docker | — | Infraestrutura local |

---

## 🧩 Design Patterns

| Pattern | Onde é aplicado |
|---------|----------------|
| **Clean Architecture** | Separação total entre domínio e infraestrutura |
| **Hexagonal (Ports & Adapters)** | `ExternalTransactionGateway` (porta) → `SoapClient` / `MockGateway` (adapters) |
| **Repository** | `TransactionRepository`, `ReconciliationResultRepository` |
| **Template Method** | `ItemReader`, `ItemProcessor`, `ItemWriter` do Spring Batch |
| **Builder** | `ReconciliationResult.builder()` via Lombok |
| **Composite** | `CompositeItemWriter` (grava no banco + gera CSV simultaneamente) |
| **Strategy** | Perfis Spring (`local` vs produção) trocam a implementação do gateway SOAP |

---

## 📁 Estrutura do Projeto

```
src/main/java/com/reconciliation/batch/
├── entrypoint/
│   └── controller/
│       └── BatchController.java           # POST /batch/run
├── application/
│   ├── dto/TransactionDTO.java
│   ├── mapper/TransactionMapper.java
│   └── usecase/ProcessReconciliationUseCase.java
├── domain/
│   ├── enums/
│   │   ├── TransactionStatus.java
│   │   └── ReconciliationStatus.java
│   ├── model/
│   │   ├── Transaction.java
│   │   └── ReconciliationResult.java
│   ├── gateway/ExternalTransactionGateway.java
│   ├── repository/
│   │   ├── TransactionRepository.java
│   │   └── ReconciliationResultRepository.java
│   └── service/
│       ├── ReconciliationService.java
│       └── ReconciliationServiceImpl.java
├── infrastructure/
│   ├── batch/
│   │   ├── config/BatchConfig.java        # Job, Step, retry, skip
│   │   ├── reader/
│   │   │   ├── TransactionCsvReader.java
│   │   │   └── TransactionFieldSetMapper.java
│   │   ├── processor/TransactionProcessor.java
│   │   └── writer/ReconciliationWriter.java
│   ├── persistence/
│   │   ├── entity/
│   │   │   ├── TransactionEntity.java
│   │   │   └── ReconciliationResultEntity.java
│   │   └── repository/
│   │       ├── SpringDataTransactionRepository.java
│   │       ├── TransactionRepositoryImpl.java
│   │       ├── SpringDataReconciliationResultRepository.java
│   │       └── ReconciliationResultRepositoryImpl.java
│   └── soap/
│       ├── client/
│       │   ├── ExternalTransactionSoapClient.java  # profile: !local
│       │   └── MockExternalTransactionGateway.java # profile: local
│       ├── config/SoapClientConfig.java
│       └── dto/
│           ├── GetTransactionRequest.java
│           └── GetTransactionResponse.java
└── shared/
    ├── exception/BusinessException.java
    └── util/CsvDataGenerator.java

src/main/resources/
├── application.yml
├── application-local.yml
├── db/migration/V1__create_tables.sql
└── wsdl/transaction-service.wsdl
```

---

## ⚙️ Setup

### Pré-requisitos

- Java 21
- Maven 3.8+
- Docker Desktop

### Variáveis de ambiente

| Variável | Padrão | Descrição |
|----------|--------|-----------|
| `DB_URL` | `jdbc:postgresql://localhost:5432/reconciliation` | URL do banco |
| `DB_USERNAME` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | `postgres` | Senha do banco |
| `SOAP_ENDPOINT_URL` | `http://localhost:8081/ws/transactions` | URL do serviço SOAP externo |
| `BATCH_INPUT_FILE` | `input/transactions.csv` | Arquivo CSV de entrada |
| `BATCH_OUTPUT_FILE` | `output/reconciliation-result.csv` | Arquivo CSV de saída |

### Subir infraestrutura

```bash
docker compose up -d
```

---

## ▶️ Executar Localmente

### 1. Gerar dados de teste

```bash
mvn compile exec:java \
  -Dexec.mainClass="com.reconciliation.batch.shared.util.CsvDataGenerator" \
  -Dexec.args="10"
```

Gera `input/transactions.csv` e `data-seed.sql` com 10 registros distribuídos em 3 cenários de conciliação.

### 2. Popular o banco

```bash
docker exec -i reconciliation-db \
  psql -U postgres -d reconciliation -f - < data-seed.sql
```

### 3. Iniciar a aplicação (profile local — sem SOAP real)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

O profile `local` substitui o cliente SOAP por um mock que retorna `R$ 100,00 / PAID` para qualquer transação.

### 4. Disparar o batch

```bash
curl -X POST http://localhost:8080/batch/run
```

Resposta esperada:
```
Batch executado com status: COMPLETED
```

### 5. Verificar resultados

```bash
# Relatório CSV
cat output/reconciliation-result.csv

# Tabela no banco
docker exec -it reconciliation-db \
  psql -U postgres -d reconciliation \
  -c "SELECT external_id, result, reason FROM reconciliation_results ORDER BY external_id;"
```

---

## 📡 Endpoints

| Método | URL | Descrição |
|--------|-----|-----------|
| `POST` | `/batch/run` | Inicia o job de conciliação com parâmetro de tempo único |

**Resposta de sucesso:**
```
HTTP 200
Batch executado com status: COMPLETED
```

**Resposta de erro:**
```
HTTP 500
Erro ao iniciar batch: <mensagem>
```

---

## 🧪 Testes

### Unitários — sem Docker, execução rápida

```bash
mvn test -Dtest="ReconciliationServiceImplTest,\
ProcessReconciliationUseCaseTest,\
TransactionFieldSetMapperTest,\
ExternalTransactionSoapClientTest"
```

| Classe de teste | Cenários cobertos |
|----------------|-------------------|
| `ReconciliationServiceImplTest` | 7 testes — um por regra de conciliação |
| `ProcessReconciliationUseCaseTest` | Orquestração do caso de uso com mocks |
| `TransactionFieldSetMapperTest` | Mapeamento de campos CSV |
| `ExternalTransactionSoapClientTest` | Chamada SOAP e tratamento de erros |

### Integração — requer Docker (Testcontainers)

```bash
mvn test -Dtest="ReconciliationBatchIntegrationTest,\
FinancialReconciliationBatchApplicationTests"
```

| Classe de teste | Cenários cobertos |
|----------------|-------------------|
| `ReconciliationBatchIntegrationTest` | Job completo com PostgreSQL real: verifica status COMPLETED, resultados no banco e geração do CSV |
| `FinancialReconciliationBatchApplicationTests` | Context load — verifica que todos os beans sobem corretamente |

### Todos os testes

```bash
mvn test
```

---

## ✅ Checklist

- [x] Leitura de CSV via Spring Batch
- [x] Persistência com Spring Data JPA + PostgreSQL
- [x] Migrations com Flyway
- [x] Cliente SOAP com Spring-WS e JAXB
- [x] Regras de conciliação (6 cenários)
- [x] Gravação de resultados no banco
- [x] Geração de relatório CSV de saída
- [x] Retry (3x) e Skip (10 erros) configurados no Step
- [x] Profile `local` com mock SOAP para testes sem infraestrutura externa
- [x] Testes unitários (JUnit 5 + Mockito)
- [x] Testes de integração (Testcontainers)
- [x] Docker Compose para infraestrutura local
- [x] Gerador de dados de teste (`CsvDataGenerator`)
- [ ] Autenticação no endpoint REST
- [ ] Observabilidade (Micrometer + Actuator)
- [ ] Notificação por e-mail ao fim do job
- [ ] Dashboard de monitoramento dos jobs (Spring Batch Admin)

---

## 🚀 Roadmap

- **Segurança** — autenticação JWT no endpoint `/batch/run`
- **Observabilidade** — métricas com Micrometer, traces com OpenTelemetry
- **Notificações** — envio de e-mail ou webhook ao fim de cada execução
- **Agendamento** — execução automática via cron (`@Scheduled`)
- **Multi-fonte** — suporte a múltiplos arquivos CSV em paralelo
- **UI** — painel de acompanhamento dos jobs e resultados

---

## 💡 Objetivo

Projeto de portfólio demonstrando o uso de **Spring Batch** em um cenário realista de conciliação financeira, com boas práticas de arquitetura (**Clean/Hexagonal**), integração com serviços **SOAP**, persistência com **JPA + Flyway**, e cobertura completa de testes unitários e de integração com **Testcontainers**.
