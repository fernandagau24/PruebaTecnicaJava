package com.pruebatecnica.btgpactual.service;

import com.pruebatecnica.btgpactual.dto.response.TransactionResponse;

import java.util.List;

public interface TransactionService {

    List<TransactionResponse> getTransactionHistory(String clientId);
}
