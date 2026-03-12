package com.pruebatecnica.btgpactual.controller;

import com.pruebatecnica.btgpactual.dto.request.SubscriptionRequest;
import com.pruebatecnica.btgpactual.dto.response.CancellationResponse;
import com.pruebatecnica.btgpactual.dto.response.SubscriptionResponse;
import com.pruebatecnica.btgpactual.service.SubscriptionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
@Tag(name = "Suscripciones", description = "Gestión de suscripciones a fondos de inversión")
@SecurityRequirement(name = "bearerAuth")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    @Operation(summary = "Suscribirse a un fondo", description = "Apertura de vinculación a un fondo. El monto enviado debe ser >= al monto mínimo del fondo y se descuenta del saldo del cliente")
    @ApiResponse(responseCode = "201", description = "Suscripción creada exitosamente")
    @ApiResponse(responseCode = "400", description = "Monto menor al mínimo del fondo o saldo insuficiente")
    @ApiResponse(responseCode = "409", description = "Ya existe una suscripción activa a este fondo")
    @ApiResponse(responseCode = "404", description = "Cliente o fondo no encontrado")
    public ResponseEntity<SubscriptionResponse> subscribe(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SubscriptionRequest request) {

        SubscriptionResponse response = subscriptionService.subscribe(
                userDetails.getUsername(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{subscriptionId}/cancel")
    @Operation(summary = "Cancelar suscripción", description = "Cancela la vinculación y retorna el monto al saldo del cliente")
    @ApiResponse(responseCode = "200", description = "Suscripción cancelada y saldo devuelto")
    @ApiResponse(responseCode = "404", description = "Suscripción no encontrada o no está activa")
    public ResponseEntity<CancellationResponse> cancel(
            @AuthenticationPrincipal UserDetails userDetails,
            @Parameter(description = "ID de la suscripción a cancelar") @PathVariable String subscriptionId) {

        CancellationResponse response = subscriptionService.cancel(
                userDetails.getUsername(), subscriptionId);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Ver suscripciones activas", description = "Lista todas las suscripciones activas del cliente autenticado")
    @ApiResponse(responseCode = "200", description = "Lista de suscripciones activas")
    public ResponseEntity<List<SubscriptionResponse>> getActiveSubscriptions(
            @AuthenticationPrincipal UserDetails userDetails) {

        List<SubscriptionResponse> subscriptions = subscriptionService.getActiveSubscriptions(
                userDetails.getUsername());

        return ResponseEntity.ok(subscriptions);
    }
}
