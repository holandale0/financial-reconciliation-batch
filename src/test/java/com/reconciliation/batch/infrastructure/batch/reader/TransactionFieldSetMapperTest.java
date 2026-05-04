package com.reconciliation.batch.infrastructure.batch.reader;

import com.reconciliation.batch.application.dto.TransactionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.item.file.transform.DefaultFieldSet;
import org.springframework.validation.BindException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionFieldSetMapperTest {

    private TransactionFieldSetMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new TransactionFieldSetMapper();
    }

    @Test
    void deveMapearCamposCsvParaTransactionDTO() throws BindException {
        String[] names  = {"id", "amount", "status", "date"};
        String[] values = {"EXT-001", "150.50", "PAID", "2024-01-15"};

        TransactionDTO dto = mapper.mapFieldSet(new DefaultFieldSet(values, names));

        assertThat(dto.externalId()).isEqualTo("EXT-001");
        assertThat(dto.amount()).isEqualByComparingTo(new BigDecimal("150.50"));
        assertThat(dto.status()).isEqualTo("PAID");
    }

    @Test
    void deveMapearValorNegativo() throws BindException {
        String[] names  = {"id", "amount", "status", "date"};
        String[] values = {"EXT-002", "-50.00", "FAILED", "2024-01-16"};

        TransactionDTO dto = mapper.mapFieldSet(new DefaultFieldSet(values, names));

        assertThat(dto.externalId()).isEqualTo("EXT-002");
        assertThat(dto.amount()).isEqualByComparingTo(new BigDecimal("-50.00"));
        assertThat(dto.status()).isEqualTo("FAILED");
    }

    @Test
    void deveMapearValorComVariasCasasDecimais() throws BindException {
        String[] names  = {"id", "amount", "status", "date"};
        String[] values = {"EXT-003", "1000.999", "PENDING", "2024-01-17"};

        TransactionDTO dto = mapper.mapFieldSet(new DefaultFieldSet(values, names));

        assertThat(dto.amount()).isEqualByComparingTo(new BigDecimal("1000.999"));
        assertThat(dto.status()).isEqualTo("PENDING");
    }
}
