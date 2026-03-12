package com.pruebatecnica.btgpactual.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pruebatecnica.btgpactual.config.TestSecurityConfig;
import com.pruebatecnica.btgpactual.dto.response.LoginResponse;
import com.pruebatecnica.btgpactual.exception.GlobalExceptionHandler;
import com.pruebatecnica.btgpactual.exception.ResourceNotFoundException;
import com.pruebatecnica.btgpactual.service.AuthService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({TestSecurityConfig.class, GlobalExceptionHandler.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private AuthService authService;

    @Test
    void should_return201_when_registerIsSuccessful() throws Exception {
        // Arrange
        LoginResponse response = new LoginResponse("jwt-token", "client-001", "Juan Pérez", "ROLE_CLIENT");
        when(authService.register(any())).thenReturn(response);

        String body = """
                {
                    "name": "Juan Pérez",
                    "email": "juan@example.com",
                    "phone": "+573001234567",
                    "password": "password123",
                    "notificationPreference": "EMAIL"
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.name").value("Juan Pérez"));
    }

    @Test
    void should_return200_when_loginIsSuccessful() throws Exception {
        // Arrange
        LoginResponse response = new LoginResponse("jwt-token", "client-001", "Juan Pérez", "ROLE_CLIENT");
        when(authService.login(any())).thenReturn(response);

        String body = """
                {
                    "email": "juan@example.com",
                    "password": "password123"
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.clientId").value("client-001"));
    }

    @Test
    void should_return400_when_loginRequestIsInvalid() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"\", \"password\": \"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void should_return404_when_credentialsAreInvalid() throws Exception {
        // Arrange
        when(authService.login(any()))
                .thenThrow(new ResourceNotFoundException("Credenciales inválidas"));

        String body = """
                {
                    "email": "wrong@example.com",
                    "password": "wrongpass"
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Credenciales inválidas"));
    }

    @Test
    void should_return400_when_registerRequestMissingFields() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\"}"))
                .andExpect(status().isBadRequest());
    }
}
