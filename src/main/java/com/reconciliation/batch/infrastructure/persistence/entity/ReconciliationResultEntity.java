package com.reconciliation.batch.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "reconciliation_results")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconciliationResultEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "transaction_id")
    private String transactionId;

    @Column(name = "external_id")
    private String externalId;

    @Column(name = "amount_internal")
    private BigDecimal amountInternal;

    @Column(name = "amount_external")
    private BigDecimal amountExternal;

    @Column(name = "status_internal")
    private String statusInternal;

    @Column(name = "status_external")
    private String statusExternal;

    @Column(nullable = false)
    private String result;

    @Column
    private String reason;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
