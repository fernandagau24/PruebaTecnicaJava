package com.pruebatecnica.btgpactual.dto.response;

import java.math.BigDecimal;

public record FundResponse(
        String fundId,
        String name,
        BigDecimal minimumAmount,
        String category
) {
}
