# BTG Pactual - Fondos de Inversión - Estándares de Código 📝

## 📋 **Información General**

### Propósito del Documento

Este documento define los estándares de código obligatorios y recomendados para el desarrollo en **BTG Pactual - Gestión de Fondos de Inversión**. Estos estándares garantizan consistencia, legibilidad y mantenibilidad del código.

**Audiencia**: Desarrolladores, Code Reviewers  
**Última Actualización**: 2026-03-11  
**Estado**: Activo

### Stack Tecnológico del Proyecto

| Tecnología | Versión | Propósito |
|---|---|---|
| Java | 25 | Lenguaje principal |
| Spring Boot | 4.0.3 | Framework backend |
| Spring Web MVC | 4.0.3 | API REST |
| AWS DynamoDB | SDK v2 | Persistencia NoSQL |
| AWS SES | SDK v2 | Notificaciones email |
| AWS SNS | SDK v2 | Notificaciones SMS |
| Lombok | Última estable | Reducción de boilerplate |
| JUnit 5 | Incluido en Spring Boot | Pruebas unitarias |
| Mockito | Incluido en Spring Boot | Dobles de test |
| Maven | Wrapper incluido | Build y gestión de dependencias |
| JWT (jjwt/Spring Security) | Compatible con SB 4.0.3 | Autenticación |
| BCrypt | Spring Security | Encriptación de contraseñas |

---

## 🚨 **Estándares Obligatorios**

### 1. Nomenclatura

#### Variables y Métodos

Usar **camelCase** para variables locales, parámetros y métodos. Los nombres deben ser descriptivos y reveladores de intención.

```java
// ✅ CORRECTO
private BigDecimal clientBalance;
private String notificationPreference;

public Subscription createSubscription(String clientId, String fundId) { ... }
public Transaction registerCancellation(Subscription subscription) { ... }
public BigDecimal calculateAvailableBalance(Client client) { ... }

// ❌ INCORRECTO
private BigDecimal bal;
private String pref;

public Subscription create(String c, String f) { ... }
public Transaction reg(Subscription s) { ... }
```

#### Constantes

Usar **UPPER_SNAKE_CASE** para constantes (`static final`).

```java
// ✅ CORRECTO
public static final String SUBSCRIPTION_STATUS_ACTIVE = "ACTIVA";
public static final String SUBSCRIPTION_STATUS_CANCELLED = "CANCELADA";
public static final String TRANSACTION_TYPE_OPENING = "APERTURA";
public static final String TRANSACTION_TYPE_CANCELLATION = "CANCELACION";
public static final String ROLE_CLIENT = "ROLE_CLIENT";

// ❌ INCORRECTO
public static final String active = "ACTIVA";
public static final String StatusActive = "ACTIVA";
```

#### Clases e Interfaces

Usar **PascalCase**. Las clases deben ser sustantivos descriptivos. Las interfaces no llevan prefijo `I`.

```java
// ✅ CORRECTO
public class SubscriptionService { ... }
public class ClientRepository { ... }
public interface NotificationService { ... }
public class EmailNotificationService implements NotificationService { ... }
public class SmsNotificationService implements NotificationService { ... }

// ❌ INCORRECTO
public class subscriptionService { ... }
public class ClientRepo { ... }
public interface INotificationService { ... }  // No usar prefijo "I"
```

#### Paquetes

Usar **lowercase** separado por puntos. Organizado por capa funcional.

```java
// ✅ CORRECTO
com.pruebatecnica.btgpactual.controller
com.pruebatecnica.btgpactual.service
com.pruebatecnica.btgpactual.repository
com.pruebatecnica.btgpactual.model
com.pruebatecnica.btgpactual.dto
com.pruebatecnica.btgpactual.config
com.pruebatecnica.btgpactual.exception
com.pruebatecnica.btgpactual.security

// ❌ INCORRECTO
com.pruebatecnica.btgpactual.Controllers
com.pruebatecnica.btgpactual.svc
com.pruebatecnica.btgpactual.repo
```

#### Archivos y Directorios

```bash
# ✅ CORRECTO - Estructura de paquetes del proyecto
src/main/java/com/pruebatecnica/btgpactual/
├── BtgpactualApplication.java
├── config/
│   ├── DynamoDbConfig.java
│   ├── SecurityConfig.java
│   └── SeedDataConfig.java
├── controller/
│   ├── AuthController.java
│   ├── FundController.java
│   └── SubscriptionController.java
├── dto/
│   ├── request/
│   │   ├── LoginRequest.java
│   │   └── SubscriptionRequest.java
│   └── response/
│       ├── LoginResponse.java
│       ├── SubscriptionResponse.java
│       ├── TransactionResponse.java
│       └── ErrorResponse.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── InsufficientBalanceException.java
│   ├── DuplicateSubscriptionException.java
│   └── ResourceNotFoundException.java
├── model/
│   ├── Client.java
│   ├── Fund.java
│   ├── Subscription.java
│   └── Transaction.java
├── repository/
│   ├── ClientRepository.java
│   ├── FundRepository.java
│   ├── SubscriptionRepository.java
│   └── TransactionRepository.java
├── security/
│   ├── JwtTokenProvider.java
│   ├── JwtAuthenticationFilter.java
│   └── CustomUserDetailsService.java
└── service/
    ├── AuthService.java
    ├── FundService.java
    ├── SubscriptionService.java
    ├── NotificationService.java              # Interfaz (Strategy)
    ├── EmailNotificationService.java
    └── SmsNotificationService.java

# ❌ INCORRECTO
src/main/java/com/pruebatecnica/btgpactual/
├── ctrl/
├── svc/
├── repo/
```

### 2. Estructura de Código

#### Organización de Imports

```java
// ✅ CORRECTO - Orden de imports
// 1. Paquetes del propio proyecto
import com.pruebatecnica.btgpactual.model.Client;
import com.pruebatecnica.btgpactual.repository.ClientRepository;

// 2. Frameworks (Spring, AWS SDK)
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

// 3. Librerías de terceros
import lombok.RequiredArgsConstructor;
import io.jsonwebtoken.Jwts;

// 4. Java standard library
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// ❌ INCORRECTO - Imports wildcard
import java.util.*;
import org.springframework.web.bind.annotation.*;
```

**Regla**: Nunca usar imports wildcard (`*`). Siempre importar clases específicas.

#### Anotaciones de Lombok Permitidas

```java
// ✅ PERMITIDO - Anotaciones Lombok aprobadas
@Data                    // Solo en DTOs (Request/Response)
@Builder                 // En DTOs y modelos
@NoArgsConstructor       // Donde sea requerido por frameworks
@AllArgsConstructor      // En conjunto con @Builder
@RequiredArgsConstructor // En Services y Controllers (inyección por constructor)
@Getter / @Setter        // En modelos de DynamoDB
@Slf4j                   // Para logging

// ❌ PROHIBIDO
@ToString    // en entidades con datos sensibles (Client con password)
@EqualsAndHashCode(callSuper = false)  // sin análisis previo
```

#### Estructura de Clases Service

```java
// ✅ CORRECTO - Estructura estándar de un Service
@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    // 1. Dependencias inyectadas (final, inyección por constructor vía Lombok)
    private final SubscriptionRepository subscriptionRepository;
    private final ClientRepository clientRepository;
    private final FundRepository fundRepository;
    private final NotificationService notificationService;

    // 2. Métodos públicos (API del servicio)
    public SubscriptionResponse subscribe(String clientId, SubscriptionRequest request) {
        // Validaciones
        Client client = clientRepository.findById(clientId)
            .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));

        Fund fund = fundRepository.findById(request.getFundId())
            .orElseThrow(() -> new ResourceNotFoundException("Fondo no encontrado"));

        validateSubscription(client, fund);

        // Lógica de negocio
        Subscription subscription = createActiveSubscription(client, fund);
        Transaction transaction = registerOpeningTransaction(subscription);
        updateClientBalance(client, fund.getMinimumAmount());

        // Notificación fire-and-forget
        sendNotificationSafely(client, fund, request.getNotificationPreference());

        return buildResponse(subscription, transaction);
    }

    // 3. Métodos privados (helpers internos)
    private void validateSubscription(Client client, Fund fund) { ... }
    private Subscription createActiveSubscription(Client client, Fund fund) { ... }
    private Transaction registerOpeningTransaction(Subscription subscription) { ... }
    private void updateClientBalance(Client client, BigDecimal amount) { ... }
    private void sendNotificationSafely(Client client, Fund fund, String preference) { ... }
}

// ❌ INCORRECTO - Inyección por campo
@Service
public class SubscriptionService {
    @Autowired
    private SubscriptionRepository subscriptionRepository; // NO usar @Autowired en campos
}
```

#### Estructura de Clases Controller

```java
// ✅ CORRECTO - Estructura estándar de un Controller
@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    public ResponseEntity<SubscriptionResponse> subscribe(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SubscriptionRequest request) {

        SubscriptionResponse response = subscriptionService.subscribe(
            userDetails.getUsername(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{subscriptionId}/cancel")
    public ResponseEntity<CancellationResponse> cancel(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String subscriptionId) {

        CancellationResponse response = subscriptionService.cancel(
            userDetails.getUsername(), subscriptionId);

        return ResponseEntity.ok(response);
    }
}

// ❌ INCORRECTO - Lógica de negocio en controller
@RestController
public class SubscriptionController {
    @PostMapping("/api/subscriptions")
    public ResponseEntity<?> subscribe(@RequestBody Map<String, Object> body) {
        // Lógica de negocio directamente en el controller → PROHIBIDO
        BigDecimal balance = clientRepo.findById(...)...;
        if (balance.compareTo(...) < 0) { ... }
    }
}
```

### 3. Manejo de Errores

#### Excepciones Personalizadas

```java
// ✅ CORRECTO - Excepciones de dominio específicas
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String fundName) {
        super("No tiene saldo disponible para vincularse al fondo " + fundName);
    }
}

public class DuplicateSubscriptionException extends RuntimeException {
    public DuplicateSubscriptionException(String fundName) {
        super("Ya existe una suscripción activa al fondo " + fundName);
    }
}

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

#### Handler Global de Excepciones

```java
// ✅ CORRECTO - Handler centralizado
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientBalance(InsufficientBalanceException ex) {
        log.warn("Saldo insuficiente: {}", ex.getMessage());
        return ResponseEntity.badRequest()
            .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        log.error("Error no controlado: ", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse(500, "Error interno del servidor", LocalDateTime.now()));
    }
}

// ❌ INCORRECTO - Try-catch en cada controller
@PostMapping
public ResponseEntity<?> subscribe(...) {
    try {
        ...
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(e.getMessage()); // NO
    }
}
```

#### Respuesta de Error Estandarizada

```java
// ✅ CORRECTO - DTO de error estándar
@Data
@Builder
@AllArgsConstructor
public class ErrorResponse {
    private int status;
    private String message;
    private LocalDateTime timestamp;
}
```

### 4. Restricciones Arquitectónicas de Codificación

#### Respeto de Capas y Responsabilidades

El proyecto sigue una **arquitectura en capas** estricta:

```
Controller → Service → Repository → DynamoDB
     ↓           ↓           ↓
   DTOs      Modelos    Entidades DynamoDB
```

**Reglas de dependencia entre capas:**

| Capa | Puede acceder a | NO puede acceder a |
|---|---|---|
| `controller` | `service`, `dto`, `exception` | `repository`, `model` directamente |
| `service` | `repository`, `model`, `dto`, `exception` | `controller`, `config` |
| `repository` | `model`, AWS SDK DynamoDB | `service`, `controller`, `dto` |
| `config` | Cualquier capa (configuración transversal) | — |
| `security` | `service`, `model`, JWT libs | `controller`, `repository` directamente |
| `exception` | Ninguna (son POJOs) | — |

```java
// ✅ CORRECTO - Controller delega a Service, retorna DTO
@RestController
@RequestMapping("/api/funds")
@RequiredArgsConstructor
public class FundController {
    private final FundService fundService;

    @GetMapping
    public ResponseEntity<List<FundResponse>> listFunds() {
        return ResponseEntity.ok(fundService.getAllFunds());
    }
}

// ❌ INCORRECTO - Controller accede directamente a Repository
@RestController
public class FundController {
    @Autowired
    private FundRepository fundRepository; // PROHIBIDO: Controller → Repository
}
```

#### Patrón Strategy para Notificaciones

```java
// ✅ CORRECTO - Interfaz abstraída (Open/Closed Principle)
public interface NotificationService {
    void send(Client client, Fund fund, BigDecimal amount);
    String getChannel();
}

@Service
public class EmailNotificationService implements NotificationService {
    @Override
    public void send(Client client, Fund fund, BigDecimal amount) {
        // Envío vía AWS SES
    }

    @Override
    public String getChannel() {
        return "EMAIL";
    }
}

@Service
public class SmsNotificationService implements NotificationService {
    @Override
    public void send(Client client, Fund fund, BigDecimal amount) {
        // Envío vía AWS SNS
    }

    @Override
    public String getChannel() {
        return "SMS";
    }
}

// ❌ INCORRECTO - Switch/if-else para seleccionar canal
public void sendNotification(String channel, Client client, Fund fund) {
    if (channel.equals("EMAIL")) {
        // enviar email directamente
    } else if (channel.equals("SMS")) {
        // enviar sms directamente
    }
}
```

#### Fire-and-Forget para Notificaciones

```java
// ✅ CORRECTO - Notificación no bloquea ni revierte la suscripción
private void sendNotificationSafely(Client client, Fund fund, String preference) {
    try {
        NotificationService service = resolveNotificationService(preference);
        service.send(client, fund, fund.getMinimumAmount());
        log.info("Notificación enviada por {} al cliente {}", preference, client.getId());
    } catch (Exception e) {
        log.error("Error enviando notificación por {} al cliente {}: {}",
            preference, client.getId(), e.getMessage());
        // NO relanzar la excepción - la suscripción ya fue exitosa
    }
}

// ❌ INCORRECTO - Notificación que revierte la operación
private void sendNotification(Client client, Fund fund, String preference) {
    notificationService.send(client, fund, fund.getMinimumAmount());
    // Si falla, la excepción sube y revierte la suscripción → PROHIBIDO
}
```

#### Inyección de Dependencias

```java
// ✅ CORRECTO - Inyección por constructor (vía @RequiredArgsConstructor de Lombok)
@Service
@RequiredArgsConstructor
public class SubscriptionService {
    private final ClientRepository clientRepository;    // final + constructor
    private final FundRepository fundRepository;        // final + constructor
}

// ❌ INCORRECTO - Inyección por campo
@Service
public class SubscriptionService {
    @Autowired
    private ClientRepository clientRepository;  // PROHIBIDO
}
```

### 5. Pruebas Unitarias Obligatorias

#### Uso Obligatorio de Test Data Builder y Patrón 3A (Arrange-Act-Assert)

Todas las pruebas unitarias **DEBEN** seguir:
1. **Patrón 3A (Arrange-Act-Assert)**: Separación clara con comentarios `// Arrange`, `// Act`, `// Assert`
2. **Test Data Builder**: Construcción de datos de prueba mediante builders fluidos
3. **Nomenclatura descriptiva**: `should_[resultado]_when_[condición]`

```java
// ✅ OBLIGATORIO - Test Data Builder + Patrón 3A

// 1. Definir Test Data Builders en paquete de test
public class ClientTestDataBuilder {

    private String id = UUID.randomUUID().toString();
    private String name = "Juan Pérez";
    private String email = "juan@example.com";
    private String phone = "+573001234567";
    private BigDecimal balance = new BigDecimal("500000");
    private String passwordHash = "$2a$10$hashedPassword";

    public ClientTestDataBuilder withId(String id) {
        this.id = id;
        return this;
    }

    public ClientTestDataBuilder withBalance(BigDecimal balance) {
        this.balance = balance;
        return this;
    }

    public ClientTestDataBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public ClientTestDataBuilder withPhone(String phone) {
        this.phone = phone;
        return this;
    }

    public Client build() {
        Client client = new Client();
        client.setId(id);
        client.setName(name);
        client.setEmail(email);
        client.setPhone(phone);
        client.setBalance(balance);
        client.setPasswordHash(passwordHash);
        return client;
    }
}

public class FundTestDataBuilder {

    private String id = "3";
    private String name = "DEUDAPRIVADA";
    private BigDecimal minimumAmount = new BigDecimal("50000");
    private String category = "FIC";

    public FundTestDataBuilder withId(String id) {
        this.id = id;
        return this;
    }

    public FundTestDataBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public FundTestDataBuilder withMinimumAmount(BigDecimal minimumAmount) {
        this.minimumAmount = minimumAmount;
        return this;
    }

    public Fund build() {
        Fund fund = new Fund();
        fund.setId(id);
        fund.setName(name);
        fund.setMinimumAmount(minimumAmount);
        fund.setCategory(category);
        return fund;
    }
}

// 2. Usar en pruebas con patrón 3A
@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private FundRepository fundRepository;
    @Mock
    private SubscriptionRepository subscriptionRepository;
    @Mock
    private NotificationService emailNotificationService;

    @InjectMocks
    private SubscriptionService subscriptionService;

    @Test
    void should_createSubscription_when_clientHasSufficientBalance() {
        // Arrange
        Client client = new ClientTestDataBuilder()
            .withId("client-001")
            .withBalance(new BigDecimal("500000"))
            .build();

        Fund fund = new FundTestDataBuilder()
            .withId("3")
            .withName("DEUDAPRIVADA")
            .withMinimumAmount(new BigDecimal("50000"))
            .build();

        when(clientRepository.findById("client-001")).thenReturn(Optional.of(client));
        when(fundRepository.findById("3")).thenReturn(Optional.of(fund));
        when(subscriptionRepository.findActiveByClientAndFund("client-001", "3"))
            .thenReturn(Optional.empty());

        SubscriptionRequest request = new SubscriptionRequest("3", "EMAIL");

        // Act
        SubscriptionResponse response = subscriptionService.subscribe("client-001", request);

        // Assert
        assertNotNull(response);
        assertEquals("ACTIVA", response.getStatus());
        assertEquals(new BigDecimal("450000"), client.getBalance());
        verify(subscriptionRepository).save(any(Subscription.class));
    }

    @Test
    void should_throwInsufficientBalanceException_when_clientBalanceBelowMinimum() {
        // Arrange
        Client client = new ClientTestDataBuilder()
            .withBalance(new BigDecimal("100000"))
            .build();

        Fund fund = new FundTestDataBuilder()
            .withName("FDO-ACCIONES")
            .withMinimumAmount(new BigDecimal("250000"))
            .build();

        when(clientRepository.findById(any())).thenReturn(Optional.of(client));
        when(fundRepository.findById(any())).thenReturn(Optional.of(fund));

        SubscriptionRequest request = new SubscriptionRequest("4", "EMAIL");

        // Act & Assert
        InsufficientBalanceException exception = assertThrows(
            InsufficientBalanceException.class,
            () -> subscriptionService.subscribe(client.getId(), request)
        );

        assertTrue(exception.getMessage().contains("FDO-ACCIONES"));
    }

    @Test
    void should_throwDuplicateSubscriptionException_when_activeSubscriptionExists() {
        // Arrange
        Client client = new ClientTestDataBuilder()
            .withId("client-001")
            .build();

        Fund fund = new FundTestDataBuilder()
            .withId("1")
            .withName("FPV_BTG_PACTUAL_RECAUDADORA")
            .build();

        Subscription existingSubscription = new SubscriptionTestDataBuilder()
            .withClientId("client-001")
            .withFundId("1")
            .withStatus("ACTIVA")
            .build();

        when(clientRepository.findById("client-001")).thenReturn(Optional.of(client));
        when(fundRepository.findById("1")).thenReturn(Optional.of(fund));
        when(subscriptionRepository.findActiveByClientAndFund("client-001", "1"))
            .thenReturn(Optional.of(existingSubscription));

        SubscriptionRequest request = new SubscriptionRequest("1", "SMS");

        // Act & Assert
        assertThrows(
            DuplicateSubscriptionException.class,
            () -> subscriptionService.subscribe("client-001", request)
        );
    }
}

// ❌ INCORRECTO - Sin Test Data Builder, sin patrón 3A
@Test
void testSubscription() {
    Client c = new Client();
    c.setId("1");
    c.setBalance(new BigDecimal("500000"));
    Fund f = new Fund();
    f.setId("3");
    f.setMinimumAmount(new BigDecimal("50000"));
    when(clientRepository.findById("1")).thenReturn(Optional.of(c));
    when(fundRepository.findById("3")).thenReturn(Optional.of(f));
    SubscriptionResponse r = subscriptionService.subscribe("1", new SubscriptionRequest("3", "EMAIL"));
    assertNotNull(r);
}
```

#### Organización de Test Data Builders

```bash
# ✅ CORRECTO - Ubicación de Test Data Builders
src/test/java/com/pruebatecnica/btgpactual/
├── testdatabuilder/                  # Paquete dedicado para builders
│   ├── ClientTestDataBuilder.java
│   ├── FundTestDataBuilder.java
│   ├── SubscriptionTestDataBuilder.java
│   └── TransactionTestDataBuilder.java
├── service/
│   ├── SubscriptionServiceTest.java
│   ├── AuthServiceTest.java
│   └── FundServiceTest.java
├── controller/
│   ├── SubscriptionControllerTest.java
│   ├── AuthControllerTest.java
│   └── FundControllerTest.java
└── BtgpactualApplicationTests.java
```

#### Nomenclatura de Tests

```java
// ✅ CORRECTO - Nomenclatura descriptiva
@Test
void should_createSubscription_when_clientHasSufficientBalance() { ... }

@Test
void should_returnError400_when_balanceIsInsufficient() { ... }

@Test
void should_cancelSubscription_when_subscriptionIsActive() { ... }

@Test
void should_returnJwt_when_credentialsAreValid() { ... }

@Test
void should_return401_when_jwtIsExpired() { ... }

// ❌ INCORRECTO
@Test
void testSubscription() { ... }

@Test
void test1() { ... }

@Test
void subscriptionWorks() { ... }
```

#### Uso de Mocks y Dobles

```java
// ✅ CORRECTO - Mockito con @ExtendWith
@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private SubscriptionService subscriptionService;

    @Test
    void should_notRevertSubscription_when_notificationFails() {
        // Arrange
        Client client = new ClientTestDataBuilder().build();
        Fund fund = new FundTestDataBuilder().build();

        when(clientRepository.findById(any())).thenReturn(Optional.of(client));
        when(fundRepository.findById(any())).thenReturn(Optional.of(fund));
        doThrow(new RuntimeException("SES unavailable"))
            .when(notificationService).send(any(), any(), any());

        // Act
        SubscriptionResponse response = subscriptionService.subscribe(client.getId(),
            new SubscriptionRequest(fund.getId(), "EMAIL"));

        // Assert
        assertNotNull(response);  // La suscripción se completó a pesar del fallo de notificación
        assertEquals("ACTIVA", response.getStatus());
    }
}

// ❌ INCORRECTO - @SpringBootTest para pruebas unitarias de servicio
@SpringBootTest  // Carga todo el contexto → es test de integración, no unitario
class SubscriptionServiceTest { ... }
```

---

## 💡 **Convenciones Recomendadas**

### 1. Organización de Archivos

```
btgpactual/
├── src/
│   ├── main/
│   │   ├── java/com/pruebatecnica/btgpactual/
│   │   │   ├── config/         # Configuración (DynamoDB, Security, Seed)
│   │   │   ├── controller/     # Endpoints REST
│   │   │   ├── dto/            # Objetos de transferencia
│   │   │   │   ├── request/    # DTOs de entrada
│   │   │   │   └── response/   # DTOs de salida
│   │   │   ├── exception/      # Excepciones y handler global
│   │   │   ├── model/          # Entidades de dominio / DynamoDB
│   │   │   ├── repository/     # Acceso a datos
│   │   │   ├── security/       # JWT, filtros, autenticación
│   │   │   └── service/        # Lógica de negocio
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/pruebatecnica/btgpactual/
│           ├── testdatabuilder/ # Test Data Builders
│           ├── controller/     # Tests de controllers (MockMvc)
│           └── service/        # Tests unitarios de servicios
├── docs/
│   ├── architecture/           # Documentación de arquitectura
│   └── stories/                # Historias de usuario
├── pom.xml
└── mvnw / mvnw.cmd
```

### 2. Patrones de Código

#### DTOs con Validación

```java
// ✅ RECOMENDADO - DTO con validaciones Jakarta
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionRequest {

    @NotBlank(message = "El ID del fondo es obligatorio")
    private String fundId;

    @NotBlank(message = "La preferencia de notificación es obligatoria")
    @Pattern(regexp = "EMAIL|SMS", message = "La preferencia debe ser EMAIL o SMS")
    private String notificationPreference;
}
```

#### Uso de Optional

```java
// ✅ RECOMENDADO - Optional con orElseThrow
Fund fund = fundRepository.findById(fundId)
    .orElseThrow(() -> new ResourceNotFoundException("Fondo no encontrado con ID: " + fundId));

// ❌ INCORRECTO - Verificar con isPresent()
Optional<Fund> optFund = fundRepository.findById(fundId);
if (optFund.isPresent()) {
    Fund fund = optFund.get();
} else {
    throw new ResourceNotFoundException("...");
}
```

#### Uso de BigDecimal para Montos

```java
// ✅ RECOMENDADO - BigDecimal para operaciones monetarias
BigDecimal newBalance = client.getBalance().subtract(fund.getMinimumAmount());

if (client.getBalance().compareTo(fund.getMinimumAmount()) < 0) {
    throw new InsufficientBalanceException(fund.getName());
}

// ❌ INCORRECTO - double o float para dinero
double balance = client.getBalance() - fund.getMinimumAmount(); // Errores de precisión
```

#### Generación de IDs Únicos

```java
// ✅ RECOMENDADO - UUID para identificadores únicos
String transactionId = UUID.randomUUID().toString();
String subscriptionId = UUID.randomUUID().toString();

// ❌ INCORRECTO - IDs secuenciales o timestamp
long transactionId = System.currentTimeMillis(); // Colisiones posibles
```

### 3. Convenciones Complementarias para Pruebas Unitarias

#### Tests de Controller con MockMvc

```java
// ✅ RECOMENDADO - Test de controller con MockMvc
@WebMvcTest(SubscriptionController.class)
class SubscriptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SubscriptionService subscriptionService;

    @Test
    void should_return201_when_subscriptionIsCreated() throws Exception {
        // Arrange
        SubscriptionResponse response = new SubscriptionResponseTestDataBuilder()
            .withStatus("ACTIVA")
            .build();

        when(subscriptionService.subscribe(any(), any())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fundId\": \"3\", \"notificationPreference\": \"EMAIL\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("ACTIVA"));
    }
}
```

#### Cobertura Mínima Esperada

| Capa | Cobertura Mínima | Tipo de Test |
|---|---|---|
| `service` | 80% | Unitario (Mockito + JUnit 5) |
| `controller` | 70% | MockMvc + @WebMvcTest |
| `exception` | 90% | Unitario |
| `security` | 70% | Integración con MockMvc |

---

## 🔧 **Configuración de Herramientas**

### Maven Compiler Plugin

```xml
<!-- pom.xml - Configuración de compilación -->
<properties>
    <java.version>25</java.version>
</properties>

<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <configuration>
                <annotationProcessorPaths>
                    <path>
                        <groupId>org.projectlombok</groupId>
                        <artifactId>lombok</artifactId>
                    </path>
                </annotationProcessorPaths>
            </configuration>
        </plugin>
    </plugins>
</build>
```

### Checkstyle (Recomendado Agregar)

```xml
<!-- pom.xml - Plugin Checkstyle recomendado -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-checkstyle-plugin</artifactId>
    <version>3.3.1</version>
    <configuration>
        <configLocation>google_checks.xml</configLocation>
        <consoleOutput>true</consoleOutput>
        <failsOnError>true</failsOnError>
    </configuration>
</plugin>
```

### application.properties Estándar

```properties
# Nombre de la aplicación
spring.application.name=btgpactual

# Excluir autoconfiguración de DataSource (se usa DynamoDB)
spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration

# AWS DynamoDB
aws.region=us-east-1
# IMPORTANTE: Nunca hardcodear credenciales. Usar variables de entorno o IAM roles
# aws.accessKey=  → Usar AWS_ACCESS_KEY_ID env var
# aws.secretKey=  → Usar AWS_SECRET_ACCESS_KEY env var

# Logging
logging.level.org.springframework.web=INFO
logging.level.software.amazon.awssdk=DEBUG
logging.level.com.pruebatecnica.btgpactual=DEBUG
```

### Scripts Maven Recomendados

```bash
# Compilar el proyecto
./mvnw clean compile

# Ejecutar pruebas unitarias
./mvnw test

# Ejecutar con perfil local
./mvnw spring-boot:run

# Empaquetar para despliegue
./mvnw clean package -DskipTests

# Verificar estilo de código (si Checkstyle está configurado)
./mvnw checkstyle:check
```

---

## 🔐 **Seguridad Obligatoria**

### Contraseñas y Credenciales

```java
// ✅ CORRECTO - BCrypt para contraseñas
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}

// Almacenar hash, nunca texto plano
String hashedPassword = passwordEncoder.encode(rawPassword);
```

### Credenciales AWS

```java
// ✅ CORRECTO - Variables de entorno o IAM Role
@Bean
public DynamoDbClient dynamoDbClient() {
    return DynamoDbClient.builder()
        .region(Region.of(awsRegion))
        .build(); // Usa DefaultCredentialsProvider (env vars o IAM role)
}

// ❌ INCORRECTO - Credenciales hardcodeadas
@Bean
public DynamoDbClient dynamoDbClient() {
    return DynamoDbClient.builder()
        .credentialsProvider(StaticCredentialsProvider.create(
            AwsBasicCredentials.create("AKIA...", "secret..."))) // PROHIBIDO
        .build();
}
```

### JWT

```java
// ✅ CORRECTO - Secret key desde configuración segura
@Value("${jwt.secret}")
private String jwtSecret; // Inyectado desde variable de entorno

// ❌ INCORRECTO - Secret hardcodeado
private static final String SECRET = "mySecretKey123"; // PROHIBIDO
```

---

## 🚀 **Mejores Prácticas Específicas**

### Spring Boot 4.0.3

- Usar `@SpringBootApplication(exclude = {...})` para excluir autoconfiguración no necesaria
- Preferir `@RestControllerAdvice` sobre múltiples `@ExceptionHandler` en controllers
- Usar `@RequiredArgsConstructor` de Lombok en lugar de `@Autowired`
- Usar `ResponseEntity<T>` con códigos HTTP explícitos (`HttpStatus.CREATED`, `HttpStatus.OK`)
- No usar `@SpringBootTest` para pruebas unitarias de servicios — solo `@ExtendWith(MockitoExtension.class)`

### AWS DynamoDB

- Modelar tablas pensando en los patrones de acceso (query patterns), no en normalización
- Usar partition key + sort key para consultas eficientes
- Las tablas principales: `Client`, `Fund`, `Subscription`, `Transaction`
- Crear índices secundarios globales (GSI) solo cuando el patrón de consulta lo requiera

### Lombok

- `@Data` solo en DTOs, nunca en entidades con datos sensibles
- `@Builder` para facilitar la creación de objetos en tests y producción
- `@RequiredArgsConstructor` para inyección de dependencias por constructor
- `@Slf4j` para logging en lugar de instanciar `LoggerFactory` manualmente
- No usar `@ToString` en la entidad `Client` (contiene password hash)

---

## 📚 **Referencias y Recursos**

### Documentación Oficial

- [Spring Boot 4.0.3 Reference](https://docs.spring.io/spring-boot/4.0.3/reference/)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [AWS SDK for Java v2 - DynamoDB](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/dynamodb.html)
- [Lombok Documentation](https://projectlombok.org/features/)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/)

### Herramientas del Proyecto

- **Build**: Maven Wrapper (`./mvnw`)
- **Testing**: JUnit 5 + Mockito + Spring Boot Test
- **Linting recomendado**: Checkstyle con Google Checks
- **Reducción de boilerplate**: Lombok
- **IDE recomendado**: IntelliJ IDEA / VS Code con Extension Pack for Java

---

**NOTA IMPORTANTE**: Estos estándares fueron generados analizando el código base existente del proyecto BTG Pactual (Spring Boot 4.0.3 con DynamoDB) y las historias de usuario definidas. Deben mantenerse alineados con las convenciones reales de codificación del proyecto.

---

_Documento generado con Método Ceiba - Arquitecto_  
_Última actualización: 2026-03-11_  
_Versión: 1.0_
