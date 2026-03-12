package com.pruebatecnica.btgpactual.testdatabuilder;

import com.pruebatecnica.btgpactual.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class TransactionTestDataBuilder {

    private String id = UUID.randomUUID().toString();
    private String clientId = "client-001";
    private String type = Transaction.TYPE_OPENING;
    private String fundId = "3";
    private String fundName = "DEUDAPRIVADA";
    private BigDecimal amount = new BigDecimal("50000");
    private LocalDateTime timestamp = LocalDateTime.now();

    public TransactionTestDataBuilder withId(String id) {
        this.id = id;
        return this;
    }

    public TransactionTestDataBuilder withClientId(String clientId) {
        this.clientId = clientId;
        return this;
    }

    public TransactionTestDataBuilder withType(String type) {
        this.type = type;
        return this;
    }

    public TransactionTestDataBuilder withFundId(String fundId) {
        this.fundId = fundId;
        return this;
    }

    public TransactionTestDataBuilder withFundName(String fundName) {
        this.fundName = fundName;
        return this;
    }

    public TransactionTestDataBuilder withAmount(BigDecimal amount) {
        this.amount = amount;
        return this;
    }

    public TransactionTestDataBuilder withTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public Transaction build() {
        return Transaction.builder()
                .id(id)
                .clientId(clientId)
                .type(type)
                .fundId(fundId)
                .fundName(fundName)
                .amount(amount)
                .timestamp(timestamp)
                .build();
    }
}
