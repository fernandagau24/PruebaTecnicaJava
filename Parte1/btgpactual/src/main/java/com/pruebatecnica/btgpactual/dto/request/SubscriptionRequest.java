package com.pruebatecnica.btgpactual.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record SubscriptionRequest(

        @NotBlank(message = "El ID del fondo es obligatorio")
        String fundId,

        @NotNull(message = "El monto de vinculación es obligatorio")
        @Positive(message = "El monto debe ser mayor a cero")
        BigDecimal amount,

        @NotBlank(message = "La preferencia de notificación es obligatoria")
        @Pattern(regexp = "EMAIL|SMS", message = "La preferencia debe ser EMAIL o SMS")
        String notificationPreference
) {
}
