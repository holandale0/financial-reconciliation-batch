package com.reconciliation.batch.domain.model;

import com.reconciliation.batch.domain.enums.ReconciliationStatus;
import com.reconciliation.batch.domain.enums.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconciliationResult {
    private String transactionId;
    private String externalId;
    private BigDecimal amountInternal;
    private BigDecimal amountExternal;
    private TransactionStatus statusInternal;
    private TransactionStatus statusExternal;
    private ReconciliationStatus result;
    private String reason;
    private LocalDateTime date;
}
