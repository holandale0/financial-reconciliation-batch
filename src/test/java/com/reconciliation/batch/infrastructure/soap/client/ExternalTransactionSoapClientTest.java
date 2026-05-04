package com.reconciliation.batch.infrastructure.soap.client;

import com.reconciliation.batch.domain.enums.TransactionStatus;
import com.reconciliation.batch.infrastructure.soap.dto.GetTransactionResponse;
import com.reconciliation.batch.shared.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ws.client.WebServiceIOException;
import org.springframework.ws.client.core.WebServiceTemplate;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExternalTransactionSoapClientTest {

    @Mock
    private WebServiceTemplate webServiceTemplate;

    @InjectMocks
    private ExternalTransactionSoapClient client;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(client, "endpointUrl", "http://test/ws");
    }

    @Test
    void deveRetornarTransacao_quandoSOAPRespondeComSucesso() {
        var response = buildResponse("EXT-001", "100.00", "PAID");

        when(webServiceTemplate.marshalSendAndReceive(anyString(), any(), any()))
                .thenReturn(response);

        var transaction = client.findByExternalId("EXT-001");

        assertThat(transaction.getExternalId()).isEqualTo("EXT-001");
        assertThat(transaction.getAmount()).isEqualByComparingTo("100.00");
        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.PAID);
        assertThat(transaction.getId()).isNull();
    }

    @Test
    void deveLancarBusinessException_quandoOcorreErroDeTransporte() {
        when(webServiceTemplate.marshalSendAndReceive(anyString(), any(), any()))
                .thenThrow(new WebServiceIOException("Connection refused"));

        assertThatThrownBy(() -> client.findByExternalId("EXT-001"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Erro de comunicação");
    }

    @Test
    void deveDefinirDateNull_quandoRespostaNaoContemData() {
        var response = buildResponse("EXT-001", "50.00", "PENDING");
        response.setDate(null);

        when(webServiceTemplate.marshalSendAndReceive(anyString(), any(), any()))
                .thenReturn(response);

        var transaction = client.findByExternalId("EXT-001");

        assertThat(transaction.getDate()).isNull();
        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.PENDING);
    }

    private GetTransactionResponse buildResponse(String id, String amount, String status) {
        var response = new GetTransactionResponse();
        response.setTransactionId(id);
        response.setAmount(new BigDecimal(amount));
        response.setStatus(status);
        response.setCurrency("BRL");
        return response;
    }
}
