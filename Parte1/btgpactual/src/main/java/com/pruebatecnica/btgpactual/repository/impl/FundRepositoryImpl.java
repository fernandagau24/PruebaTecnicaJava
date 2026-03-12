package com.pruebatecnica.btgpactual.repository.impl;

import com.pruebatecnica.btgpactual.model.Fund;
import com.pruebatecnica.btgpactual.repository.FundRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Repository;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class FundRepositoryImpl implements FundRepository {

    private static final String TABLE_NAME = "BtgPactualTable";

    private final DynamoDbClient dynamoDbClient;

    @Override
    public Optional<Fund> findById(String fundId) {
        Map<String, AttributeValue> key = Map.of(
                "PK", AttributeValue.builder().s("FUND").build(),
                "SK", AttributeValue.builder().s("FUND#" + fundId).build()
        );

        GetItemRequest request = GetItemRequest.builder()
                .tableName(TABLE_NAME)
                .key(key)
                .build();

        Map<String, AttributeValue> item = dynamoDbClient.getItem(request).item();
        if (item == null || item.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(mapToFund(item));
    }

    @Override
    public List<Fund> findAll() {
        Map<String, AttributeValue> expressionValues = Map.of(
                ":pk", AttributeValue.builder().s("FUND").build(),
                ":skPrefix", AttributeValue.builder().s("FUND#").build()
        );

        QueryRequest request = QueryRequest.builder()
                .tableName(TABLE_NAME)
                .keyConditionExpression("PK = :pk AND begins_with(SK, :skPrefix)")
                .expressionAttributeValues(expressionValues)
                .build();

        QueryResponse response = dynamoDbClient.query(request);
        return response.items().stream()
                .map(this::mapToFund)
                .toList();
    }

    private Fund mapToFund(Map<String, AttributeValue> item) {
        String sk = item.get("SK").s();
        String fundId = sk.replace("FUND#", "");

        return Fund.builder()
                .id(fundId)
                .name(item.get("name").s())
                .minimumAmount(new BigDecimal(item.get("minimumAmount").n()))
                .category(item.get("category").s())
                .build();
    }
}
