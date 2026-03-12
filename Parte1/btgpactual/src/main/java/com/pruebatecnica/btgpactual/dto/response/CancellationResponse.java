package com.pruebatecnica.btgpactual.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CancellationResponse(
        String subscriptionId,
        String fundName,
        String status,
        BigDecimal returnedAmount,
        BigDecimal newBalance,
        LocalDateTime cancelledAt
) {
}
