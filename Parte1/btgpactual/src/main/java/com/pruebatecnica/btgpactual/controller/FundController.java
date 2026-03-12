package com.pruebatecnica.btgpactual.controller;

import com.pruebatecnica.btgpactual.dto.response.FundResponse;
import com.pruebatecnica.btgpactual.service.FundService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/funds")
@RequiredArgsConstructor
@Tag(name = "Fondos", description = "Consulta de fondos de inversión disponibles")
@SecurityRequirement(name = "bearerAuth")
public class FundController {

    private final FundService fundService;

    @GetMapping
    @Operation(summary = "Listar fondos disponibles", description = "Retorna los 5 fondos de inversión con su monto mínimo y categoría")
    @ApiResponse(responseCode = "200", description = "Lista de fondos obtenida exitosamente")
    public ResponseEntity<List<FundResponse>> listFunds() {
        return ResponseEntity.ok(fundService.getAllFunds());
    }
}
