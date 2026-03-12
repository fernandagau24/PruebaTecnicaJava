package com.pruebatecnica.btgpactual.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SubscriptionResponse(
        String subscriptionId,
        String fundId,
        String fundName,
        String status,
        BigDecimal amount,
        LocalDateTime createdAt,
        NotificationResult notification
) {
}
