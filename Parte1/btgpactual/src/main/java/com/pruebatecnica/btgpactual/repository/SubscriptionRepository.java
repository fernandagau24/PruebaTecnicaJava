package com.pruebatecnica.btgpactual.repository;

import com.pruebatecnica.btgpactual.model.Subscription;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository {

    void save(Subscription subscription);

    Optional<Subscription> findById(String clientId, String subscriptionId);

    Optional<Subscription> findActiveByClientAndFund(String clientId, String fundId);

    List<Subscription> findByClientId(String clientId);
}
