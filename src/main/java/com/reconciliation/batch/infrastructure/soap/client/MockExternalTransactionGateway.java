package com.reconciliation.batch.infrastructure.soap.client;

import com.reconciliation.batch.domain.enums.TransactionStatus;
import com.reconciliation.batch.domain.gateway.ExternalTransactionGateway;
import com.reconciliation.batch.domain.model.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Substituto do cliente SOAP real para testes locais (profile "local").
 * Retorna sempre R$ 100,00 / PAID — divergências surgem quando o banco
 * contém valores diferentes para o mesmo externalId.
 */
@Component
@Profile("local")
public class MockExternalTransactionGateway implements ExternalTransactionGateway {

    private static final BigDecimal FIXED_AMOUNT = new BigDecimal("100.00");

    @Override
    public Transaction findByExternalId(String externalId) {
        return new Transaction(
                null,
                externalId,
                FIXED_AMOUNT,
                TransactionStatus.PAID,
                LocalDateTime.now()
        );
    }
}
