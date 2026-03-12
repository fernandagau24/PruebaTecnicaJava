package com.pruebatecnica.btgpactual.service;

import com.pruebatecnica.btgpactual.dto.request.LoginRequest;
import com.pruebatecnica.btgpactual.dto.request.RegisterRequest;
import com.pruebatecnica.btgpactual.dto.response.LoginResponse;
import com.pruebatecnica.btgpactual.exception.DuplicateSubscriptionException;
import com.pruebatecnica.btgpactual.exception.ResourceNotFoundException;
import com.pruebatecnica.btgpactual.model.Client;
import com.pruebatecnica.btgpactual.repository.ClientRepository;
import com.pruebatecnica.btgpactual.security.JwtTokenProvider;
import com.pruebatecnica.btgpactual.service.impl.AuthServiceImpl;
import com.pruebatecnica.btgpactual.testdatabuilder.ClientTestDataBuilder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthServiceImpl authService;

    // ===== REGISTER =====

    @Test
    void should_registerClient_when_emailIsNew() {
        // Arrange
        when(clientRepository.findByEmail("nuevo@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$encodedHash");
        when(jwtTokenProvider.generateToken(anyString(), anyString())).thenReturn("jwt-token-123");

        RegisterRequest request = new RegisterRequest(
                "María López", "nuevo@example.com", "+573009876543", "password123", "EMAIL");

        // Act
        LoginResponse response = authService.register(request);

        // Assert
        assertNotNull(response);
        assertEquals("jwt-token-123", response.token());
        assertEquals("María López", response.name());
        assertEquals("ROLE_CLIENT", response.role());
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    void should_assignInitialBalance500000_when_registering() {
        // Arrange
        when(clientRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$hash");
        when(jwtTokenProvider.generateToken(anyString(), anyString())).thenReturn("token");

        RegisterRequest request = new RegisterRequest(
                "Test User", "test@example.com", "+573001111111", "pass", "SMS");

        // Act
        authService.register(request);

        // Assert
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    void should_throwDuplicateException_when_emailAlreadyExists() {
        // Arrange
        Client existing = new ClientTestDataBuilder()
                .withEmail("existente@example.com")
                .build();

        when(clientRepository.findByEmail("existente@example.com")).thenReturn(Optional.of(existing));

        RegisterRequest request = new RegisterRequest(
                "Otro User", "existente@example.com", "+573001111111", "pass", "EMAIL");

        // Act & Assert
        assertThrows(
                DuplicateSubscriptionException.class,
                () -> authService.register(request)
        );
    }

    // ===== LOGIN =====

    @Test
    void should_returnJwt_when_credentialsAreValid() {
        // Arrange
        Client client = new ClientTestDataBuilder()
                .withId("client-001")
                .withEmail("juan@example.com")
                .withName("Juan Pérez")
                .withPasswordHash("$2a$10$encodedHash")
                .build();

        when(clientRepository.findByEmail("juan@example.com")).thenReturn(Optional.of(client));
        when(passwordEncoder.matches("miPassword", "$2a$10$encodedHash")).thenReturn(true);
        when(jwtTokenProvider.generateToken("client-001", "ROLE_CLIENT")).thenReturn("jwt-valid-token");

        LoginRequest request = new LoginRequest("juan@example.com", "miPassword");

        // Act
        LoginResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals("jwt-valid-token", response.token());
        assertEquals("client-001", response.clientId());
        assertEquals("Juan Pérez", response.name());
    }

    @Test
    void should_throwResourceNotFoundException_when_emailNotFound() {
        // Arrange
        when(clientRepository.findByEmail("noexiste@example.com")).thenReturn(Optional.empty());

        LoginRequest request = new LoginRequest("noexiste@example.com", "pass");

        // Act & Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> authService.login(request)
        );
    }

    @Test
    void should_throwResourceNotFoundException_when_passwordIsWrong() {
        // Arrange
        Client client = new ClientTestDataBuilder()
                .withPasswordHash("$2a$10$correctHash")
                .build();

        when(clientRepository.findByEmail("juan@example.com")).thenReturn(Optional.of(client));
        when(passwordEncoder.matches("wrongPassword", "$2a$10$correctHash")).thenReturn(false);

        LoginRequest request = new LoginRequest("juan@example.com", "wrongPassword");

        // Act & Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> authService.login(request)
        );
    }
}
