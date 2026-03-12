package com.pruebatecnica.btgpactual.repository.impl;

import com.pruebatecnica.btgpactual.model.Subscription;
import com.pruebatecnica.btgpactual.repository.SubscriptionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Repository;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SubscriptionRepositoryImpl implements SubscriptionRepository {

    private static final String TABLE_NAME = "BtgPactualTable";
    private static final String GSI2_INDEX = "GSI2-ClientFund-Index";

    private final DynamoDbClient dynamoDbClient;

    @Override
    public void save(Subscription subscription) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("PK", AttributeValue.builder().s("CLIENT#" + subscription.getClientId()).build());
        item.put("SK", AttributeValue.builder().s("SUB#" + subscription.getId()).build());
        item.put("entityType", AttributeValue.builder().s("SUBSCRIPTION").build());
        item.put("fundId", AttributeValue.builder().s(subscription.getFundId()).build());
        item.put("fundName", AttributeValue.builder().s(subscription.getFundName()).build());
        item.put("status", AttributeValue.builder().s(subscription.getStatus()).build());
        item.put("amount", AttributeValue.builder().n(subscription.getAmount().toPlainString()).build());
        item.put("createdAt", AttributeValue.builder().s(subscription.getCreatedAt().toString()).build());
        item.put("updatedAt", AttributeValue.builder().s(subscription.getUpdatedAt().toString()).build());
        item.put("GSI2PK", AttributeValue.builder()
                .s("CLIENT#" + subscription.getClientId() + "#FUND#" + subscription.getFundId()).build());
        item.put("GSI2SK", AttributeValue.builder().s(subscription.getStatus()).build());

        PutItemRequest request = PutItemRequest.builder()
                .tableName(TABLE_NAME)
                .item(item)
                .build();

        dynamoDbClient.putItem(request);
    }

    @Override
    public Optional<Subscription> findById(String clientId, String subscriptionId) {
        Map<String, AttributeValue> key = Map.of(
                "PK", AttributeValue.builder().s("CLIENT#" + clientId).build(),
                "SK", AttributeValue.builder().s("SUB#" + subscriptionId).build()
        );

        GetItemRequest request = GetItemRequest.builder()
                .tableName(TABLE_NAME)
                .key(key)
                .build();

        Map<String, AttributeValue> item = dynamoDbClient.getItem(request).item();
        if (item == null || item.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(mapToSubscription(item));
    }

    @Override
    public Optional<Subscription> findActiveByClientAndFund(String clientId, String fundId) {
        Map<String, AttributeValue> expressionValues = Map.of(
                ":gsi2pk", AttributeValue.builder().s("CLIENT#" + clientId + "#FUND#" + fundId).build(),
                ":activeStatus", AttributeValue.builder().s(Subscription.STATUS_ACTIVE).build()
        );

        QueryRequest request = QueryRequest.builder()
                .tableName(TABLE_NAME)
                .indexName(GSI2_INDEX)
                .keyConditionExpression("GSI2PK = :gsi2pk AND GSI2SK = :activeStatus")
                .expressionAttributeValues(expressionValues)
                .build();

        QueryResponse response = dynamoDbClient.query(request);
        if (response.items().isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(mapToSubscription(response.items().getFirst()));
    }

    @Override
    public List<Subscription> findByClientId(String clientId) {
        Map<String, AttributeValue> expressionValues = Map.of(
                ":pk", AttributeValue.builder().s("CLIENT#" + clientId).build(),
                ":skPrefix", AttributeValue.builder().s("SUB#").build()
        );

        QueryRequest request = QueryRequest.builder()
                .tableName(TABLE_NAME)
                .keyConditionExpression("PK = :pk AND begins_with(SK, :skPrefix)")
                .expressionAttributeValues(expressionValues)
                .build();

        QueryResponse response = dynamoDbClient.query(request);
        return response.items().stream()
                .map(this::mapToSubscription)
                .toList();
    }

    private Subscription mapToSubscription(Map<String, AttributeValue> item) {
        String pk = item.get("PK").s();
        String clientId = pk.replace("CLIENT#", "");
        String sk = item.get("SK").s();
        String subscriptionId = sk.replace("SUB#", "");

        return Subscription.builder()
                .id(subscriptionId)
                .clientId(clientId)
                .fundId(item.get("fundId").s())
                .fundName(item.get("fundName").s())
                .status(item.get("status").s())
                .amount(new BigDecimal(item.get("amount").n()))
                .createdAt(LocalDateTime.parse(item.get("createdAt").s()))
                .updatedAt(LocalDateTime.parse(item.get("updatedAt").s()))
                .build();
    }
}
