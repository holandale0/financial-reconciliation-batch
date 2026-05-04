package com.reconciliation.batch.infrastructure.soap.config;

import com.reconciliation.batch.infrastructure.soap.dto.GetTransactionRequest;
import com.reconciliation.batch.infrastructure.soap.dto.GetTransactionResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.client.core.WebServiceTemplate;

@Configuration
public class SoapClientConfig {

    @Bean
    public Jaxb2Marshaller transactionMarshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setClassesToBeBound(
                GetTransactionRequest.class,
                GetTransactionResponse.class
        );
        return marshaller;
    }

    @Bean
    public WebServiceTemplate webServiceTemplate(Jaxb2Marshaller transactionMarshaller) {
        WebServiceTemplate template = new WebServiceTemplate();
        template.setMarshaller(transactionMarshaller);
        template.setUnmarshaller(transactionMarshaller);
        return template;
    }
}
