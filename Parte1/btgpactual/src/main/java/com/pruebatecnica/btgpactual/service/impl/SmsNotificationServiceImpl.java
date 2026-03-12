package com.pruebatecnica.btgpactual.service.impl;

import com.pruebatecnica.btgpactual.model.Client;
import com.pruebatecnica.btgpactual.model.Fund;
import com.pruebatecnica.btgpactual.service.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class SmsNotificationServiceImpl implements NotificationService {

    private final SnsClient snsClient;

    @Override
    public void send(Client client, Fund fund, BigDecimal amount) {
        String message = String.format(
                "BTG Pactual: Su suscripción al fondo %s por COP $%s fue exitosa.",
                fund.getName(), amount.toPlainString());

        PublishRequest request = PublishRequest.builder()
                .phoneNumber(client.getPhone())
                .message(message)
                .build();

        snsClient.publish(request);
        log.info("SMS enviado a {} para fondo {}", client.getPhone(), fund.getName());
    }

    @Override
    public String getChannel() {
        return "SMS";
    }
}
