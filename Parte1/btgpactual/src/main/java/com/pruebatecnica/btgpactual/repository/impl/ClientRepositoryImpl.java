package com.pruebatecnica.btgpactual.repository.impl;

import com.pruebatecnica.btgpactual.model.Client;
import com.pruebatecnica.btgpactual.repository.ClientRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Repository;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryResponse;
import software.amazon.awssdk.services.dynamodb.model.UpdateItemRequest;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ClientRepositoryImpl implements ClientRepository {

    private static final String TABLE_NAME = "BtgPactualTable";
    private static final String GSI1_INDEX = "GSI1-Email-Index";

    private final DynamoDbClient dynamoDbClient;

    @Override
    public Optional<Client> findById(String clientId) {
        Map<String, AttributeValue> key = Map.of(
                "PK", AttributeValue.builder().s("CLIENT#" + clientId).build(),
                "SK", AttributeValue.builder().s("PROFILE").build()
        );

        GetItemRequest request = GetItemRequest.builder()
                .tableName(TABLE_NAME)
                .key(key)
                .build();

        Map<String, AttributeValue> item = dynamoDbClient.getItem(request).item();
        if (item == null || item.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(mapToClient(item));
    }

    @Override
    public Optional<Client> findByEmail(String email) {
        Map<String, AttributeValue> expressionValues = Map.of(
                ":email", AttributeValue.builder().s(email).build(),
                ":sk", AttributeValue.builder().s("CLIENT").build()
        );

        QueryRequest request = QueryRequest.builder()
                .tableName(TABLE_NAME)
                .indexName(GSI1_INDEX)
                .keyConditionExpression("GSI1PK = :email AND GSI1SK = :sk")
                .expressionAttributeValues(expressionValues)
                .build();

        QueryResponse response = dynamoDbClient.query(request);
        if (response.items().isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(mapToClient(response.items().getFirst()));
    }

    @Override
    public void save(Client client) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("PK", AttributeValue.builder().s("CLIENT#" + client.getId()).build());
        item.put("SK", AttributeValue.builder().s("PROFILE").build());
        item.put("entityType", AttributeValue.builder().s("CLIENT").build());
        item.put("name", AttributeValue.builder().s(client.getName()).build());
        item.put("email", AttributeValue.builder().s(client.getEmail()).build());
        item.put("phone", AttributeValue.builder().s(client.getPhone()).build());
        item.put("balance", AttributeValue.builder().n(client.getBalance().toPlainString()).build());
        item.put("passwordHash", AttributeValue.builder().s(client.getPasswordHash()).build());
        item.put("role", AttributeValue.builder().s(client.getRole()).build());
        item.put("GSI1PK", AttributeValue.builder().s(client.getEmail()).build());
        item.put("GSI1SK", AttributeValue.builder().s("CLIENT").build());

        PutItemRequest request = PutItemRequest.builder()
                .tableName(TABLE_NAME)
                .item(item)
                .build();

        dynamoDbClient.putItem(request);
    }

    @Override
    public void updateBalance(String clientId, BigDecimal newBalance) {
        Map<String, AttributeValue> key = Map.of(
                "PK", AttributeValue.builder().s("CLIENT#" + clientId).build(),
                "SK", AttributeValue.builder().s("PROFILE").build()
        );

        UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName(TABLE_NAME)
                .key(key)
                .updateExpression("SET #bal = :balance")
                .expressionAttributeNames(Map.of("#bal", "balance"))
                .expressionAttributeValues(Map.of(
                        ":balance", AttributeValue.builder().n(newBalance.toPlainString()).build()
                ))
                .build();

        dynamoDbClient.updateItem(request);
    }

    private Client mapToClient(Map<String, AttributeValue> item) {
        String pk = item.get("PK").s();
        String clientId = pk.replace("CLIENT#", "");

        return Client.builder()
                .id(clientId)
                .name(item.get("name").s())
                .email(item.get("email").s())
                .phone(item.get("phone").s())
                .balance(new BigDecimal(item.get("balance").n()))
                .passwordHash(item.get("passwordHash").s())
                .role(item.get("role").s())
                .build();
    }
}
