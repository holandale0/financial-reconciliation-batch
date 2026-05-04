package com.reconciliation.batch.domain.model;

import com.reconciliation.batch.domain.enums.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Transaction {
    private String id;
    private String externalId;
    private BigDecimal amount;
    private TransactionStatus status;
    private LocalDateTime date;
}
