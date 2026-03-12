# BTG Pactual - Plataforma de Fondos de Inversión

API REST para gestión de fondos de inversión, permitiendo a los clientes suscribirse, cancelar y consultar sus fondos sin necesidad de un asesor.

## Stack Tecnológico

- **Java 25** + **Spring Boot 4.0.3**
- **AWS DynamoDB** (NoSQL - Single Table Design)
- **AWS SES** (notificaciones email) + **AWS SNS** (notificaciones SMS)
- **JWT** (autenticación stateless) + **BCrypt** (encriptación de contraseñas)
- **Spring Security** (autorización por roles)
- **JUnit 5 + Mockito** (pruebas unitarias)
- **SpringDoc OpenAPI** (documentación Swagger)

## Arquitectura

```
com.pruebatecnica.btgpactual/
├── config/          # Configuración AWS, Security, Seed data
├── controller/      # Controladores REST
├── dto/
│   ├── request/     # DTOs de entrada (RegisterRequest, SubscriptionRequest, etc.)
│   └── response/    # DTOs de salida (LoginResponse, FundResponse, etc.)
├── exception/       # Excepciones + GlobalExceptionHandler
├── model/           # Entidades (Client, Fund, Subscription, Transaction)
├── repository/      # Interfaces e implementaciones DynamoDB
│   └── impl/
├── security/        # JWT Filter + Token Provider
└── service/         # Lógica de negocio
    └── impl/        # Implementaciones (Auth, Fund, Subscription, Transaction, Notification)
```

### Modelo de datos (DynamoDB - Single Table)

| Entidad       | PK                  | SK                   | GSI1PK    | GSI1SK   | GSI2PK                         | GSI2SK   |
|---------------|---------------------|----------------------|-----------|----------|---------------------------------|----------|
| Client        | CLIENT#\{id}        | PROFILE              | \{email}  | CLIENT   | -                               | -        |
| Fund          | FUND                | FUND#\{id}           | -         | -        | -                               | -        |
| Subscription  | CLIENT#\{clientId}  | SUB#\{id}            | -         | -        | CLIENT#\{clientId}#FUND#\{fundId} | \{status} |
| Transaction   | CLIENT#\{clientId}  | TXN#\{id}            | -         | -        | -                               | -        |

**GSIs:**
- `GSI1-Email-Index`: búsqueda de clientes por email (login)
- `GSI2-ClientFund-Index`: validación de suscripción activa por cliente y fondo

## Requisitos Previos

- Java 25+
- Maven 3.9+
- Docker Desktop

## Setup Local

### 1. Levantar DynamoDB Local

```bash
cd btgpactual
docker compose up -d
```

### 2. Ejecutar la aplicación

```bash
./mvnw spring-boot:run
```

> La aplicación crea la tabla `BtgPactualTable` automáticamente al iniciar y siembra los 5 fondos.

### 3. Ejecutar pruebas

```bash
./mvnw test
```

## Endpoints

### Autenticación (público)

| Método | Endpoint             | Descripción          |
|--------|----------------------|----------------------|
| POST   | `/api/auth/register` | Registrar usuario    |
| POST   | `/api/auth/login`    | Iniciar sesión       |

### Fondos (requiere token)

| Método | Endpoint     | Descripción              |
|--------|--------------|--------------------------|
| GET    | `/api/funds` | Listar fondos disponibles |

### Suscripciones (requiere token)

| Método | Endpoint                                | Descripción                    |
|--------|-----------------------------------------|--------------------------------|
| POST   | `/api/subscriptions`                    | Suscribirse a un fondo         |
| POST   | `/api/subscriptions/{subscriptionId}/cancel` | Cancelar una suscripción  |
| GET    | `/api/subscriptions`                    | Ver suscripciones activas      |

### Transacciones (requiere token)

| Método | Endpoint            | Descripción                  |
|--------|---------------------|------------------------------|
| GET    | `/api/transactions` | Historial de transacciones   |

## Ejemplos de Uso

### Registrar usuario
```bash
POST /api/auth/register
{
  "name": "Juan Pérez",
  "email": "juan@example.com",
  "phone": "+573001234567",
  "password": "Password123",
  "notificationPreference": "EMAIL"
}
```

### Login
```bash
POST /api/auth/login
{
  "email": "juan@example.com",
  "password": "Password123"
}
```

### Suscribirse a un fondo
```bash
POST /api/subscriptions
Authorization: Bearer <token>
{
  "fundId": "3",
  "notificationPreference": "EMAIL"
}
```

La respuesta incluye el detalle de la notificación simulada:
```json
{
  "subscriptionId": "sub-xxx",
  "fundId": "3",
  "fundName": "DEUDAPRIVADA",
  "status": "ACTIVA",
  "amount": 50000,
  "createdAt": "2026-03-11T21:00:00",
  "notification": {
    "channel": "EMAIL",
    "destination": "juan@example.com",
    "message": "Suscripción exitosa al fondo DEUDAPRIVADA por COP $50000",
    "sent": true
  }
}
```

> **Nota:** `notificationPreference` acepta `EMAIL` (AWS SES) o `SMS` (AWS SNS). En ambos casos la respuesta muestra el canal, destino y estado del envío.

### Cancelar suscripción
```bash
POST /api/subscriptions/{subscriptionId}/cancel
Authorization: Bearer <token>
```

## Fondos Disponibles

| ID | Nombre                        | Monto Mínimo   | Categoría |
|----|-------------------------------|-----------------|-----------|
| 1  | FPV_BTG_PACTUAL_RECAUDADORA   | COP $75.000     | FPV       |
| 2  | FPV_BTG_PACTUAL_ECOPETROL     | COP $125.000    | FPV       |
| 3  | DEUDAPRIVADA                  | COP $50.000     | FIC       |
| 4  | FDO-ACCIONES                  | COP $250.000    | FIC       |
| 5  | FPV_BTG_PACTUAL_DINAMICA      | COP $100.000    | FPV       |

## Reglas de Negocio

- Monto inicial del cliente: **COP $500.000**
- Cada transacción tiene un **identificador único** (UUID)
- Cada fondo tiene un **monto mínimo de vinculación**
- Al cancelar una suscripción, el valor se **retorna al saldo** del cliente
- Si no hay saldo suficiente: *"No tiene saldo disponible para vincularse al fondo \<Nombre\>"*
- Notificaciones por **email (SES)** o **SMS/Phone (SNS)** según preferencia, con resultado visible en la respuesta de suscripción (fire-and-forget: si falla, la suscripción no se revierte)

## Seguridad

- **Autenticación**: JWT stateless con expiración configurable
- **Autorización**: Roles (`ROLE_CLIENT`) verificados por Spring Security
- **Encriptación**: Contraseñas con BCrypt
- **CSRF deshabilitado**: API stateless, no usa cookies de sesión

## Documentación API (Swagger)

Con la aplicación corriendo: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

## Despliegue AWS (CloudFormation)

El archivo `template.yaml` define la infraestructura:
- Tabla DynamoDB con GSIs
- IAM Role con permisos para DynamoDB, SES y SNS

```bash
aws cloudformation deploy \
  --template-file template.yaml \
  --stack-name btgpactual-dev \
  --parameter-overrides Environment=dev JwtSecret=<secret> \
  --capabilities CAPABILITY_NAMED_IAM
```
