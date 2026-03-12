package com.pruebatecnica.btgpactual.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.ResourceInUseException;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.VerifyEmailIdentityRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class SeedDataConfig implements CommandLineRunner {

    private static final String TABLE_NAME = "BtgPactualTable";

    private final DynamoDbClient dynamoDbClient;
    private final SesClient sesClient;

    @Value("${aws.localstack.endpoint:}")
    private String localstackEndpoint;

    @Override
    public void run(String... args) {
        try {
            createTableIfNotExists();
            seedFunds();
            verifySesIdentity();
        } catch (Exception e) {
            log.warn("No se pudo ejecutar el seed: {}", e.getMessage());
        }
    }

    private void verifySesIdentity() {
        if (localstackEndpoint == null || localstackEndpoint.isBlank()) {
            return;
        }
        try {
            sesClient.verifyEmailIdentity(VerifyEmailIdentityRequest.builder()
                    .emailAddress("noreply@btgpactual.com")
                    .build());
            log.info("Identidad SES verificada en LocalStack: noreply@btgpactual.com");
        } catch (Exception e) {
            log.warn("No se pudo verificar identidad SES: {}", e.getMessage());
        }
    }

    private void createTableIfNotExists() {
        try {
            Projection allProjection = Projection.builder()
                    .projectionType(ProjectionType.ALL)
                    .build();

            CreateTableRequest request = CreateTableRequest.builder()
                    .tableName(TABLE_NAME)
                    .billingMode(BillingMode.PAY_PER_REQUEST)
                    .attributeDefinitions(
                            AttributeDefinition.builder().attributeName("PK").attributeType(ScalarAttributeType.S).build(),
                            AttributeDefinition.builder().attributeName("SK").attributeType(ScalarAttributeType.S).build(),
                            AttributeDefinition.builder().attributeName("GSI1PK").attributeType(ScalarAttributeType.S).build(),
                            AttributeDefinition.builder().attributeName("GSI1SK").attributeType(ScalarAttributeType.S).build(),
                            AttributeDefinition.builder().attributeName("GSI2PK").attributeType(ScalarAttributeType.S).build(),
                            AttributeDefinition.builder().attributeName("GSI2SK").attributeType(ScalarAttributeType.S).build()
                    )
                    .keySchema(
                            KeySchemaElement.builder().attributeName("PK").keyType(KeyType.HASH).build(),
                            KeySchemaElement.builder().attributeName("SK").keyType(KeyType.RANGE).build()
                    )
                    .globalSecondaryIndexes(
                            GlobalSecondaryIndex.builder()
                                    .indexName("GSI1-Email-Index")
                                    .keySchema(
                                            KeySchemaElement.builder().attributeName("GSI1PK").keyType(KeyType.HASH).build(),
                                            KeySchemaElement.builder().attributeName("GSI1SK").keyType(KeyType.RANGE).build()
                                    )
                                    .projection(allProjection)
                                    .build(),
                            GlobalSecondaryIndex.builder()
                                    .indexName("GSI2-ClientFund-Index")
                                    .keySchema(
                                            KeySchemaElement.builder().attributeName("GSI2PK").keyType(KeyType.HASH).build(),
                                            KeySchemaElement.builder().attributeName("GSI2SK").keyType(KeyType.RANGE).build()
                                    )
                                    .projection(allProjection)
                                    .build()
                    )
                    .build();

            dynamoDbClient.createTable(request);
            log.info("Tabla {} creada exitosamente", TABLE_NAME);
        } catch (ResourceInUseException e) {
            log.info("Tabla {} ya existe", TABLE_NAME);
        }
    }

    private void seedFunds() {
        List<Map<String, String>> funds = List.of(
                Map.of("id", "1", "name", "FPV_BTG_PACTUAL_RECAUDADORA", "minimumAmount", "75000", "category", "FPV"),
                Map.of("id", "2", "name", "FPV_BTG_PACTUAL_ECOPETROL", "minimumAmount", "125000", "category", "FPV"),
                Map.of("id", "3", "name", "DEUDAPRIVADA", "minimumAmount", "50000", "category", "FIC"),
                Map.of("id", "4", "name", "FDO-ACCIONES", "minimumAmount", "250000", "category", "FIC"),
                Map.of("id", "5", "name", "FPV_BTG_PACTUAL_DINAMICA", "minimumAmount", "100000", "category", "FPV")
        );

        for (Map<String, String> fund : funds) {
            String fundId = fund.get("id");

            Map<String, AttributeValue> key = Map.of(
                    "PK", AttributeValue.builder().s("FUND").build(),
                    "SK", AttributeValue.builder().s("FUND#" + fundId).build()
            );

            var existing = dynamoDbClient.getItem(GetItemRequest.builder()
                    .tableName(TABLE_NAME)
                    .key(key)
                    .build()).item();

            if (existing == null || existing.isEmpty()) {
                Map<String, AttributeValue> item = new HashMap<>();
                item.put("PK", AttributeValue.builder().s("FUND").build());
                item.put("SK", AttributeValue.builder().s("FUND#" + fundId).build());
                item.put("entityType", AttributeValue.builder().s("FUND").build());
                item.put("name", AttributeValue.builder().s(fund.get("name")).build());
                item.put("minimumAmount", AttributeValue.builder().n(fund.get("minimumAmount")).build());
                item.put("category", AttributeValue.builder().s(fund.get("category")).build());

                dynamoDbClient.putItem(PutItemRequest.builder()
                        .tableName(TABLE_NAME)
                        .item(item)
                        .build());

                log.info("Fondo sembrado: {} - {}", fundId, fund.get("name"));
            }
        }

        log.info("Seed de fondos completado");
    }
}
