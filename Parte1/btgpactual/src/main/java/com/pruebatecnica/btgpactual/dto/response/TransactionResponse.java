package com.pruebatecnica.btgpactual.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        String transactionId,
        String type,
        String fundId,
        String fundName,
        BigDecimal amount,
        LocalDateTime timestamp
) {
}
