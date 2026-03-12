package com.pruebatecnica.btgpactual.dto.response;

public record LoginResponse(
        String token,
        String clientId,
        String name,
        String role
) {
}
