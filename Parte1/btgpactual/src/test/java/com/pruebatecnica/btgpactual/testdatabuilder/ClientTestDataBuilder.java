package com.pruebatecnica.btgpactual.testdatabuilder;

import com.pruebatecnica.btgpactual.model.Client;

import java.math.BigDecimal;
import java.util.UUID;

public class ClientTestDataBuilder {

    private String id = UUID.randomUUID().toString();
    private String name = "Juan Pérez";
    private String email = "juan@example.com";
    private String phone = "+573001234567";
    private BigDecimal balance = new BigDecimal("500000");
    private String passwordHash = "$2a$10$hashedPassword";
    private String role = "ROLE_CLIENT";

    public ClientTestDataBuilder withId(String id) {
        this.id = id;
        return this;
    }

    public ClientTestDataBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public ClientTestDataBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public ClientTestDataBuilder withPhone(String phone) {
        this.phone = phone;
        return this;
    }

    public ClientTestDataBuilder withBalance(BigDecimal balance) {
        this.balance = balance;
        return this;
    }

    public ClientTestDataBuilder withPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
        return this;
    }

    public ClientTestDataBuilder withRole(String role) {
        this.role = role;
        return this;
    }

    public Client build() {
        return Client.builder()
                .id(id)
                .name(name)
                .email(email)
                .phone(phone)
                .balance(balance)
                .passwordHash(passwordHash)
                .role(role)
                .build();
    }
}
