package com.pruebatecnica.btgpactual.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    public static final String TYPE_OPENING = "APERTURA";
    public static final String TYPE_CANCELLATION = "CANCELACION";

    private String id;
    private String clientId;
    private String type;
    private String fundId;
    private String fundName;
    private BigDecimal amount;
    private LocalDateTime timestamp;
}
