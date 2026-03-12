package com.pruebatecnica.btgpactual.service.impl;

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
import com.pruebatecnica.btgpactual.model.Transaction;
import com.pruebatecnica.btgpactual.repository.ClientRepository;
import com.pruebatecnica.btgpactual.repository.FundRepository;
import com.pruebatecnica.btgpactual.repository.SubscriptionRepository;
import com.pruebatecnica.btgpactual.repository.TransactionRepository;
import com.pruebatecnica.btgpactual.service.NotificationService;
import com.pruebatecnica.btgpactual.service.SubscriptionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionServiceImpl implements SubscriptionService {

    private final ClientRepository clientRepository;
    private final FundRepository fundRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final TransactionRepository transactionRepository;
    private final List<NotificationService> notificationServices;

    @Override
    public SubscriptionResponse subscribe(String clientId, SubscriptionRequest request) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + clientId));

        Fund fund = fundRepository.findById(request.fundId())
                .orElseThrow(() -> new ResourceNotFoundException("Fondo no encontrado con ID: " + request.fundId()));

        BigDecimal subscriptionAmount = request.amount();

        if (subscriptionAmount.compareTo(fund.getMinimumAmount()) < 0) {
            throw new MinimumAmountException(fund.getName(), fund.getMinimumAmount().toPlainString());
        }

        validateNoActiveSubscription(clientId, fund);
        validateSufficientBalance(client, fund, subscriptionAmount);

        Subscription subscription = createActiveSubscription(clientId, fund, subscriptionAmount);
        Transaction transaction = registerOpeningTransaction(clientId, fund, subscription);

        BigDecimal newBalance = client.getBalance().subtract(subscriptionAmount);
        clientRepository.updateBalance(clientId, newBalance);

        NotificationResult notificationResult = sendNotificationSafely(client, fund, subscriptionAmount, request.notificationPreference());

        return toSubscriptionResponse(subscription, notificationResult);
    }

    @Override
    public CancellationResponse cancel(String clientId, String subscriptionId) {
        Subscription subscription = subscriptionRepository.findById(clientId, subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Suscripción no encontrada"));

        if (!Subscription.STATUS_ACTIVE.equals(subscription.getStatus())) {
            throw new ResourceNotFoundException("La suscripción no está activa");
        }

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));

        subscription.setStatus(Subscription.STATUS_CANCELLED);
        subscription.setUpdatedAt(LocalDateTime.now());
        subscriptionRepository.save(subscription);

        registerCancellationTransaction(clientId, subscription);

        BigDecimal newBalance = client.getBalance().add(subscription.getAmount());
        clientRepository.updateBalance(clientId, newBalance);

        return new CancellationResponse(
                subscription.getId(),
                subscription.getFundName(),
                Subscription.STATUS_CANCELLED,
                subscription.getAmount(),
                newBalance,
                subscription.getUpdatedAt()
        );
    }

    @Override
    public List<SubscriptionResponse> getActiveSubscriptions(String clientId) {
        return subscriptionRepository.findByClientId(clientId).stream()
                .filter(sub -> Subscription.STATUS_ACTIVE.equals(sub.getStatus()))
                .map(this::toSubscriptionResponse)
                .toList();
    }

    private void validateNoActiveSubscription(String clientId, Fund fund) {
        subscriptionRepository.findActiveByClientAndFund(clientId, fund.getId())
                .ifPresent(existing -> {
                    throw new DuplicateSubscriptionException(fund.getName());
                });
    }

    private void validateSufficientBalance(Client client, Fund fund, BigDecimal amount) {
        if (client.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(fund.getName());
        }
    }

    private Subscription createActiveSubscription(String clientId, Fund fund, BigDecimal amount) {
        LocalDateTime now = LocalDateTime.now();
        Subscription subscription = Subscription.builder()
                .id(UUID.randomUUID().toString())
                .clientId(clientId)
                .fundId(fund.getId())
                .fundName(fund.getName())
                .status(Subscription.STATUS_ACTIVE)
                .amount(amount)
                .createdAt(now)
                .updatedAt(now)
                .build();
        subscriptionRepository.save(subscription);
        return subscription;
    }

    private Transaction registerOpeningTransaction(String clientId, Fund fund, Subscription subscription) {
        Transaction transaction = Transaction.builder()
                .id(UUID.randomUUID().toString())
                .clientId(clientId)
                .type(Transaction.TYPE_OPENING)
                .fundId(fund.getId())
                .fundName(fund.getName())
                .amount(subscription.getAmount())
                .timestamp(subscription.getCreatedAt())
                .build();
        transactionRepository.save(transaction);
        return transaction;
    }

    private void registerCancellationTransaction(String clientId, Subscription subscription) {
        Transaction transaction = Transaction.builder()
                .id(UUID.randomUUID().toString())
                .clientId(clientId)
                .type(Transaction.TYPE_CANCELLATION)
                .fundId(subscription.getFundId())
                .fundName(subscription.getFundName())
                .amount(subscription.getAmount())
                .timestamp(LocalDateTime.now())
                .build();
        transactionRepository.save(transaction);
    }

    private NotificationResult sendNotificationSafely(Client client, Fund fund, BigDecimal amount, String preference) {
        String destination = "EMAIL".equalsIgnoreCase(preference) ? client.getEmail() : client.getPhone();
        String message = String.format("Suscripción exitosa al fondo %s por COP $%s", fund.getName(), amount.toPlainString());

        try {
            NotificationService service = resolveNotificationService(preference);
            service.send(client, fund, amount);
            log.info("Notificación enviada por {} al cliente {}", preference, client.getId());
            return new NotificationResult(preference, destination, message, true);
        } catch (Exception e) {
            log.error("Error enviando notificación por {} al cliente {}: {}",
                    preference, client.getId(), e.getMessage());
            return new NotificationResult(preference, destination, message, false);
        }
    }

    private NotificationService resolveNotificationService(String preference) {
        return notificationServices.stream()
                .filter(service -> service.getChannel().equalsIgnoreCase(preference))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Canal de notificación no soportado: " + preference));
    }

    private SubscriptionResponse toSubscriptionResponse(Subscription subscription, NotificationResult notification) {
        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getFundId(),
                subscription.getFundName(),
                subscription.getStatus(),
                subscription.getAmount(),
                subscription.getCreatedAt(),
                notification
        );
    }

    private SubscriptionResponse toSubscriptionResponse(Subscription subscription) {
        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getFundId(),
                subscription.getFundName(),
                subscription.getStatus(),
                subscription.getAmount(),
                subscription.getCreatedAt(),
                null
        );
    }
}
