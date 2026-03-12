package com.pruebatecnica.btgpactual.service.impl;

import com.pruebatecnica.btgpactual.model.Client;
import com.pruebatecnica.btgpactual.model.Fund;
import com.pruebatecnica.btgpactual.service.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.Body;
import software.amazon.awssdk.services.ses.model.Content;
import software.amazon.awssdk.services.ses.model.Destination;
import software.amazon.awssdk.services.ses.model.Message;
import software.amazon.awssdk.services.ses.model.SendEmailRequest;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationServiceImpl implements NotificationService {

    private final SesClient sesClient;

    private static final String FROM_EMAIL = "noreply@btgpactual.com";

    @Override
    public void send(Client client, Fund fund, BigDecimal amount) {
        String subject = "Suscripción exitosa - " + fund.getName();
        String body = String.format(
                "Estimado(a) %s,\n\nSe ha realizado con éxito su suscripción al fondo %s por un monto de COP $%s.\n\nGracias por confiar en BTG Pactual.",
                client.getName(), fund.getName(), amount.toPlainString());

        SendEmailRequest request = SendEmailRequest.builder()
                .source(FROM_EMAIL)
                .destination(Destination.builder().toAddresses(client.getEmail()).build())
                .message(Message.builder()
                        .subject(Content.builder().data(subject).charset("UTF-8").build())
                        .body(Body.builder()
                                .text(Content.builder().data(body).charset("UTF-8").build())
                                .build())
                        .build())
                .build();

        sesClient.sendEmail(request);
        log.info("Email enviado a {} para fondo {}", client.getEmail(), fund.getName());
    }

    @Override
    public String getChannel() {
        return "EMAIL";
    }
}
