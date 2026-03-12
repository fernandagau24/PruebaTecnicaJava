package com.pruebatecnica.btgpactual.service;

import com.pruebatecnica.btgpactual.dto.request.SubscriptionRequest;
import com.pruebatecnica.btgpactual.dto.response.CancellationResponse;
import com.pruebatecnica.btgpactual.dto.response.NotificationResult;
import com.pruebatecnica.btgpactual.dto.response.SubscriptionResponse;
import com.pruebatecnica.btgpactual.exception.DuplicateSubscriptionException;
import com.pruebatecnica.btgpactual.exception.InsufficientBalanceException;
import com.pruebatecnica.btgpactual.exception.MinimumAmountException;
import com.pruebatecnica.btgpactual.exception.ResourceNotFoundException;
import com.pruebatecnica.btgpactual.model.Client;
import com.pruebatecnica.btgpactual.model.Fund;
import com.pruebatecnica.btgpactual.model.Subscription;
import com.pruebatecnica.btgpactual.repository.ClientRepository;
import com.pruebatecnica.btgpactual.repository.FundRepository;
import com.pruebatecnica.btgpactual.repository.SubscriptionRepository;
import com.pruebatecnica.btgpactual.repository.TransactionRepository;
import com.pruebatecnica.btgpactual.service.impl.SubscriptionServiceImpl;
import com.pruebatecnica.btgpactual.testdatabuilder.ClientTestDataBuilder;
import com.pruebatecnica.btgpactual.testdatabuilder.FundTestDataBuilder;
import com.pruebatecnica.btgpactual.testdatabuilder.SubscriptionTestDataBuilder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private FundRepository fundRepository;
    @Mock
    private SubscriptionRepository subscriptionRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private NotificationService emailNotificationService;

    private SubscriptionServiceImpl subscriptionService;

    @BeforeEach
    void setUp() {
        subscriptionService = new SubscriptionServiceImpl(
                clientRepository, fundRepository, subscriptionRepository,
                transactionRepository, List.of(emailNotificationService));
    }

    // ===== SUBSCRIBE: Success cases =====

    @Test
    void should_createSubscription_when_clientHasSufficientBalance() {
        // Arrange
        Client client = new ClientTestDataBuilder()
                .withId("client-001")
                .withBalance(new BigDecimal("500000"))
                .build();

        Fund fund = new FundTestDataBuilder()
                .withId("3")
                .withName("DEUDAPRIVADA")
                .withMinimumAmount(new BigDecimal("50000"))
                .build();

        when(clientRepository.findById("client-001")).thenReturn(Optional.of(client));
        when(fundRepository.findById("3")).thenReturn(Optional.of(fund));
        when(subscriptionRepository.findActiveByClientAndFund("client-001", "3"))
                .thenReturn(Optional.empty());
        when(emailNotificationService.getChannel()).thenReturn("EMAIL");

        SubscriptionRequest request = new SubscriptionRequest("3", new BigDecimal("50000"), "EMAIL");

        // Act
        SubscriptionResponse response = subscriptionService.subscribe("client-001", request);

        // Assert
        assertNotNull(response);
        assertEquals("ACTIVA", response.status());
        assertEquals("3", response.fundId());
        assertEquals("DEUDAPRIVADA", response.fundName());
        assertEquals(new BigDecimal("50000"), response.amount());
        assertNotNull(response.notification());
        assertEquals("EMAIL", response.notification().channel());
        assertTrue(response.notification().sent());
        verify(subscriptionRepository).save(any(Subscription.class));
        verify(transactionRepository).save(any());
        verify(clientRepository).updateBalance(eq("client-001"), eq(new BigDecimal("450000")));
    }

    @Test
    void should_createSubscription_when_balanceEqualsMinimum() {
        // Arrange
        Client client = new ClientTestDataBuilder()
                .withId("client-002")
                .withBalance(new BigDecimal("75000"))
                .build();

        Fund fund = new FundTestDataBuilder()
                .withId("1")
                .withName("FPV_BTG_PACTUAL_RECAUDADORA")
                .withMinimumAmount(new BigDecimal("75000"))
                .build();

        when(clientRepository.findById("client-002")).thenReturn(Optional.of(client));
        when(fundRepository.findById("1")).thenReturn(Optional.of(fund));
        when(subscriptionRepository.findActiveByClientAndFund("client-002", "1"))
                .thenReturn(Optional.empty());
        when(emailNotificationService.getChannel()).thenReturn("SMS");

        SubscriptionRequest request = new SubscriptionRequest("1", new BigDecimal("75000"), "SMS");

        // Act
        SubscriptionResponse response = subscriptionService.subscribe("client-002", request);

        // Assert
        assertNotNull(response);
        assertEquals("ACTIVA", response.status());
        verify(clientRepository).updateBalance(eq("client-002"), eq(BigDecimal.ZERO));
    }

    // ===== SUBSCRIBE: Failure cases =====

    @Test
    void should_throwInsufficientBalanceException_when_clientBalanceBelowMinimum() {
        // Arrange
        Client client = new ClientTestDataBuilder()
                .withId("client-003")
                .withBalance(new BigDecimal("100000"))
                .build();

        Fund fund = new FundTestDataBuilder()
                .withId("4")
                .withName("FDO-ACCIONES")
                .withMinimumAmount(new BigDecimal("250000"))
                .build();

        when(clientRepository.findById("client-003")).thenReturn(Optional.of(client));
        when(fundRepository.findById("4")).thenReturn(Optional.of(fund));
        when(subscriptionRepository.findActiveByClientAndFund("client-003", "4"))
                .thenReturn(Optional.empty());

        SubscriptionRequest request = new SubscriptionRequest("4", new BigDecimal("250000"), "EMAIL");

        // Act & Assert
        InsufficientBalanceException exception = assertThrows(
                InsufficientBalanceException.class,
                () -> subscriptionService.subscribe("client-003", request)
        );

        assertTrue(exception.getMessage().contains("FDO-ACCIONES"));
        verify(subscriptionRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void should_throwDuplicateSubscriptionException_when_activeSubscriptionExists() {
        // Arrange
        Client client = new ClientTestDataBuilder()
                .withId("client-001")
                .build();

        Fund fund = new FundTestDataBuilder()
                .withId("1")
                .withName("FPV_BTG_PACTUAL_RECAUDADORA")
                .withMinimumAmount(new BigDecimal("75000"))
                .build();

        Subscription existingSubscription = new SubscriptionTestDataBuilder()
                .withClientId("client-001")
                .withFundId("1")
                .withStatus("ACTIVA")
                .build();

        when(clientRepository.findById("client-001")).thenReturn(Optional.of(client));
        when(fundRepository.findById("1")).thenReturn(Optional.of(fund));
        when(subscriptionRepository.findActiveByClientAndFund("client-001", "1"))
                .thenReturn(Optional.of(existingSubscription));

        SubscriptionRequest request = new SubscriptionRequest("1", new BigDecimal("75000"), "SMS");

        // Act & Assert
        assertThrows(
                DuplicateSubscriptionException.class,
                () -> subscriptionService.subscribe("client-001", request)
        );

        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    void should_throwResourceNotFoundException_when_clientNotFound() {
        // Arrange
        when(clientRepository.findById("nonexistent")).thenReturn(Optional.empty());

        SubscriptionRequest request = new SubscriptionRequest("3", new BigDecimal("50000"), "EMAIL");

        // Act & Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> subscriptionService.subscribe("nonexistent", request)
        );
    }

    @Test
    void should_throwResourceNotFoundException_when_fundNotFound() {
        // Arrange
        Client client = new ClientTestDataBuilder().withId("client-001").build();
        when(clientRepository.findById("client-001")).thenReturn(Optional.of(client));
        when(fundRepository.findById("99")).thenReturn(Optional.empty());

        SubscriptionRequest request = new SubscriptionRequest("99", new BigDecimal("50000"), "EMAIL");

        // Act & Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> subscriptionService.subscribe("client-001", request)
        );
    }

    @Test
    void should_notRevertSubscription_when_notificationFails() {
        // Arrange
        Client client = new ClientTestDataBuilder()
                .withId("client-001")
                .withBalance(new BigDecimal("500000"))
                .build();

        Fund fund = new FundTestDataBuilder()
                .withId("3")
                .withName("DEUDAPRIVADA")
                .withMinimumAmount(new BigDecimal("50000"))
                .build();

        when(clientRepository.findById("client-001")).thenReturn(Optional.of(client));
        when(fundRepository.findById("3")).thenReturn(Optional.of(fund));
        when(subscriptionRepository.findActiveByClientAndFund("client-001", "3"))
                .thenReturn(Optional.empty());
        when(emailNotificationService.getChannel()).thenReturn("EMAIL");
        doThrow(new RuntimeException("SES unavailable"))
                .when(emailNotificationService).send(any(), any(), any());

        SubscriptionRequest request = new SubscriptionRequest("3", new BigDecimal("50000"), "EMAIL");

        // Act
        SubscriptionResponse response = subscriptionService.subscribe("client-001", request);

        // Assert
        assertNotNull(response);
        assertEquals("ACTIVA", response.status());
        assertNotNull(response.notification());
        assertFalse(response.notification().sent());
        assertEquals("EMAIL", response.notification().channel());
        verify(subscriptionRepository).save(any(Subscription.class));
        verify(clientRepository).updateBalance(any(), any());
    }

    // ===== CANCEL: Success cases =====

    @Test
    void should_cancelSubscription_when_subscriptionIsActive() {
        // Arrange
        Subscription subscription = new SubscriptionTestDataBuilder()
                .withId("sub-001")
                .withClientId("client-001")
                .withFundId("3")
                .withFundName("DEUDAPRIVADA")
                .withStatus("ACTIVA")
                .withAmount(new BigDecimal("50000"))
                .build();

        Client client = new ClientTestDataBuilder()
                .withId("client-001")
                .withBalance(new BigDecimal("450000"))
                .build();

        when(subscriptionRepository.findById("client-001", "sub-001"))
                .thenReturn(Optional.of(subscription));
        when(clientRepository.findById("client-001")).thenReturn(Optional.of(client));

        // Act
        CancellationResponse response = subscriptionService.cancel("client-001", "sub-001");

        // Assert
        assertNotNull(response);
        assertEquals("CANCELADA", response.status());
        assertEquals("DEUDAPRIVADA", response.fundName());
        assertEquals(new BigDecimal("50000"), response.returnedAmount());
        assertEquals(new BigDecimal("500000"), response.newBalance());
        verify(subscriptionRepository).save(any(Subscription.class));
        verify(transactionRepository).save(any());
        verify(clientRepository).updateBalance(eq("client-001"), eq(new BigDecimal("500000")));
    }

    // ===== CANCEL: Failure cases =====

    @Test
    void should_throwResourceNotFoundException_when_subscriptionNotFound() {
        // Arrange
        when(subscriptionRepository.findById("client-001", "nonexistent"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> subscriptionService.cancel("client-001", "nonexistent")
        );
    }

    @Test
    void should_throwResourceNotFoundException_when_subscriptionAlreadyCancelled() {
        // Arrange
        Subscription subscription = new SubscriptionTestDataBuilder()
                .withStatus("CANCELADA")
                .build();

        when(subscriptionRepository.findById("client-001", "sub-001"))
                .thenReturn(Optional.of(subscription));

        // Act & Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> subscriptionService.cancel("client-001", "sub-001")
        );
    }

    // ===== GET ACTIVE SUBSCRIPTIONS =====

    @Test
    void should_returnOnlyActiveSubscriptions_when_clientHasMixedSubscriptions() {
        // Arrange
        Subscription active = new SubscriptionTestDataBuilder()
                .withId("sub-001")
                .withStatus("ACTIVA")
                .withFundName("DEUDAPRIVADA")
                .build();

        Subscription cancelled = new SubscriptionTestDataBuilder()
                .withId("sub-002")
                .withStatus("CANCELADA")
                .withFundName("FDO-ACCIONES")
                .build();

        when(subscriptionRepository.findByClientId("client-001"))
                .thenReturn(List.of(active, cancelled));

        // Act
        List<SubscriptionResponse> result = subscriptionService.getActiveSubscriptions("client-001");

        // Assert
        assertEquals(1, result.size());
        assertEquals("DEUDAPRIVADA", result.getFirst().fundName());
        assertNull(result.getFirst().notification());
    }

    // ===== SUBSCRIBE: Minimum amount validation =====

    @Test
    void should_throwMinimumAmountException_when_amountBelowMinimum() {
        // Arrange
        Client client = new ClientTestDataBuilder()
                .withId("client-001")
                .withBalance(new BigDecimal("500000"))
                .build();

        Fund fund = new FundTestDataBuilder()
                .withId("2")
                .withName("FPV_BTG_PACTUAL_ECOPETROL")
                .withMinimumAmount(new BigDecimal("125000"))
                .build();

        when(clientRepository.findById("client-001")).thenReturn(Optional.of(client));
        when(fundRepository.findById("2")).thenReturn(Optional.of(fund));

        SubscriptionRequest request = new SubscriptionRequest("2", new BigDecimal("50000"), "EMAIL");

        // Act & Assert
        MinimumAmountException exception = assertThrows(
                MinimumAmountException.class,
                () -> subscriptionService.subscribe("client-001", request)
        );

        assertTrue(exception.getMessage().contains("125000"));
        assertTrue(exception.getMessage().contains("FPV_BTG_PACTUAL_ECOPETROL"));
        verify(subscriptionRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void should_createSubscription_when_amountAboveMinimum() {
        // Arrange
        Client client = new ClientTestDataBuilder()
                .withId("client-001")
                .withBalance(new BigDecimal("500000"))
                .build();

        Fund fund = new FundTestDataBuilder()
                .withId("3")
                .withName("DEUDAPRIVADA")
                .withMinimumAmount(new BigDecimal("50000"))
                .build();

        when(clientRepository.findById("client-001")).thenReturn(Optional.of(client));
        when(fundRepository.findById("3")).thenReturn(Optional.of(fund));
        when(subscriptionRepository.findActiveByClientAndFund("client-001", "3"))
                .thenReturn(Optional.empty());
        when(emailNotificationService.getChannel()).thenReturn("EMAIL");

        SubscriptionRequest request = new SubscriptionRequest("3", new BigDecimal("200000"), "EMAIL");

        // Act
        SubscriptionResponse response = subscriptionService.subscribe("client-001", request);

        // Assert
        assertNotNull(response);
        assertEquals("ACTIVA", response.status());
        assertEquals(new BigDecimal("200000"), response.amount());
        verify(clientRepository).updateBalance(eq("client-001"), eq(new BigDecimal("300000")));
    }

    @Test
    void should_returnEmptyList_when_clientHasNoSubscriptions() {
        // Arrange
        when(subscriptionRepository.findByClientId("client-001"))
                .thenReturn(List.of());

        // Act
        List<SubscriptionResponse> result = subscriptionService.getActiveSubscriptions("client-001");

        // Assert
        assertTrue(result.isEmpty());
    }
}
