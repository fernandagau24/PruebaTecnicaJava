package com.pruebatecnica.btgpactual.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.sns.SnsClient;

import java.net.URI;

@Configuration
public class AwsConfig {

    @Value("${aws.region}")
    private String awsRegion;

    @Value("${aws.dynamodb.endpoint:}")
    private String dynamoDbEndpoint;

    @Value("${aws.localstack.endpoint:}")
    private String localstackEndpoint;

    private AwsCredentialsProvider localCredentials() {
        return StaticCredentialsProvider.create(
                AwsBasicCredentials.create("local", "local"));
    }

    private boolean isLocal() {
        return dynamoDbEndpoint != null && !dynamoDbEndpoint.isBlank();
    }

    @Bean
    public DynamoDbClient dynamoDbClient() {
        var builder = DynamoDbClient.builder()
                .region(Region.of(awsRegion));

        if (isLocal()) {
            builder.endpointOverride(URI.create(dynamoDbEndpoint))
                    .credentialsProvider(localCredentials());
        } else {
            builder.credentialsProvider(DefaultCredentialsProvider.create());
        }

        return builder.build();
    }

    @Bean
    public SesClient sesClient() {
        var builder = SesClient.builder()
                .region(Region.of(awsRegion));

        if (localstackEndpoint != null && !localstackEndpoint.isBlank()) {
            builder.endpointOverride(URI.create(localstackEndpoint))
                    .credentialsProvider(localCredentials());
        } else if (isLocal()) {
            builder.credentialsProvider(localCredentials());
        } else {
            builder.credentialsProvider(DefaultCredentialsProvider.create());
        }

        return builder.build();
    }

    @Bean
    public SnsClient snsClient() {
        var builder = SnsClient.builder()
                .region(Region.of(awsRegion));

        if (localstackEndpoint != null && !localstackEndpoint.isBlank()) {
            builder.endpointOverride(URI.create(localstackEndpoint))
                    .credentialsProvider(localCredentials());
        } else if (isLocal()) {
            builder.credentialsProvider(localCredentials());
        } else {
            builder.credentialsProvider(DefaultCredentialsProvider.create());
        }

        return builder
                .build();
    }
}
