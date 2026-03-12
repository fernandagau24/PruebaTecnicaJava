package com.pruebatecnica.btgpactual.controller;

import com.pruebatecnica.btgpactual.dto.request.LoginRequest;
import com.pruebatecnica.btgpactual.dto.request.RegisterRequest;
import com.pruebatecnica.btgpactual.dto.response.LoginResponse;
import com.pruebatecnica.btgpactual.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Registro e inicio de sesión de clientes")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Registrar nuevo cliente", description = "Crea un cliente con saldo inicial de COP $500.000 y retorna un token JWT")
    @ApiResponse(responseCode = "201", description = "Cliente registrado exitosamente")
    @ApiResponse(responseCode = "409", description = "Ya existe un cliente con ese email")
    @ApiResponse(responseCode = "400", description = "Datos de registro inválidos")
    public ResponseEntity<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Autentica al cliente y retorna un token JWT")
    @ApiResponse(responseCode = "200", description = "Login exitoso")
    @ApiResponse(responseCode = "404", description = "Credenciales inválidas")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
