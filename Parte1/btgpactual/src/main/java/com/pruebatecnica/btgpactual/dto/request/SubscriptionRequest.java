package com.pruebatecnica.btgpactual.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SubscriptionRequest(

        @NotBlank(message = "El ID del fondo es obligatorio")
        String fundId,

        @NotBlank(message = "La preferencia de notificación es obligatoria")
        @Pattern(regexp = "EMAIL|SMS", message = "La preferencia debe ser EMAIL o SMS")
        String notificationPreference
) {
}
