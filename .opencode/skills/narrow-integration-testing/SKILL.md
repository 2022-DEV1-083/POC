---
name: narrow-integration-testing
description: Use when writing integration tests for adapters (persistence, web controllers, external HTTP clients). Triggers on adapter testing, testing repositories, testing REST controllers, testing HTTP client adapters, Testcontainers, framework test slices. Tests ONE adapter at a time against real infrastructure. While examples use Spring Boot, these principles apply to any framework.
tags: [testing, integration-testing]
categories: [testing]
---

# Narrow Integration Testing

## Core Principle

Test one adapter at a time against real infrastructure. Verify the adapter correctly translates between the external system and the domain.

## What is Narrow Integration Testing?

Each adapter in hexagonal architecture has a single responsibility: translate between an external system (DB, HTTP, messaging) and the domain model. Narrow integration tests verify this translation works correctly using real infrastructure (or close to it), but in isolation from other adapters.

```
Sociable unit tests          Narrow integration tests
┌─────────────────┐          ┌─────────────────┐
│ Use Case        │          │                 │
│   + Domain      │          │  One Adapter    │
│   + InMemory    │          │  + Real Infra   │
│     Adapters    │          │                 │
└─────────────────┘          └─────────────────┘
  Inside the hexagon           One edge at a time
```

## Language-Agnostic Principles

**While examples below use Spring Boot, these principles apply to any framework and language.**

Narrow integration testing follows universal principles that work across all frameworks:

### Core Concepts

1. **Test One Adapter at a Time**: Each adapter has a single responsibility—translation. Test each adapter in isolation to verify it correctly translates between external systems and your domain model.

2. **Use Real Infrastructure**: Use real databases (via Testcontainers), real HTTP servers (via test clients or mocks), and real message queues. This catches integration issues that in-memory fakes miss.

3. **Mock the Boundary**: When testing an input adapter (like a REST controller), mock the use case (input port) it calls. You're testing HTTP translation, not domain logic. Domain logic is covered by sociable unit tests.

4. **Verify Translation**: The adapter's job is mapping. Verify it correctly maps between:
   - HTTP requests ↔ domain commands
   - Domain objects ↔ database entities
   - Domain objects ↔ HTTP responses
   - Domain objects ↔ external API requests/responses

5. **Fast and Isolated**: Use framework test slices/modules to load only what's needed. Share containers across tests for speed. Each test should be independent.

### Why This Works Across Frameworks

- **Hexagonal Architecture**: The adapter pattern is framework-agnostic. Any framework can implement adapters.
- **Testcontainers**: Available for all languages, providing real infrastructure in tests.
- **Framework Test Slices**: Most frameworks provide ways to test parts in isolation (Spring's `@DataJpaTest`, FastAPI's `TestClient`, Express's `supertest`, etc.).
- **HTTP Testing**: All frameworks have HTTP test clients for testing REST controllers.

The examples below show how to implement these principles in Spring Boot (Java), FastAPI (Python), Express (Node.js/TypeScript), and Gin (Go). The structure and approach are identical—only the framework syntax differs.

## Three Adapter Types

### 1. Persistence Adapters (Output)

Test that ORM entities map correctly, queries return expected results, and the adapter correctly translates between ORM entities and domain objects.

#### Project-Specific Persistence Rules

- In this project, persistence tests use `@ActiveProfiles("test-h2-db")` with H2 in Oracle mode rather than Testcontainers.
- This project uses H2 in Oracle mode (`jdbc:h2:mem:testDb;Mode=Oracle`) for JPA integration tests, configured via `application-test-h2-db.yml`.
- Use `@Sql` annotation to load test data from `.sql` scripts for reproducible, declarative test data setup.

#### Java Example (Spring Boot + JPA)

**Tools**: `@DataJpaTest` or `@SpringBootTest` + Testcontainers

```java
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class JpaOrderRepositoryIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private JpaOrderRepository repository;

    @Test
    void should_persist_and_retrieve_order() {
        // Arrange
        var order = OrderFixture.aSubmittedOrder().build();

        // Act
        repository.save(order);
        var found = repository.findById(order.getId());

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(OrderStatus.SUBMITTED);
        assertThat(found.get().getItems()).hasSize(order.getItems().size());
    }

    @Test
    void should_return_empty_when_order_not_found() {
        var found = repository.findById(OrderId.of("nonexistent"));
        assertThat(found).isEmpty();
    }

    @Test
    void should_find_orders_by_customer() {
        // Arrange
        var customerId = CustomerId.of("customer-1");
        repository.save(OrderFixture.anOrder().withCustomer(customerId).build());
        repository.save(OrderFixture.anOrder().withCustomer(customerId).build());
        repository.save(OrderFixture.anOrder().withCustomer(CustomerId.of("other")).build());

        // Act
        var orders = repository.findByCustomerId(customerId);

        // Assert
        assertThat(orders).hasSize(2);
        assertThat(orders).allMatch(o -> o.getCustomerId().equals(customerId));
    }
}
```

#### Python Example (SQLAlchemy + Testcontainers)

**Tools**: pytest + SQLAlchemy + testcontainers

```python
import pytest
from testcontainers.postgres import PostgresContainer
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker

@pytest.fixture(scope="module")
def postgres_container():
    with PostgresContainer("postgres:16-alpine") as postgres:
        yield postgres

@pytest.fixture
def db_session(postgres_container):
    engine = create_engine(postgres_container.get_connection_url())
    Session = sessionmaker(bind=engine)
    session = Session()
    yield session
    session.rollback()
    session.close()

@pytest.fixture
def order_repository(db_session):
    return SQLAlchemyOrderRepository(db_session)

def test_should_persist_and_retrieve_order(order_repository):
    # Arrange
    order = OrderFixture.a_submitted_order().build()

    # Act
    order_repository.save(order)
    found = order_repository.find_by_id(order.id)

    # Assert
    assert found is not None
    assert found.status == OrderStatus.SUBMITTED
    assert len(found.items) == len(order.items)

def test_should_return_none_when_order_not_found(order_repository):
    found = order_repository.find_by_id(OrderId("nonexistent"))
    assert found is None

def test_should_find_orders_by_customer(order_repository):
    # Arrange
    customer_id = CustomerId("customer-1")
    order_repository.save(OrderFixture.an_order().with_customer(customer_id).build())
    order_repository.save(OrderFixture.an_order().with_customer(customer_id).build())
    order_repository.save(OrderFixture.an_order().with_customer(CustomerId("other")).build())

    # Act
    orders = order_repository.find_by_customer_id(customer_id)

    # Assert
    assert len(orders) == 2
    assert all(o.customer_id == customer_id for o in orders)
```

#### TypeScript Example (TypeORM + Testcontainers)

**Tools**: Jest + TypeORM + testcontainers

```typescript
import { DataSource } from "typeorm";
import { PostgreSqlContainer } from "@testcontainers/postgresql";
import { SQLOrderRepository } from "./sql-order-repository";

let container: PostgreSqlContainer;
let dataSource: DataSource;
let orderRepository: SQLOrderRepository;

beforeAll(async () => {
  container = await new PostgreSqlContainer("postgres:16-alpine").start();
  dataSource = new DataSource({
    type: "postgres",
    url: container.getConnectionUri(),
    entities: [OrderEntity],
    synchronize: true,
  });
  await dataSource.initialize();
  orderRepository = new SQLOrderRepository(dataSource);
});

afterAll(async () => {
  await dataSource.destroy();
  await container.stop();
});

beforeEach(async () => {
  await dataSource.query("TRUNCATE TABLE orders CASCADE");
});

describe("SQLOrderRepository", () => {
  it("should persist and retrieve order", async () => {
    // Arrange
    const order = OrderFixture.aSubmittedOrder().build();

    // Act
    await orderRepository.save(order);
    const found = await orderRepository.findById(order.id);

    // Assert
    expect(found).toBeDefined();
    expect(found!.status).toBe(OrderStatus.SUBMITTED);
    expect(found!.items).toHaveLength(order.items.length);
  });

  it("should return undefined when order not found", async () => {
    const found = await orderRepository.findById(OrderId.of("nonexistent"));
    expect(found).toBeUndefined();
  });

  it("should find orders by customer", async () => {
    // Arrange
    const customerId = CustomerId.of("customer-1");
    await orderRepository.save(OrderFixture.anOrder().withCustomer(customerId).build());
    await orderRepository.save(OrderFixture.anOrder().withCustomer(customerId).build());
    await orderRepository.save(OrderFixture.anOrder().withCustomer(CustomerId.of("other")).build());

    // Act
    const orders = await orderRepository.findByCustomerId(customerId);

    // Assert
    expect(orders).toHaveLength(2);
    expect(orders.every(o => o.customerId.equals(customerId))).toBe(true);
  });
});
```

#### Go Example (GORM + Testcontainers)

**Tools**: testing package + GORM + testcontainers

```go
import (
    "testing"
    "github.com/testcontainers/testcontainers-go"
    "github.com/testcontainers/testcontainers-go/modules/postgres"
    "gorm.io/driver/postgres"
    "gorm.io/gorm"
)

var db *gorm.DB

func TestMain(m *testing.M) {
    ctx := context.Background()

    postgresContainer, err := postgres.RunContainer(ctx,
        testcontainers.WithImage("postgres:16-alpine"),
    )
    if err != nil {
        panic(err)
    }
    defer func() {
        if err := postgresContainer.Terminate(ctx); err != nil {
            panic(err)
        }
    }()

    connStr, err := postgresContainer.ConnectionString(ctx, "sslmode=disable")
    if err != nil {
        panic(err)
    }

    db, err = gorm.Open(postgres.Open(connStr), &gorm.Config{})
    if err != nil {
        panic(err)
    }

    db.AutoMigrate(&OrderEntity{})

    code := m.Run()
    os.Exit(code)
}

func TestGORMOrderRepository_ShouldPersistAndRetrieveOrder(t *testing.T) {
    // Arrange
    repository := NewGORMOrderRepository(db)
    order := OrderFixture.ASubmittedOrder().Build()

    // Act
    err := repository.Save(order)
    if err != nil {
        t.Fatalf("unexpected error: %v", err)
    }

    found, err := repository.FindByID(order.ID)
    if err != nil {
        t.Fatalf("unexpected error: %v", err)
    }

    // Assert
    if found == nil {
        t.Fatal("expected order, got nil")
    }
    if found.Status != OrderStatusSubmitted {
        t.Errorf("expected status %v, got %v", OrderStatusSubmitted, found.Status)
    }
    if len(found.Items) != len(order.Items) {
        t.Errorf("expected %d items, got %d", len(order.Items), len(found.Items))
    }
}

func TestGORMOrderRepository_ShouldReturnNilWhenOrderNotFound(t *testing.T) {
    repository := NewGORMOrderRepository(db)
    found, err := repository.FindByID(OrderID("nonexistent"))
    if err != nil {
        t.Fatalf("unexpected error: %v", err)
    }
    if found != nil {
        t.Errorf("expected nil, got %v", found)
    }
}

func TestGORMOrderRepository_ShouldFindOrdersByCustomer(t *testing.T) {
    // Arrange
    repository := NewGORMOrderRepository(db)
    customerID := CustomerID("customer-1")
    repository.Save(OrderFixture.AnOrder().WithCustomer(customerID).Build())
    repository.Save(OrderFixture.AnOrder().WithCustomer(customerID).Build())
    repository.Save(OrderFixture.AnOrder().WithCustomer(CustomerID("other")).Build())

    // Act
    orders, err := repository.FindByCustomerID(customerID)
    if err != nil {
        t.Fatalf("unexpected error: %v", err)
    }

    // Assert
    if len(orders) != 2 {
        t.Errorf("expected 2 orders, got %d", len(orders))
    }
    for _, o := range orders {
        if o.CustomerID != customerID {
            t.Errorf("expected customer %v, got %v", customerID, o.CustomerID)
        }
    }
}
```

**What to verify** (applies to all languages):
- Domain objects survive round-trip (save then load)
- ORM entity ↔ domain mapping is correct
- Custom queries return correct results
- Null handling, empty collections, edge cases

### 2. REST Controller Adapters (Input)

Test that HTTP requests are correctly parsed, validation works, use case is called with correct arguments, and responses have the right shape and status codes.

#### Java Example (Spring Boot)

**Tools**: `@WebMvcTest` + MockMvc

```java
@WebMvcTest(OrderController.class)
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PlaceOrderUseCase placeOrderUseCase;

    @MockBean
    private GetOrderUseCase getOrderUseCase;

    @Test
    void should_return_201_when_order_placed() throws Exception {
        // Arrange
        var orderId = OrderId.of("order-123");
        when(placeOrderUseCase.placeOrder(any())).thenReturn(orderId);

        // Act & Assert
        mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "customerId": "customer-1",
                        "items": [
                            {"productId": "prod-1", "quantity": 2}
                        ]
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.orderId").value("order-123"));
    }

    @Test
    void should_return_400_when_items_empty() throws Exception {
        mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "customerId": "customer-1",
                        "items": []
                    }
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void should_return_404_when_order_not_found() throws Exception {
        when(getOrderUseCase.getOrder(any()))
            .thenThrow(new OrderNotFoundException(OrderId.of("unknown")));

        mockMvc.perform(get("/api/v1/orders/unknown"))
            .andExpect(status().isNotFound());
    }
}
```

#### Python Example (FastAPI)

**Tools**: pytest + FastAPI TestClient

```python
from fastapi.testclient import TestClient
from unittest.mock import Mock, patch

@pytest.fixture
def mock_place_order_use_case():
    return Mock(spec=PlaceOrderUseCase)

@pytest.fixture
def mock_get_order_use_case():
    return Mock(spec=GetOrderUseCase)

@pytest.fixture
def app(mock_place_order_use_case, mock_get_order_use_case):
    app = FastAPI()
    app.dependency_overrides[get_place_order_use_case] = lambda: mock_place_order_use_case
    app.dependency_overrides[get_get_order_use_case] = lambda: mock_get_order_use_case
    app.include_router(order_router)
    return app

@pytest.fixture
def client(app):
    return TestClient(app)

def test_should_return_201_when_order_placed(client, mock_place_order_use_case):
    # Arrange
    order_id = OrderId("order-123")
    mock_place_order_use_case.place_order.return_value = order_id

    # Act & Assert
    response = client.post(
        "/api/v1/orders",
        json={
            "customerId": "customer-1",
            "items": [{"productId": "prod-1", "quantity": 2}]
        }
    )
    assert response.status_code == 201
    assert response.json()["orderId"] == "order-123"

def test_should_return_400_when_items_empty(client):
    response = client.post(
        "/api/v1/orders",
        json={
            "customerId": "customer-1",
            "items": []
        }
    )
    assert response.status_code == 400

def test_should_return_404_when_order_not_found(client, mock_get_order_use_case):
    mock_get_order_use_case.get_order.side_effect = OrderNotFoundException(OrderId("unknown"))

    response = client.get("/api/v1/orders/unknown")
    assert response.status_code == 404
```

#### TypeScript Example (Express)

**Tools**: Jest + supertest

```typescript
import request from "supertest";
import express from "express";
import { OrderController } from "./order-controller";

describe("OrderController", () => {
  let app: express.Application;
  let mockPlaceOrderUseCase: jest.Mocked<PlaceOrderUseCase>;
  let mockGetOrderUseCase: jest.Mocked<GetOrderUseCase>;

  beforeEach(() => {
    app = express();
    app.use(express.json());

    mockPlaceOrderUseCase = {
      placeOrder: jest.fn(),
    } as any;

    mockGetOrderUseCase = {
      getOrder: jest.fn(),
    } as any;

    const orderController = new OrderController(
      mockPlaceOrderUseCase,
      mockGetOrderUseCase
    );
    app.use("/api/v1", orderController.router);
  });

  it("should return 201 when order placed", async () => {
    // Arrange
    const orderId = OrderId.of("order-123");
    mockPlaceOrderUseCase.placeOrder.mockResolvedValue(orderId);

    // Act & Assert
    const response = await request(app)
      .post("/api/v1/orders")
      .send({
        customerId: "customer-1",
        items: [{ productId: "prod-1", quantity: 2 }],
      })
      .expect(201);

    expect(response.body.orderId).toBe("order-123");
  });

  it("should return 400 when items empty", async () => {
    await request(app)
      .post("/api/v1/orders")
      .send({
        customerId: "customer-1",
        items: [],
      })
      .expect(400);
  });

  it("should return 404 when order not found", async () => {
    mockGetOrderUseCase.getOrder.mockRejectedValue(
      new OrderNotFoundException(OrderId.of("unknown"))
    );

    await request(app)
      .get("/api/v1/orders/unknown")
      .expect(404);
  });
});
```

#### Go Example (Gin)

**Tools**: testing package + httptest

```go
import (
    "encoding/json"
    "net/http"
    "net/http/httptest"
    "testing"
    "github.com/gin-gonic/gin"
)

func TestOrderController_ShouldReturn201WhenOrderPlaced(t *testing.T) {
    // Arrange
    mockPlaceOrderUseCase := &MockPlaceOrderUseCase{}
    mockGetOrderUseCase := &MockGetOrderUseCase{}
    controller := NewOrderController(mockPlaceOrderUseCase, mockGetOrderUseCase)

    gin.SetMode(gin.TestMode)
    router := gin.New()
    router.POST("/api/v1/orders", controller.PlaceOrder)

    orderID := OrderID("order-123")
    mockPlaceOrderUseCase.On("PlaceOrder", mock.Anything).Return(orderID, nil)

    requestBody := map[string]interface{}{
        "customerId": "customer-1",
        "items": []map[string]interface{}{
            {"productId": "prod-1", "quantity": 2},
        },
    }
    body, _ := json.Marshal(requestBody)

    // Act
    req := httptest.NewRequest("POST", "/api/v1/orders", bytes.NewBuffer(body))
    req.Header.Set("Content-Type", "application/json")
    w := httptest.NewRecorder()
    router.ServeHTTP(w, req)

    // Assert
    assert.Equal(t, http.StatusCreated, w.Code)
    var response map[string]interface{}
    json.Unmarshal(w.Body.Bytes(), &response)
    assert.Equal(t, "order-123", response["orderId"])
}

func TestOrderController_ShouldReturn400WhenItemsEmpty(t *testing.T) {
    controller := NewOrderController(nil, nil)
    gin.SetMode(gin.TestMode)
    router := gin.New()
    router.POST("/api/v1/orders", controller.PlaceOrder)

    requestBody := map[string]interface{}{
        "customerId": "customer-1",
        "items": []interface{}{},
    }
    body, _ := json.Marshal(requestBody)

    req := httptest.NewRequest("POST", "/api/v1/orders", bytes.NewBuffer(body))
    req.Header.Set("Content-Type", "application/json")
    w := httptest.NewRecorder()
    router.ServeHTTP(w, req)

    assert.Equal(t, http.StatusBadRequest, w.Code)
}

func TestOrderController_ShouldReturn404WhenOrderNotFound(t *testing.T) {
    mockGetOrderUseCase := &MockGetOrderUseCase{}
    controller := NewOrderController(nil, mockGetOrderUseCase)
    gin.SetMode(gin.TestMode)
    router := gin.New()
    router.GET("/api/v1/orders/:id", controller.GetOrder)

    mockGetOrderUseCase.On("GetOrder", OrderID("unknown")).
        Return(nil, OrderNotFoundError{OrderID: OrderID("unknown")})

    req := httptest.NewRequest("GET", "/api/v1/orders/unknown", nil)
    w := httptest.NewRecorder()
    router.ServeHTTP(w, req)

    assert.Equal(t, http.StatusNotFound, w.Code)
}
```

**Why mocking is acceptable here**: We are testing the **web adapter** in isolation. The use case (input port) is the boundary. Mocking it is correct because we're verifying HTTP translation, not domain logic. Domain logic is covered by sociable unit tests.

**What to verify** (applies to all frameworks):
- HTTP status codes (201, 400, 404, 409, 422)
- Request validation (framework validators)
- JSON request parsing
- JSON response shape
- Error response format
- Content-Type handling

### 3. External HTTP Client Adapters (Output)

Test that your adapter correctly calls external APIs, handles responses, and deals with errors.

#### Java Example (WireMock)

**Tools**: WireMock

```java
@WireMockTest(httpPort = 8089)
class PaymentGatewayAdapterIntegrationTest {

    private PaymentGatewayAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new PaymentGatewayAdapter(
            WebClient.builder()
                .baseUrl("http://localhost:8089")
                .build()
        );
    }

    @Test
    void should_process_payment_successfully() {
        // Arrange
        stubFor(post(urlEqualTo("/payments"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                    {"transactionId": "txn-456", "status": "APPROVED"}
                    """)));

        // Act
        var result = adapter.processPayment(
            new PaymentRequest(Money.of("99.99"), "card-token-123")
        );

        // Assert
        assertThat(result.transactionId()).isEqualTo("txn-456");
        assertThat(result.isApproved()).isTrue();
    }

    @Test
    void should_handle_payment_declined() {
        stubFor(post(urlEqualTo("/payments"))
            .willReturn(aResponse()
                .withStatus(200)
                .withBody("""
                    {"transactionId": "txn-789", "status": "DECLINED"}
                    """)));

        var result = adapter.processPayment(
            new PaymentRequest(Money.of("99.99"), "card-token-123")
        );

        assertThat(result.isApproved()).isFalse();
    }

    @Test
    void should_throw_on_server_error() {
        stubFor(post(urlEqualTo("/payments"))
            .willReturn(aResponse().withStatus(500)));

        assertThatThrownBy(() -> adapter.processPayment(
                new PaymentRequest(Money.of("99.99"), "card-token-123")))
            .isInstanceOf(PaymentGatewayException.class);
    }

    @Test
    void should_throw_on_timeout() {
        stubFor(post(urlEqualTo("/payments"))
            .willReturn(aResponse()
                .withFixedDelay(5000)
                .withStatus(200)));

        assertThatThrownBy(() -> adapter.processPayment(
                new PaymentRequest(Money.of("99.99"), "card-token-123")))
            .isInstanceOf(PaymentGatewayException.class);
    }
}
```

#### Python Example (httpx + responses)

**Tools**: pytest + httpx + responses

```python
import pytest
import responses
from httpx import Client

@pytest.fixture
def payment_gateway_adapter():
    return PaymentGatewayAdapter(
        http_client=Client(base_url="http://localhost:8089", timeout=5.0)
    )

@responses.activate
def test_should_process_payment_successfully(payment_gateway_adapter):
    # Arrange
    responses.add(
        responses.POST,
        "http://localhost:8089/payments",
        json={"transactionId": "txn-456", "status": "APPROVED"},
        status=200,
    )

    # Act
    result = payment_gateway_adapter.process_payment(
        PaymentRequest(amount=Money("99.99"), card_token="card-token-123")
    )

    # Assert
    assert result.transaction_id == "txn-456"
    assert result.is_approved is True

@responses.activate
def test_should_handle_payment_declined(payment_gateway_adapter):
    responses.add(
        responses.POST,
        "http://localhost:8089/payments",
        json={"transactionId": "txn-789", "status": "DECLINED"},
        status=200,
    )

    result = payment_gateway_adapter.process_payment(
        PaymentRequest(amount=Money("99.99"), card_token="card-token-123")
    )

    assert result.is_approved is False

@responses.activate
def test_should_raise_on_server_error(payment_gateway_adapter):
    responses.add(
        responses.POST,
        "http://localhost:8089/payments",
        status=500,
    )

    with pytest.raises(PaymentGatewayException):
        payment_gateway_adapter.process_payment(
            PaymentRequest(amount=Money("99.99"), card_token="card-token-123")
        )

@responses.activate
def test_should_raise_on_timeout(payment_gateway_adapter):
    responses.add(
        responses.POST,
        "http://localhost:8089/payments",
        body=responses.Response(body="", status=200),
        stream=True,
    )
    # Simulate timeout by not responding

    with pytest.raises(PaymentGatewayException):
        payment_gateway_adapter.process_payment(
            PaymentRequest(amount=Money("99.99"), card_token="card-token-123")
        )
```

#### TypeScript Example (axios + nock)

**Tools**: Jest + axios + nock

```typescript
import axios from "axios";
import nock from "nock";
import { PaymentGatewayAdapter } from "./payment-gateway-adapter";

describe("PaymentGatewayAdapter", () => {
  let adapter: PaymentGatewayAdapter;
  const baseURL = "http://localhost:8089";

  beforeEach(() => {
    adapter = new PaymentGatewayAdapter(
      axios.create({ baseURL, timeout: 5000 })
    );
  });

  afterEach(() => {
    nock.cleanAll();
  });

  it("should process payment successfully", async () => {
    // Arrange
    nock(baseURL)
      .post("/payments")
      .reply(200, {
        transactionId: "txn-456",
        status: "APPROVED",
      });

    // Act
    const result = await adapter.processPayment(
      new PaymentRequest(Money.of("99.99"), "card-token-123")
    );

    // Assert
    expect(result.transactionId).toBe("txn-456");
    expect(result.isApproved()).toBe(true);
  });

  it("should handle payment declined", async () => {
    nock(baseURL)
      .post("/payments")
      .reply(200, {
        transactionId: "txn-789",
        status: "DECLINED",
      });

    const result = await adapter.processPayment(
      new PaymentRequest(Money.of("99.99"), "card-token-123")
    );

    expect(result.isApproved()).toBe(false);
  });

  it("should throw on server error", async () => {
    nock(baseURL).post("/payments").reply(500);

    await expect(
      adapter.processPayment(
        new PaymentRequest(Money.of("99.99"), "card-token-123")
      )
    ).rejects.toThrow(PaymentGatewayException);
  });

  it("should throw on timeout", async () => {
    nock(baseURL)
      .post("/payments")
      .delayConnection(6000) // Longer than timeout
      .reply(200);

    await expect(
      adapter.processPayment(
        new PaymentRequest(Money.of("99.99"), "card-token-123")
      )
    ).rejects.toThrow(PaymentGatewayException);
  });
});
```

#### Go Example (http.Client + httptest)

**Tools**: testing package + httptest

```go
import (
    "net/http"
    "net/http/httptest"
    "testing"
    "time"
)

func TestPaymentGatewayAdapter_ShouldProcessPaymentSuccessfully(t *testing.T) {
    // Arrange
    server := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
        if r.URL.Path == "/payments" && r.Method == "POST" {
            w.Header().Set("Content-Type", "application/json")
            w.WriteHeader(http.StatusOK)
            w.Write([]byte(`{"transactionId": "txn-456", "status": "APPROVED"}`))
        }
    }))
    defer server.Close()

    adapter := NewPaymentGatewayAdapter(
        &http.Client{
            BaseURL: server.URL,
            Timeout: 5 * time.Second,
        },
    )

    // Act
    result, err := adapter.ProcessPayment(
        PaymentRequest{
            Amount:    Money("99.99"),
            CardToken: "card-token-123",
        },
    )
    if err != nil {
        t.Fatalf("unexpected error: %v", err)
    }

    // Assert
    if result.TransactionID != "txn-456" {
        t.Errorf("expected transaction ID txn-456, got %s", result.TransactionID)
    }
    if !result.IsApproved() {
        t.Error("expected payment to be approved")
    }
}

func TestPaymentGatewayAdapter_ShouldHandlePaymentDeclined(t *testing.T) {
    server := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
        w.Header().Set("Content-Type", "application/json")
        w.WriteHeader(http.StatusOK)
        w.Write([]byte(`{"transactionId": "txn-789", "status": "DECLINED"}`))
    }))
    defer server.Close()

    adapter := NewPaymentGatewayAdapter(&http.Client{BaseURL: server.URL})
    result, err := adapter.ProcessPayment(
        PaymentRequest{Amount: Money("99.99"), CardToken: "card-token-123"},
    )
    if err != nil {
        t.Fatalf("unexpected error: %v", err)
    }

    if result.IsApproved() {
        t.Error("expected payment to be declined")
    }
}

func TestPaymentGatewayAdapter_ShouldReturnErrorOnServerError(t *testing.T) {
    server := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
        w.WriteHeader(http.StatusInternalServerError)
    }))
    defer server.Close()

    adapter := NewPaymentGatewayAdapter(&http.Client{BaseURL: server.URL})
    _, err := adapter.ProcessPayment(
        PaymentRequest{Amount: Money("99.99"), CardToken: "card-token-123"},
    )

    if err == nil {
        t.Fatal("expected error, got nil")
    }
    if !errors.Is(err, PaymentGatewayError) {
        t.Errorf("expected PaymentGatewayError, got %v", err)
    }
}

func TestPaymentGatewayAdapter_ShouldReturnErrorOnTimeout(t *testing.T) {
    server := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
        time.Sleep(6 * time.Second) // Longer than client timeout
        w.WriteHeader(http.StatusOK)
    }))
    defer server.Close()

    adapter := NewPaymentGatewayAdapter(
        &http.Client{
            BaseURL: server.URL,
            Timeout: 5 * time.Second,
        },
    )
    _, err := adapter.ProcessPayment(
        PaymentRequest{Amount: Money("99.99"), CardToken: "card-token-123"},
    )

    if err == nil {
        t.Fatal("expected timeout error, got nil")
    }
}
```

**What to verify** (applies to all languages):
- Correct HTTP method, URL, headers, body sent
- Response mapping to domain objects
- Error handling (4xx, 5xx, timeouts, connection refused)
- Retry behavior if applicable

## Testcontainers Patterns

Testcontainers is available for Java, Python, Node.js, Go, and other languages. The pattern is the same: start a container once, share it across tests, clean up after.

### Java Example (Spring Boot)

#### Shared container (reuse across test classes)

```java
public abstract class PostgresIntegrationTest {

    static final PostgreSQLContainer<?> POSTGRES;

    static {
        POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");
        POSTGRES.start(); // Started once, shared across all test classes
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }
}
```

#### Transactional cleanup

```java
@DataJpaTest
@Transactional // Each test rolls back -- clean state
class JpaOrderRepositoryIntegrationTest extends PostgresIntegrationTest {
    // tests...
}
```

### Python Example (pytest)

```python
import pytest
from testcontainers.postgres import PostgresContainer

# Shared container fixture (module scope = shared across test classes)
@pytest.fixture(scope="module")
def postgres_container():
    with PostgresContainer("postgres:16-alpine") as postgres:
        yield postgres

@pytest.fixture
def db_session(postgres_container):
    engine = create_engine(postgres_container.get_connection_url())
    Session = sessionmaker(bind=engine)
    session = Session()
    yield session
    session.rollback()  # Cleanup after each test
    session.close()
```

### TypeScript Example (Jest)

```typescript
import { PostgreSqlContainer } from "@testcontainers/postgresql";

let postgresContainer: PostgreSqlContainer;

beforeAll(async () => {
  postgresContainer = await new PostgreSqlContainer("postgres:16-alpine").start();
  // Set environment variables or connection string for your ORM
  process.env.DATABASE_URL = postgresContainer.getConnectionUri();
});

afterAll(async () => {
  await postgresContainer.stop();
});

// Each test gets a fresh transaction that rolls back
beforeEach(async () => {
  await dataSource.query("BEGIN");
});

afterEach(async () => {
  await dataSource.query("ROLLBACK");
});
```

### Go Example

```go
import (
    "context"
    "github.com/testcontainers/testcontainers-go"
    "github.com/testcontainers/testcontainers-go/modules/postgres"
)

var postgresContainer testcontainers.Container

func TestMain(m *testing.M) {
    ctx := context.Background()

    container, err := postgres.RunContainer(ctx,
        testcontainers.WithImage("postgres:16-alpine"),
    )
    if err != nil {
        panic(err)
    }
    postgresContainer = container
    defer func() {
        if err := container.Terminate(ctx); err != nil {
            panic(err)
        }
    }()

    // Set up database connection using container
    connStr, _ := container.ConnectionString(ctx, "sslmode=disable")
    // Initialize your ORM with connStr

    code := m.Run()
    os.Exit(code)
}

// Each test can use transactions for cleanup
func setupTest(t *testing.T) *gorm.DB {
    tx := db.Begin()
    t.Cleanup(func() {
        tx.Rollback()
    })
    return tx
}
```

## Test Organization

Keep integration tests identifiable:

```
src/test/java/
├── com/company/product/order/
│   ├── application/
│   │   └── PlaceOrderProcessorTest.java        ← sociable unit test
│   └── adapter/
│       ├── in/web/
│       │   └── OrderControllerIntegrationTest.java  ← narrow integration
│       └── out/persistence/
│           └── JpaOrderRepositoryIntegrationTest.java  ← narrow integration
```

Or use naming convention: `*IntegrationTest.java` vs `*Test.java`, configured in build tool to run in separate phases.

## Relationship to Other Skills

- **sociable-unit-testing**: Tests domain logic inside the hexagon. Narrow integration tests complement this by testing the adapters at the hexagon boundary. Both are needed; neither replaces the other.
- **architecture**: Defines the adapter structure (hexagonal architecture) this skill tests. Each adapter type (web, persistence, HTTP client) maps to a hex-arch adapter package. This pattern applies to any language.
- **test-driven-development**: Apply TDD when writing integration tests too. Write the failing test first (e.g., `should_persist_and_retrieve_order`), then implement the adapter.
- **general-coding**: References this skill for writing integration tests for adapters. The narrow integration testing approach applies universally across frameworks.
- **code-mentor-communication**: When reviewing integration tests or coaching testing practices, use supportive mentoring tone.

## Mocking in Narrow Integration Tests

Mocking the input port (use case) in web adapter tests is the correct and expected pattern here. This is NOT a contradiction with the sociable-unit-testing skill's anti-mocking stance:

- Use Mockito as the mocking framework. In Spring Boot 3.4+, use `@MockitoBean` (replacing deprecated `@MockBean`).
- **Sociable unit tests** test domain logic -- mock nothing inside the hexagon.
- **Narrow integration tests** test one adapter -- mock the boundary the adapter connects to.

In web adapter tests (like `@WebMvcTest` in Spring Boot, `TestClient` in FastAPI, `supertest` in Express), the use case IS the boundary. You're testing the web adapter's HTTP translation, not the domain logic. The domain logic is already covered by sociable unit tests.

## Rules

1. **One adapter per test class.** Don't test persistence and web in the same test.
2. **Mock the port boundary.** In web adapter tests, mock the input port (use case). In persistence tests, no mocking needed -- you're testing the adapter directly.
3. **Use real infrastructure.** Testcontainers for databases, HTTP mocks (WireMock, responses, nock, httptest) for external APIs. Avoid in-memory databases for production-specific features.
4. **Test the translation.** The adapter's job is mapping. Verify it maps correctly.
5. **Keep them fast.** Shared containers, framework test slices/modules (like `@DataJpaTest` in Spring Boot, test fixtures in pytest) over full application context.
6. **Use appropriate test slices.** Use `@SpringBootTest` for full application context tests (smoke tests, Kafka listener tests). Use `@DataJpaTest`/`@WebMvcTest` when only a slice is needed.
