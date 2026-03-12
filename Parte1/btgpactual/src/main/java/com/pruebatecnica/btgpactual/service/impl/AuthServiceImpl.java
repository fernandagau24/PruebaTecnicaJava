package com.pruebatecnica.btgpactual.service.impl;

import com.pruebatecnica.btgpactual.dto.request.LoginRequest;
import com.pruebatecnica.btgpactual.dto.request.RegisterRequest;
import com.pruebatecnica.btgpactual.dto.response.LoginResponse;
import com.pruebatecnica.btgpactual.exception.DuplicateSubscriptionException;
import com.pruebatecnica.btgpactual.exception.ResourceNotFoundException;
import com.pruebatecnica.btgpactual.model.Client;
import com.pruebatecnica.btgpactual.repository.ClientRepository;
import com.pruebatecnica.btgpactual.security.JwtTokenProvider;
import com.pruebatecnica.btgpactual.service.AuthService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final BigDecimal INITIAL_BALANCE = new BigDecimal("500000");
    private static final String ROLE_CLIENT = "ROLE_CLIENT";

    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public LoginResponse register(RegisterRequest request) {
        clientRepository.findByEmail(request.email())
                .ifPresent(existing -> {
                    throw new DuplicateSubscriptionException("Ya existe un cliente con el email " + request.email());
                });

        Client client = Client.builder()
                .id(UUID.randomUUID().toString())
                .name(request.name())
                .email(request.email())
                .phone(request.phone())
                .balance(INITIAL_BALANCE)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(ROLE_CLIENT)
                .build();

        clientRepository.save(client);

        String token = jwtTokenProvider.generateToken(client.getId(), client.getRole());

        return new LoginResponse(token, client.getId(), client.getName(), client.getRole());
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Client client = clientRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("Credenciales inválidas"));

        if (!passwordEncoder.matches(request.password(), client.getPasswordHash())) {
            throw new ResourceNotFoundException("Credenciales inválidas");
        }

        String token = jwtTokenProvider.generateToken(client.getId(), client.getRole());

        return new LoginResponse(token, client.getId(), client.getName(), client.getRole());
    }
}
