package com.pruebatecnica.btgpactual.testdatabuilder;

import com.pruebatecnica.btgpactual.model.Fund;

import java.math.BigDecimal;

public class FundTestDataBuilder {

    private String id = "3";
    private String name = "DEUDAPRIVADA";
    private BigDecimal minimumAmount = new BigDecimal("50000");
    private String category = "FIC";

    public FundTestDataBuilder withId(String id) {
        this.id = id;
        return this;
    }

    public FundTestDataBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public FundTestDataBuilder withMinimumAmount(BigDecimal minimumAmount) {
        this.minimumAmount = minimumAmount;
        return this;
    }

    public FundTestDataBuilder withCategory(String category) {
        this.category = category;
        return this;
    }

    public Fund build() {
        return Fund.builder()
                .id(id)
                .name(name)
                .minimumAmount(minimumAmount)
                .category(category)
                .build();
    }
}
