@echo off
REM Script para crear la tabla BtgPactualTable en DynamoDB Local
REM Requiere AWS CLI instalado: https://aws.amazon.com/cli/

echo Creando tabla BtgPactualTable en DynamoDB Local...

aws dynamodb create-table ^
    --table-name BtgPactualTable ^
    --attribute-definitions ^
        AttributeName=PK,AttributeType=S ^
        AttributeName=SK,AttributeType=S ^
        AttributeName=GSI1PK,AttributeType=S ^
        AttributeName=GSI1SK,AttributeType=S ^
        AttributeName=GSI2PK,AttributeType=S ^
        AttributeName=GSI2SK,AttributeType=S ^
    --key-schema ^
        AttributeName=PK,KeyType=HASH ^
        AttributeName=SK,KeyType=RANGE ^
    --global-secondary-indexes ^
        "[{\"IndexName\":\"GSI1-Email-Index\",\"KeySchema\":[{\"AttributeName\":\"GSI1PK\",\"KeyType\":\"HASH\"},{\"AttributeName\":\"GSI1SK\",\"KeyType\":\"RANGE\"}],\"Projection\":{\"ProjectionType\":\"ALL\"}},{\"IndexName\":\"GSI2-ClientFund-Index\",\"KeySchema\":[{\"AttributeName\":\"GSI2PK\",\"KeyType\":\"HASH\"},{\"AttributeName\":\"GSI2SK\",\"KeyType\":\"RANGE\"}],\"Projection\":{\"ProjectionType\":\"ALL\"}}]" ^
    --billing-mode PAY_PER_REQUEST ^
    --endpoint-url http://localhost:8000 ^
    --region us-east-1

echo.
echo Verificando tabla creada...
aws dynamodb list-tables --endpoint-url http://localhost:8000 --region us-east-1

echo.
echo Tabla creada exitosamente!
pause
