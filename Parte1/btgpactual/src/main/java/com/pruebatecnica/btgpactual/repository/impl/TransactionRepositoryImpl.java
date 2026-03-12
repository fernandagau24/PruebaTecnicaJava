package com.pruebatecnica.btgpactual.repository.impl;

import com.pruebatecnica.btgpactual.model.Transaction;
import com.pruebatecnica.btgpactual.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Repository;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class TransactionRepositoryImpl implements TransactionRepository {

    private static final String TABLE_NAME = "BtgPactualTable";

    private final DynamoDbClient dynamoDbClient;

    @Override
    public void save(Transaction transaction) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("PK", AttributeValue.builder().s("CLIENT#" + transaction.getClientId()).build());
        item.put("SK", AttributeValue.builder()
                .s("TXN#" + transaction.getTimestamp().toString() + "#" + transaction.getId()).build());
        item.put("entityType", AttributeValue.builder().s("TRANSACTION").build());
        item.put("type", AttributeValue.builder().s(transaction.getType()).build());
        item.put("fundId", AttributeValue.builder().s(transaction.getFundId()).build());
        item.put("fundName", AttributeValue.builder().s(transaction.getFundName()).build());
        item.put("amount", AttributeValue.builder().n(transaction.getAmount().toPlainString()).build());
        item.put("timestamp", AttributeValue.builder().s(transaction.getTimestamp().toString()).build());

        PutItemRequest request = PutItemRequest.builder()
                .tableName(TABLE_NAME)
                .item(item)
                .build();

        dynamoDbClient.putItem(request);
    }

    @Override
    public List<Transaction> findByClientId(String clientId) {
        Map<String, AttributeValue> expressionValues = Map.of(
                ":pk", AttributeValue.builder().s("CLIENT#" + clientId).build(),
                ":skPrefix", AttributeValue.builder().s("TXN#").build()
        );

        QueryRequest request = QueryRequest.builder()
                .tableName(TABLE_NAME)
                .keyConditionExpression("PK = :pk AND begins_with(SK, :skPrefix)")
                .expressionAttributeValues(expressionValues)
                .scanIndexForward(false)
                .build();

        QueryResponse response = dynamoDbClient.query(request);
        return response.items().stream()
                .map(this::mapToTransaction)
                .toList();
    }

    private Transaction mapToTransaction(Map<String, AttributeValue> item) {
        String pk = item.get("PK").s();
        String clientId = pk.replace("CLIENT#", "");
        String sk = item.get("SK").s();
        String[] skParts = sk.split("#", 3);
        String transactionId = skParts.length >= 3 ? skParts[2] : sk;

        return Transaction.builder()
                .id(transactionId)
                .clientId(clientId)
                .type(item.get("type").s())
                .fundId(item.get("fundId").s())
                .fundName(item.get("fundName").s())
                .amount(new BigDecimal(item.get("amount").n()))
                .timestamp(LocalDateTime.parse(item.get("timestamp").s()))
                .build();
    }
}
