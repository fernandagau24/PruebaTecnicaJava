package com.pruebatecnica.btgpactual.controller;

import com.pruebatecnica.btgpactual.config.TestSecurityConfig;
import com.pruebatecnica.btgpactual.dto.response.TransactionResponse;
import com.pruebatecnica.btgpactual.service.TransactionService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
@Import(TestSecurityConfig.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    @Test
    void should_return200_when_gettingTransactionHistory() throws Exception {
        // Arrange
        TransactionResponse txn1 = new TransactionResponse(
                "txn-001", "APERTURA", "3", "DEUDAPRIVADA",
                new BigDecimal("50000"), LocalDateTime.now());

        TransactionResponse txn2 = new TransactionResponse(
                "txn-002", "CANCELACION", "3", "DEUDAPRIVADA",
                new BigDecimal("50000"), LocalDateTime.now());

        when(transactionService.getTransactionHistory("client-001"))
                .thenReturn(List.of(txn1, txn2));

        // Act & Assert
        mockMvc.perform(get("/api/transactions")
                        .with(user("client-001")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("APERTURA"))
                .andExpect(jsonPath("$[1].type").value("CANCELACION"))
                .andExpect(jsonPath("$[0].fundName").value("DEUDAPRIVADA"));
    }

    @Test
    void should_returnEmptyList_when_noTransactions() throws Exception {
        // Arrange
        when(transactionService.getTransactionHistory("client-001"))
                .thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/transactions")
                        .with(user("client-001")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void should_return401_when_notAuthenticated() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isUnauthorized());
    }
}
