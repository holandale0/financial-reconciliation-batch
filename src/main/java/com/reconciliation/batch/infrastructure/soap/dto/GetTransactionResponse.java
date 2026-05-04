package com.reconciliation.batch.infrastructure.soap.dto;

import jakarta.xml.bind.annotation.*;

import javax.xml.datatype.XMLGregorianCalendar;
import java.math.BigDecimal;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "GetTransactionResponse")
public class GetTransactionResponse {

    @XmlElement(required = true)
    private String transactionId;

    @XmlElement(required = true)
    private BigDecimal amount;

    @XmlElement(required = true)
    private String status;

    @XmlSchemaType(name = "dateTime")
    private XMLGregorianCalendar date;

    @XmlElement(required = true)
    private String currency;

    private String description;

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public XMLGregorianCalendar getDate() { return date; }
    public void setDate(XMLGregorianCalendar date) { this.date = date; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
