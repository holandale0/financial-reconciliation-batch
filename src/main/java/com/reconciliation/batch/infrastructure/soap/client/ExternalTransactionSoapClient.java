package com.reconciliation.batch.infrastructure.soap.client;

import com.reconciliation.batch.domain.enums.TransactionStatus;
import com.reconciliation.batch.domain.gateway.ExternalTransactionGateway;
import com.reconciliation.batch.domain.model.Transaction;
import com.reconciliation.batch.infrastructure.soap.dto.GetTransactionRequest;
import com.reconciliation.batch.infrastructure.soap.dto.GetTransactionResponse;
import com.reconciliation.batch.shared.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.ws.client.WebServiceClientException;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.SoapMessage;
import org.springframework.ws.soap.client.SoapFaultClientException;

import java.time.LocalDateTime;

@Component
@Profile("!local")
public class ExternalTransactionSoapClient implements ExternalTransactionGateway {

    private static final String SOAP_ACTION =
            "http://external.service.com/transactions/GetTransaction";

    private final WebServiceTemplate webServiceTemplate;

    @Value("${soap.endpoint.url}")
    private String endpointUrl;

    public ExternalTransactionSoapClient(WebServiceTemplate webServiceTemplate) {
        this.webServiceTemplate = webServiceTemplate;
    }

    @Override
    public Transaction findByExternalId(String externalId) {
        GetTransactionRequest request = new GetTransactionRequest();
        request.setTransactionId(externalId);

        try {
            GetTransactionResponse response = (GetTransactionResponse) webServiceTemplate
                    .marshalSendAndReceive(
                            endpointUrl,
                            request,
                            message -> ((SoapMessage) message).setSoapAction(SOAP_ACTION)
                    );
            return toTransaction(response);
        } catch (SoapFaultClientException e) {
            throw new BusinessException("Serviço externo retornou fault: " + e.getFaultStringOrReason());
        } catch (WebServiceClientException e) {
            throw new BusinessException("Erro de comunicação com serviço externo: " + e.getMessage());
        }
    }

    private Transaction toTransaction(GetTransactionResponse response) {
        LocalDateTime date = null;
        if (response.getDate() != null) {
            date = response.getDate()
                    .toGregorianCalendar()
                    .toZonedDateTime()
                    .toLocalDateTime();
        }
        return new Transaction(
                null,
                response.getTransactionId(),
                response.getAmount(),
                TransactionStatus.valueOf(response.getStatus()),
                date
        );
    }
}
