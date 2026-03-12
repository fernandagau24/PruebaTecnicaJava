package com.pruebatecnica.btgpactual.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Client {

    private String id;
    private String name;
    private String email;
    private String phone;
    private BigDecimal balance;
    private String passwordHash;
    private String role;
}
