package com.reconciliation.batch.domain.service;

import com.reconciliation.batch.domain.enums.ReconciliationStatus;
import com.reconciliation.batch.domain.enums.TransactionStatus;
import com.reconciliation.batch.domain.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ReconciliationServiceImplTest {

    private ReconciliationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ReconciliationServiceImpl();
    }

    @Test
    void deveRetornarConciliado_quandoValoresEDatasCompativeis() {
        var now = LocalDateTime.now();
        var internal = transaction("1", "100.00", TransactionStatus.PAID, now);
        var external = transaction("2", "100.00", TransactionStatus.PAID, now);

        var result = service.reconcile(internal, external);

        assertThat(result.getResult()).isEqualTo(ReconciliationStatus.CONCILIADO);
        assertThat(result.getAmountInternal()).isEqualByComparingTo("100.00");
        assertThat(result.getAmountExternal()).isEqualByComparingTo("100.00");
        assertThat(result.getTransactionId()).isEqualTo("1");
    }

    @Test
    void deveRetornarConciliado_quandoDivergenciaDeValorDentroTolerancia() {
        var now = LocalDateTime.now();
        var internal = transaction("1", "100.00", TransactionStatus.PAID, now);
        var external = transaction("2", "100.005", TransactionStatus.PAID, now);

        var result = service.reconcile(internal, external);

        assertThat(result.getResult()).isEqualTo(ReconciliationStatus.CONCILIADO);
    }

    @Test
    void deveRetornarDivergenciaValor_quandoValoresDiferemAcimaDaTolerancia() {
        var now = LocalDateTime.now();
        var internal = transaction("1", "100.00", TransactionStatus.PAID, now);
        var external = transaction("2", "150.00", TransactionStatus.PAID, now);

        var result = service.reconcile(internal, external);

        assertThat(result.getResult()).isEqualTo(ReconciliationStatus.DIVERGENCIA_VALOR);
        assertThat(result.getReason()).contains("100.00").contains("150.00");
    }

    @Test
    void deveRetornarCancelado_quandoTransacaoInternaEstaCancelada() {
        var now = LocalDateTime.now();
        var internal = transaction("1", "100.00", TransactionStatus.CANCELLED, now);
        var external = transaction("2", "100.00", TransactionStatus.PAID, now);

        var result = service.reconcile(internal, external);

        assertThat(result.getResult()).isEqualTo(ReconciliationStatus.CANCELADO);
        assertThat(result.getStatusInternal()).isEqualTo(TransactionStatus.CANCELLED);
    }

    @Test
    void deveRetornarConciliadoComDivergencia_quandoDataForaDoIntervaloPermitido() {
        var internal = transaction("1", "100.00", TransactionStatus.PAID, LocalDateTime.now().minusDays(3));
        var external = transaction("2", "100.00", TransactionStatus.PAID, LocalDateTime.now());

        var result = service.reconcile(internal, external);

        assertThat(result.getResult()).isEqualTo(ReconciliationStatus.CONCILIADO_COM_DIVERGENCIA);
        assertThat(result.getReason()).contains("h");
    }

    @Test
    void deveRetornarRegistroNaoEncontrado_quandoTransacaoInternaNull() {
        var external = transaction("2", "100.00", TransactionStatus.PAID, LocalDateTime.now());

        var result = service.reconcile(null, external);

        assertThat(result.getResult()).isEqualTo(ReconciliationStatus.REGISTRO_NAO_ENCONTRADO);
        assertThat(result.getAmountExternal()).isEqualByComparingTo("100.00");
        assertThat(result.getAmountInternal()).isNull();
    }

    @Test
    void deveRetornarTransacaoNaoEncontrada_quandoTransacaoExternaNull() {
        var internal = transaction("1", "100.00", TransactionStatus.PAID, LocalDateTime.now());

        var result = service.reconcile(internal, null);

        assertThat(result.getResult()).isEqualTo(ReconciliationStatus.TRANSACAO_NAO_ENCONTRADA);
        assertThat(result.getAmountInternal()).isEqualByComparingTo("100.00");
        assertThat(result.getAmountExternal()).isNull();
    }

    private Transaction transaction(String id, String amount, TransactionStatus status, LocalDateTime date) {
        return new Transaction(id, "EXT-" + id, new BigDecimal(amount), status, date);
    }
}
