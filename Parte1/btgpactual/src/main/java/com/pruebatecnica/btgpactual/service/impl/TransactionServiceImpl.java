package com.pruebatecnica.btgpactual.service.impl;

import com.pruebatecnica.btgpactual.dto.response.TransactionResponse;
import com.pruebatecnica.btgpactual.model.Transaction;
import com.pruebatecnica.btgpactual.repository.TransactionRepository;
import com.pruebatecnica.btgpactual.service.TransactionService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;

    @Override
    public List<TransactionResponse> getTransactionHistory(String clientId) {
        return transactionRepository.findByClientId(clientId).stream()
                .map(this::toTransactionResponse)
                .toList();
    }

    private TransactionResponse toTransactionResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getFundId(),
                transaction.getFundName(),
                transaction.getAmount(),
                transaction.getTimestamp()
        );
    }
}
