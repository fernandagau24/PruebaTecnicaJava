package com.pruebatecnica.btgpactual.service;

import com.pruebatecnica.btgpactual.dto.response.TransactionResponse;
import com.pruebatecnica.btgpactual.model.Transaction;
import com.pruebatecnica.btgpactual.repository.TransactionRepository;
import com.pruebatecnica.btgpactual.service.impl.TransactionServiceImpl;
import com.pruebatecnica.btgpactual.testdatabuilder.TransactionTestDataBuilder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    @Test
    void should_returnTransactionHistory_when_clientHasTransactions() {
        // Arrange
        Transaction opening = new TransactionTestDataBuilder()
                .withId("txn-001")
                .withType("APERTURA")
                .withFundName("DEUDAPRIVADA")
                .withAmount(new BigDecimal("50000"))
                .build();

        Transaction cancellation = new TransactionTestDataBuilder()
                .withId("txn-002")
                .withType("CANCELACION")
                .withFundName("DEUDAPRIVADA")
                .withAmount(new BigDecimal("50000"))
                .build();

        when(transactionRepository.findByClientId("client-001"))
                .thenReturn(List.of(opening, cancellation));

        // Act
        List<TransactionResponse> result = transactionService.getTransactionHistory("client-001");

        // Assert
        assertEquals(2, result.size());
        assertEquals("APERTURA", result.get(0).type());
        assertEquals("CANCELACION", result.get(1).type());
    }

    @Test
    void should_returnEmptyList_when_clientHasNoTransactions() {
        // Arrange
        when(transactionRepository.findByClientId("client-001"))
                .thenReturn(List.of());

        // Act
        List<TransactionResponse> result = transactionService.getTransactionHistory("client-001");

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void should_mapAllFieldsCorrectly_when_transactionExists() {
        // Arrange
        Transaction transaction = new TransactionTestDataBuilder()
                .withId("txn-100")
                .withType("APERTURA")
                .withFundId("5")
                .withFundName("FPV_BTG_PACTUAL_DINAMICA")
                .withAmount(new BigDecimal("100000"))
                .build();

        when(transactionRepository.findByClientId("client-001"))
                .thenReturn(List.of(transaction));

        // Act
        List<TransactionResponse> result = transactionService.getTransactionHistory("client-001");

        // Assert
        assertEquals(1, result.size());
        TransactionResponse response = result.getFirst();
        assertEquals("txn-100", response.transactionId());
        assertEquals("APERTURA", response.type());
        assertEquals("5", response.fundId());
        assertEquals("FPV_BTG_PACTUAL_DINAMICA", response.fundName());
        assertEquals(new BigDecimal("100000"), response.amount());
    }
}
