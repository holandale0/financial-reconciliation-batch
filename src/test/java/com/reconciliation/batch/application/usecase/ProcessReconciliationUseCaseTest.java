package com.reconciliation.batch.application.usecase;

import com.reconciliation.batch.domain.enums.ReconciliationStatus;
import com.reconciliation.batch.domain.enums.TransactionStatus;
import com.reconciliation.batch.domain.gateway.ExternalTransactionGateway;
import com.reconciliation.batch.domain.model.ReconciliationResult;
import com.reconciliation.batch.domain.model.Transaction;
import com.reconciliation.batch.domain.repository.TransactionRepository;
import com.reconciliation.batch.domain.service.ReconciliationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessReconciliationUseCaseTest {

    @Mock private TransactionRepository repository;
    @Mock private ReconciliationService service;
    @Mock private ExternalTransactionGateway externalGateway;

    @InjectMocks
    private ProcessReconciliationUseCase useCase;

    @Test
    void deveRetornarConciliado_quandoAmbasTransacoesEncontradas() {
        var externalId = "EXT-001";
        var internal = new Transaction("1", externalId, BigDecimal.TEN, TransactionStatus.PAID, LocalDateTime.now());
        var external = new Transaction(null, externalId, BigDecimal.TEN, TransactionStatus.PAID, LocalDateTime.now());
        var expected = ReconciliationResult.builder().result(ReconciliationStatus.CONCILIADO).build();

        when(repository.findByExternalId(externalId)).thenReturn(Optional.of(internal));
        when(externalGateway.findByExternalId(externalId)).thenReturn(external);
        when(service.reconcile(internal, external)).thenReturn(expected);

        var result = useCase.execute(externalId);

        assertThat(result).isEqualTo(expected);
        verify(service).reconcile(internal, external);
    }

    @Test
    void devePassarNullComoInterno_quandoTransacaoNaoExisteNoBanco() {
        var externalId = "EXT-999";
        var external = new Transaction(null, externalId, BigDecimal.TEN, TransactionStatus.PAID, LocalDateTime.now());
        var expected = ReconciliationResult.builder().result(ReconciliationStatus.REGISTRO_NAO_ENCONTRADO).build();

        when(repository.findByExternalId(externalId)).thenReturn(Optional.empty());
        when(externalGateway.findByExternalId(externalId)).thenReturn(external);
        when(service.reconcile(null, external)).thenReturn(expected);

        var result = useCase.execute(externalId);

        assertThat(result.getResult()).isEqualTo(ReconciliationStatus.REGISTRO_NAO_ENCONTRADO);
        verify(service).reconcile(null, external);
    }

    @Test
    void deveConsultarRepositorioEGateway_emCadaExecucao() {
        var externalId = "EXT-001";

        when(repository.findByExternalId(externalId)).thenReturn(Optional.empty());
        when(externalGateway.findByExternalId(externalId)).thenReturn(null);
        when(service.reconcile(null, null)).thenReturn(
                ReconciliationResult.builder().result(ReconciliationStatus.REGISTRO_NAO_ENCONTRADO).build());

        useCase.execute(externalId);

        verify(repository, times(1)).findByExternalId(externalId);
        verify(externalGateway, times(1)).findByExternalId(externalId);
    }
}
