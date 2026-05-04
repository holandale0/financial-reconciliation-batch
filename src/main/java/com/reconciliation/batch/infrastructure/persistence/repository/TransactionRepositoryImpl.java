package com.reconciliation.batch.infrastructure.persistence.repository;

import com.reconciliation.batch.domain.enums.TransactionStatus;
import com.reconciliation.batch.domain.model.Transaction;
import com.reconciliation.batch.domain.repository.TransactionRepository;
import com.reconciliation.batch.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class TransactionRepositoryImpl implements TransactionRepository {

    private final SpringDataTransactionRepository repository;

    public TransactionRepositoryImpl(SpringDataTransactionRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Transaction> findByExternalId(String externalId) {
        return repository.findByExternalId(externalId).map(this::toDomain);
    }

    @Override
    public void save(Transaction transaction) {
        TransactionEntity entity = TransactionEntity.builder()
                .externalId(transaction.getExternalId())
                .amount(transaction.getAmount())
                .status(transaction.getStatus().name())
                .date(transaction.getDate())
                .build();
        repository.save(entity);
    }

    @Override
    public void updateStatus(String id, TransactionStatus status) {
        repository.findById(id).ifPresent(entity -> {
            entity.setStatus(status.name());
            repository.save(entity);
        });
    }

    private Transaction toDomain(TransactionEntity entity) {
        return new Transaction(
                entity.getId(),
                entity.getExternalId(),
                entity.getAmount(),
                TransactionStatus.valueOf(entity.getStatus()),
                entity.getDate()
        );
    }
}
