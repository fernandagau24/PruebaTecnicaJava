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
public class Subscription {

    public static final String STATUS_ACTIVE = "ACTIVA";
    public static final String STATUS_CANCELLED = "CANCELADA";

    private String id;
    private String clientId;
    private String fundId;
    private String fundName;
    private String status;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
