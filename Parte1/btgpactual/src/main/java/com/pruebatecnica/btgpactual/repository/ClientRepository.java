package com.pruebatecnica.btgpactual.repository;

import com.pruebatecnica.btgpactual.model.Client;

import java.math.BigDecimal;
import java.util.Optional;

public interface ClientRepository {

    Optional<Client> findById(String clientId);

    Optional<Client> findByEmail(String email);

    void save(Client client);

    void updateBalance(String clientId, BigDecimal newBalance);
}
