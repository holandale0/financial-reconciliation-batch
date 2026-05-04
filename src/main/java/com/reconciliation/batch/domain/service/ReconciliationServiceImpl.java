package com.reconciliation.batch.domain.service;

import com.reconciliation.batch.domain.enums.ReconciliationStatus;
import com.reconciliation.batch.domain.enums.TransactionStatus;
import com.reconciliation.batch.domain.model.ReconciliationResult;
import com.reconciliation.batch.domain.model.Transaction;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class ReconciliationServiceImpl implements ReconciliationService {

    private static final BigDecimal AMOUNT_TOLERANCE = new BigDecimal("0.01");
    private static final long MAX_DATE_DIFF_HOURS = 24;

    @Override
    public ReconciliationResult reconcile(Transaction internal, Transaction external) {
        if (internal == null) {
            return ReconciliationResult.builder()
                    .transactionId(external != null ? external.getId() : null)
                    .externalId(external != null ? external.getExternalId() : null)
                    .amountExternal(external != null ? external.getAmount() : null)
                    .statusExternal(external != null ? external.getStatus() : null)
                    .result(ReconciliationStatus.REGISTRO_NAO_ENCONTRADO)
                    .reason("Transação não encontrada no sistema interno")
                    .date(LocalDateTime.now())
                    .build();
        }

        if (external == null) {
            return ReconciliationResult.builder()
                    .transactionId(internal.getId())
                    .externalId(internal.getExternalId())
                    .amountInternal(internal.getAmount())
                    .statusInternal(internal.getStatus())
                    .result(ReconciliationStatus.TRANSACAO_NAO_ENCONTRADA)
                    .reason("Transação não encontrada no sistema externo")
                    .date(LocalDateTime.now())
                    .build();
        }

        if (internal.getStatus() == TransactionStatus.CANCELLED) {
            return buildResult(internal, external, ReconciliationStatus.CANCELADO,
                    "Transação cancelada no sistema interno");
        }

        BigDecimal diff = internal.getAmount().subtract(external.getAmount()).abs();
        if (diff.compareTo(AMOUNT_TOLERANCE) > 0) {
            return buildResult(internal, external, ReconciliationStatus.DIVERGENCIA_VALOR,
                    "Divergência de valor: interno=" + internal.getAmount() + ", externo=" + external.getAmount());
        }

        if (internal.getDate() != null && external.getDate() != null) {
            long hoursDiff = Math.abs(Duration.between(internal.getDate(), external.getDate()).toHours());
            if (hoursDiff > MAX_DATE_DIFF_HOURS) {
                return buildResult(internal, external, ReconciliationStatus.CONCILIADO_COM_DIVERGENCIA,
                        "Data fora do intervalo esperado: diferença de " + hoursDiff + "h");
            }
        }

        return buildResult(internal, external, ReconciliationStatus.CONCILIADO,
                "Transação conciliada com sucesso");
    }

    private ReconciliationResult buildResult(Transaction internal, Transaction external,
                                              ReconciliationStatus status, String reason) {
        return ReconciliationResult.builder()
                .transactionId(internal.getId())
                .externalId(internal.getExternalId())
                .amountInternal(internal.getAmount())
                .amountExternal(external.getAmount())
                .statusInternal(internal.getStatus())
                .statusExternal(external.getStatus())
                .result(status)
                .reason(reason)
                .date(LocalDateTime.now())
                .build();
    }
}
