package com.reconciliation.batch.application.dto;

import java.math.BigDecimal;

public record TransactionDTO(
    String externalId,
    BigDecimal amount,
    String status
) {}