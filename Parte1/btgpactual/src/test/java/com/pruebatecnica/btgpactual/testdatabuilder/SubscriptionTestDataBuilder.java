package com.pruebatecnica.btgpactual.testdatabuilder;

import com.pruebatecnica.btgpactual.model.Subscription;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class SubscriptionTestDataBuilder {

    private String id = UUID.randomUUID().toString();
    private String clientId = "client-001";
    private String fundId = "3";
    private String fundName = "DEUDAPRIVADA";
    private String status = Subscription.STATUS_ACTIVE;
    private BigDecimal amount = new BigDecimal("50000");
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    public SubscriptionTestDataBuilder withId(String id) {
        this.id = id;
        return this;
    }

    public SubscriptionTestDataBuilder withClientId(String clientId) {
        this.clientId = clientId;
        return this;
    }

    public SubscriptionTestDataBuilder withFundId(String fundId) {
        this.fundId = fundId;
        return this;
    }

    public SubscriptionTestDataBuilder withFundName(String fundName) {
        this.fundName = fundName;
        return this;
    }

    public SubscriptionTestDataBuilder withStatus(String status) {
        this.status = status;
        return this;
    }

    public SubscriptionTestDataBuilder withAmount(BigDecimal amount) {
        this.amount = amount;
        return this;
    }

    public SubscriptionTestDataBuilder withCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public SubscriptionTestDataBuilder withUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Subscription build() {
        return Subscription.builder()
                .id(id)
                .clientId(clientId)
                .fundId(fundId)
                .fundName(fundName)
                .status(status)
                .amount(amount)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();
    }
}
