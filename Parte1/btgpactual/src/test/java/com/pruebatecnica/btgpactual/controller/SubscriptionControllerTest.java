package com.pruebatecnica.btgpactual.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pruebatecnica.btgpactual.config.TestSecurityConfig;
import com.pruebatecnica.btgpactual.dto.request.SubscriptionRequest;
import com.pruebatecnica.btgpactual.dto.response.CancellationResponse;
import com.pruebatecnica.btgpactual.dto.response.NotificationResult;
import com.pruebatecnica.btgpactual.dto.response.SubscriptionResponse;
import com.pruebatecnica.btgpactual.exception.GlobalExceptionHandler;
import com.pruebatecnica.btgpactual.exception.InsufficientBalanceException;
import com.pruebatecnica.btgpactual.exception.MinimumAmountException;
import com.pruebatecnica.btgpactual.service.SubscriptionService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SubscriptionController.class)
@Import({TestSecurityConfig.class, GlobalExceptionHandler.class})
class SubscriptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private SubscriptionService subscriptionService;

    @Test
    void should_return201_when_subscriptionIsCreated() throws Exception {
        // Arrange
        NotificationResult notification = new NotificationResult(
                "EMAIL", "client@test.com",
                "Suscripción exitosa al fondo DEUDAPRIVADA por COP $50000", true);
        SubscriptionResponse response = new SubscriptionResponse(
                "sub-001", "3", "DEUDAPRIVADA", "ACTIVA",
                new BigDecimal("50000"), LocalDateTime.now(), notification);

        when(subscriptionService.subscribe(eq("client-001"), any(SubscriptionRequest.class)))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/subscriptions")
                        .with(user("client-001"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fundId\": \"3\", \"amount\": 50000, \"notificationPreference\": \"EMAIL\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subscriptionId").value("sub-001"))
                .andExpect(jsonPath("$.status").value("ACTIVA"))
                .andExpect(jsonPath("$.fundName").value("DEUDAPRIVADA"))
                .andExpect(jsonPath("$.notification.channel").value("EMAIL"))
                .andExpect(jsonPath("$.notification.sent").value(true));
    }

    @Test
    void should_return400_when_balanceIsInsufficient() throws Exception {
        // Arrange
        when(subscriptionService.subscribe(eq("client-001"), any(SubscriptionRequest.class)))
                .thenThrow(new InsufficientBalanceException("FDO-ACCIONES"));

        // Act & Assert
        mockMvc.perform(post("/api/subscriptions")
                        .with(user("client-001"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fundId\": \"4\", \"amount\": 250000, \"notificationPreference\": \"EMAIL\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "No tiene saldo disponible para vincularse al fondo FDO-ACCIONES"));
    }

    @Test
    void should_return400_when_amountBelowMinimum() throws Exception {
        // Arrange
        when(subscriptionService.subscribe(eq("client-001"), any(SubscriptionRequest.class)))
                .thenThrow(new MinimumAmountException("FPV_BTG_PACTUAL_ECOPETROL", "125000"));

        // Act & Assert
        mockMvc.perform(post("/api/subscriptions")
                        .with(user("client-001"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fundId\": \"2\", \"amount\": 50000, \"notificationPreference\": \"EMAIL\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "El monto de vinculación debe ser al menos COP $125000 para el fondo FPV_BTG_PACTUAL_ECOPETROL"));
    }

    @Test
    void should_return400_when_requestIsInvalid() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/subscriptions")
                        .with(user("client-001"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fundId\": \"\", \"amount\": 50000, \"notificationPreference\": \"INVALID\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void should_return200_when_subscriptionIsCancelled() throws Exception {
        // Arrange
        CancellationResponse response = new CancellationResponse(
                "sub-001", "DEUDAPRIVADA", "CANCELADA",
                new BigDecimal("50000"), new BigDecimal("500000"), LocalDateTime.now());

        when(subscriptionService.cancel("client-001", "sub-001")).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/subscriptions/sub-001/cancel")
                        .with(user("client-001")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADA"))
                .andExpect(jsonPath("$.returnedAmount").value(50000));
    }

    @Test
    void should_return200_when_gettingActiveSubscriptions() throws Exception {
        // Arrange
        SubscriptionResponse sub = new SubscriptionResponse(
                "sub-001", "3", "DEUDAPRIVADA", "ACTIVA",
                new BigDecimal("50000"), LocalDateTime.now(), null);

        when(subscriptionService.getActiveSubscriptions("client-001"))
                .thenReturn(List.of(sub));

        // Act & Assert
        mockMvc.perform(get("/api/subscriptions")
                        .with(user("client-001")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fundName").value("DEUDAPRIVADA"))
                .andExpect(jsonPath("$[0].status").value("ACTIVA"));
    }

    @Test
    void should_return401_when_notAuthenticated() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fundId\": \"3\", \"notificationPreference\": \"EMAIL\"}"))
                .andExpect(status().isUnauthorized());
    }
}
