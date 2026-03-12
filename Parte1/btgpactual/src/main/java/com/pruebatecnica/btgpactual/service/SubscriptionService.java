package com.pruebatecnica.btgpactual.service;

import com.pruebatecnica.btgpactual.dto.request.SubscriptionRequest;
import com.pruebatecnica.btgpactual.dto.response.CancellationResponse;
import com.pruebatecnica.btgpactual.dto.response.SubscriptionResponse;

import java.util.List;

public interface SubscriptionService {

    SubscriptionResponse subscribe(String clientId, SubscriptionRequest request);

    CancellationResponse cancel(String clientId, String subscriptionId);

    List<SubscriptionResponse> getActiveSubscriptions(String clientId);
}
