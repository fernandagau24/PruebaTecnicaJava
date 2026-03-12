package com.pruebatecnica.btgpactual.dto.response;

public record NotificationResult(
        String channel,
        String destination,
        String message,
        boolean sent
) {
}
