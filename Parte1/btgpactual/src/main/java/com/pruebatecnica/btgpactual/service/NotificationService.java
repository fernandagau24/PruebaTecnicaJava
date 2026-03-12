package com.pruebatecnica.btgpactual.service;

import com.pruebatecnica.btgpactual.model.Client;
import com.pruebatecnica.btgpactual.model.Fund;

import java.math.BigDecimal;

public interface NotificationService {

    void send(Client client, Fund fund, BigDecimal amount);

    String getChannel();
}
