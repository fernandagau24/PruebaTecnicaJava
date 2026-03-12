package com.pruebatecnica.btgpactual.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RegisterRequest(

        @NotBlank(message = "El nombre es obligatorio")
        String name,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email debe tener un formato válido")
        String email,

        @NotBlank(message = "El teléfono es obligatorio")
        String phone,

        @NotBlank(message = "La contraseña es obligatoria")
        String password,

        @NotBlank(message = "La preferencia de notificación es obligatoria")
        @Pattern(regexp = "EMAIL|SMS", message = "La preferencia debe ser EMAIL o SMS")
        String notificationPreference
) {
}
