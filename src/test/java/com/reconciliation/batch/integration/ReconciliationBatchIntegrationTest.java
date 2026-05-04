package com.reconciliation.batch.integration;

import com.reconciliation.batch.domain.enums.TransactionStatus;
import com.reconciliation.batch.domain.gateway.ExternalTransactionGateway;
import com.reconciliation.batch.domain.model.Transaction;
import com.reconciliation.batch.infrastructure.persistence.entity.TransactionEntity;
import com.reconciliation.batch.infrastructure.persistence.repository.SpringDataReconciliationResultRepository;
import com.reconciliation.batch.infrastructure.persistence.repository.SpringDataTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest
@Testcontainers
class ReconciliationBatchIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("reconciliation_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("batch.input-file", () -> "src/test/resources/input/test-transactions.csv");
        registry.add("batch.output-file", () -> "target/test-reconciliation-result.csv");
    }

    @Autowired private JobLauncher jobLauncher;
    @Autowired private Job reconciliationJob;
    @Autowired private SpringDataReconciliationResultRepository resultRepository;
    @Autowired private SpringDataTransactionRepository transactionRepository;

    @MockBean private ExternalTransactionGateway externalGateway;

    @BeforeEach
    void prepararBase() {
        resultRepository.deleteAll();
        transactionRepository.deleteAll();
    }

    @Test
    void deveProcessarTresCenariosDeConciliacao_eFinalizarComStatusCompleted() throws Exception {
        // Given - transações internas no banco
        transactionRepository.saveAll(List.of(
                transactionEntity("EXT-MATCH",  "100.00", "PAID"),  // vai conciliar
                transactionEntity("EXT-DIVERGE", "999.00", "PAID")  // valor diverge do externo
                // EXT-MISSING: sem registro interno → REGISTRO_NAO_ENCONTRADO
        ));

        // Given - respostas do gateway externo (mockado)
        when(externalGateway.findByExternalId("EXT-MATCH"))
                .thenReturn(externalTransaction("EXT-MATCH", "100.00", TransactionStatus.PAID));
        when(externalGateway.findByExternalId("EXT-DIVERGE"))
                .thenReturn(externalTransaction("EXT-DIVERGE", "200.00", TransactionStatus.PAID));
        when(externalGateway.findByExternalId("EXT-MISSING"))
                .thenReturn(externalTransaction("EXT-MISSING", "300.00", TransactionStatus.PAID));

        // When
        Files.createDirectories(Path.of("target"));
        var execution = jobLauncher.run(reconciliationJob,
                new JobParametersBuilder()
                        .addLong("time", System.currentTimeMillis())
                        .toJobParameters());

        // Then - job finalizado com sucesso
        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);

        // Then - 3 resultados persistidos no banco
        var results = resultRepository.findAll();
        assertThat(results).hasSize(3);

        Map<String, String> porExternalId = results.stream()
                .collect(Collectors.toMap(r -> r.getExternalId(), r -> r.getResult()));

        assertThat(porExternalId.get("EXT-MATCH")).isEqualTo("CONCILIADO");
        assertThat(porExternalId.get("EXT-DIVERGE")).isEqualTo("DIVERGENCIA_VALOR");
        assertThat(porExternalId.get("EXT-MISSING")).isEqualTo("REGISTRO_NAO_ENCONTRADO");
    }

    @Test
    void deveGerarArquivoCSV_comCabecalhoEResultados() throws Exception {
        // Given
        transactionRepository.save(transactionEntity("EXT-MATCH", "100.00", "PAID"));

        when(externalGateway.findByExternalId("EXT-MATCH"))
                .thenReturn(externalTransaction("EXT-MATCH", "100.00", TransactionStatus.PAID));
        when(externalGateway.findByExternalId("EXT-DIVERGE"))
                .thenReturn(externalTransaction("EXT-DIVERGE", "200.00", TransactionStatus.PAID));
        when(externalGateway.findByExternalId("EXT-MISSING"))
                .thenReturn(externalTransaction("EXT-MISSING", "300.00", TransactionStatus.PAID));

        Path outputPath = Path.of("target/test-reconciliation-result.csv");
        Files.createDirectories(outputPath.getParent());

        // When
        jobLauncher.run(reconciliationJob,
                new JobParametersBuilder()
                        .addLong("time", System.currentTimeMillis())
                        .toJobParameters());

        // Then
        assertThat(Files.exists(outputPath)).isTrue();

        String content = Files.readString(outputPath);
        assertThat(content).contains("TRANSACTION_ID,EXTERNAL_ID,AMOUNT_INTERNAL");
        assertThat(content).contains("EXT-MATCH");
        assertThat(content).contains("CONCILIADO");
    }

    // --- helpers ---

    private TransactionEntity transactionEntity(String externalId, String amount, String status) {
        return TransactionEntity.builder()
                .id(UUID.randomUUID().toString())
                .externalId(externalId)
                .amount(new BigDecimal(amount))
                .status(status)
                .date(LocalDateTime.now())
                .build();
    }

    private Transaction externalTransaction(String externalId, String amount, TransactionStatus status) {
        return new Transaction(null, externalId, new BigDecimal(amount), status, LocalDateTime.now());
    }
}
