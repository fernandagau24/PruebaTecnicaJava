package com.pruebatecnica.btgpactual.repository;

import com.pruebatecnica.btgpactual.model.Transaction;

import java.util.List;

public interface TransactionRepository {

    void save(Transaction transaction);

    List<Transaction> findByClientId(String clientId);
}
