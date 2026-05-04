package com.reconciliation.batch.infrastructure.batch.writer;

import com.reconciliation.batch.domain.model.ReconciliationResult;
import com.reconciliation.batch.domain.repository.ReconciliationResultRepository;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

@Component
public class ReconciliationWriter implements ItemWriter<ReconciliationResult> {

    private final ReconciliationResultRepository repository;

    public ReconciliationWriter(ReconciliationResultRepository repository) {
        this.repository = repository;
    }

    @Override
    public void write(Chunk<? extends ReconciliationResult> chunk) throws Exception {
        chunk.forEach(repository::save);
    }
}
