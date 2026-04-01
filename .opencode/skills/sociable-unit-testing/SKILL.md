---
name: sociable-unit-testing
description: Use when writing unit tests for domain/application logic in applications that follow hexagonal architecture. Enforces sociable testing with real collaborators instead of mocks. Triggers on unit test creation, test strategy decisions, mocking questions, test structure, and test design for use cases/domain logic. Prefer this over solitary (mock-heavy) unit testing. While examples use Java, these principles apply to any language.
tags: [testing, unit-testing]
categories: [testing]
---

# Sociable Unit Testing

## Core Principle

Test real objects working together. Mock only at architectural boundaries (database, HTTP, messaging). Never mock internal collaborators.

## What is Sociable Testing?

Sociable tests verify behavior by letting real objects collaborate, just like they do in production. Instead of isolating each class with mocks, you wire real domain objects and use cases together, replacing only external infrastructure with in-memory implementations.

```
Solitary (avoid)                    Sociable (prefer)
┌──────────────┐                    ┌──────────────┐
│  Unit Under  │                    │  Unit Under  │
│    Test       │                    │    Test       │
├──────────────┤                    ├──────────────┤
│ Mock A       │                    │ Real A       │
│ Mock B       │                    │ Real B       │
│ Mock C       │                    │ InMemory Repo│ ← only boundary faked
└──────────────┘                    └──────────────┘
```

## Language-Agnostic Principles

**While examples below use Java, these principles apply to any language and framework.**

Sociable unit testing is based on universal principles that transcend language boundaries:

### Core Concepts

1. **Test Real Collaborations**: Let domain objects work together naturally, just as they do in production. This verifies actual behavior, not mocked interactions.

2. **Mock Only Boundaries**: Replace only external infrastructure (databases, HTTP clients, message queues) with in-memory implementations. Never mock internal domain logic or collaborators.

3. **In-Memory Adapters**: Create simple, real implementations of output port interfaces that use in-memory data structures (maps, lists, etc.). These are NOT mocks—they're real implementations that happen to store data in memory instead of a database.

4. **Fast and Isolated**: Tests run in milliseconds without external dependencies, making them fast and reliable. Each test gets a fresh in-memory adapter instance.

5. **Assert on Outcomes**: Verify the final state and return values, not the interactions between objects. This makes tests resilient to refactoring.

### Why This Works Across Languages

- **Hexagonal Architecture**: The port/adapter pattern is language-agnostic. Any language can define interfaces (ports) and implementations (adapters).
- **Dependency Injection**: All modern languages support dependency injection, allowing you to inject in-memory adapters instead of real infrastructure.
- **In-Memory Storage**: Every language has data structures (maps, dictionaries, lists, arrays) that can serve as in-memory storage for adapters.
- **Test Frameworks**: Every language has test frameworks that support the Arrange-Act-Assert pattern.

The examples below show how to implement these principles in Java, Python, TypeScript, and Go. The structure and approach are identical—only the syntax differs.

## The Mocking Rule

| Dependency | Mock it? | Instead use |
|-----------|----------|-------------|
| Domain entity | Never | Real instance |
| Domain service | Never | Real instance |
| Value object | Never | Real instance |
| Use case / application service | Never | Real instance |
| Mapper / validator | Never | Real instance |
| Output port (repository) | Yes | In-memory implementation |
| Output port (HTTP client) | Yes | In-memory implementation |
| Output port (message publisher) | Yes | In-memory implementation |
| Clock / time | Yes | Fixed clock |

**Rule of thumb**: If it lives inside the hexagon, use the real thing. If it crosses an architectural boundary, use an in-memory fake.

## In-Memory Adapter Pattern

Create simple implementations of output port interfaces for testing. These are NOT mocks -- they are real implementations that use in-memory data structures.

### Java Example

```java
public class InMemoryOrderRepository implements OrderRepository {

    private final Map<OrderId, Order> store = new HashMap<>();

    @Override
    public void save(Order order) {
        store.put(order.getId(), order);
    }

    @Override
    public Optional<Order> findById(OrderId id) {
        return Optional.ofNullable(store.get(id));
    }

    // Test helper -- not on the port interface
    public int count() {
        return store.size();
    }

    public Order findByIdRequired(OrderId id) {
        return Optional.ofNullable(store.get(id))
            .orElseThrow(() -> new AssertionError("Order not found: " + id));
    }
}
```

```java
public class InMemoryEventPublisher implements DomainEventPublisher {

    private final List<DomainEvent> publishedEvents = new ArrayList<>();

    @Override
    public void publish(DomainEvent event) {
        publishedEvents.add(event);
    }

    // Test helpers
    public List<DomainEvent> getPublishedEvents() {
        return Collections.unmodifiableList(publishedEvents);
    }

    public <T extends DomainEvent> T getSingleEvent(Class<T> type) {
        return publishedEvents.stream()
            .filter(type::isInstance)
            .map(type::cast)
            .reduce((a, b) -> { throw new AssertionError("Multiple events of type " + type); })
            .orElseThrow(() -> new AssertionError("No event of type " + type));
    }
}
```

### Python Example (pytest)

```python
from typing import Optional, Dict, List
from abc import ABC, abstractmethod

# Port interface
class OrderRepository(ABC):
    @abstractmethod
    def save(self, order: Order) -> None:
        pass

    @abstractmethod
    def find_by_id(self, order_id: OrderId) -> Optional[Order]:
        pass

# In-memory adapter implementation
class InMemoryOrderRepository(OrderRepository):
    def __init__(self):
        self._store: Dict[OrderId, Order] = {}

    def save(self, order: Order) -> None:
        self._store[order.id] = order

    def find_by_id(self, order_id: OrderId) -> Optional[Order]:
        return self._store.get(order_id)

    # Test helper -- not on the port interface
    def count(self) -> int:
        return len(self._store)

    def find_by_id_required(self, order_id: OrderId) -> Order:
        order = self._store.get(order_id)
        if order is None:
            raise AssertionError(f"Order not found: {order_id}")
        return order

# Event publisher example
class InMemoryEventPublisher:
    def __init__(self):
        self._published_events: List[DomainEvent] = []

    def publish(self, event: DomainEvent) -> None:
        self._published_events.append(event)

    # Test helpers
    def get_published_events(self) -> List[DomainEvent]:
        return list(self._published_events)  # Return copy

    def get_single_event(self, event_type: type) -> DomainEvent:
        matching = [e for e in self._published_events if isinstance(e, event_type)]
        if len(matching) == 0:
            raise AssertionError(f"No event of type {event_type}")
        if len(matching) > 1:
            raise AssertionError(f"Multiple events of type {event_type}")
        return matching[0]
```

### TypeScript/JavaScript Example (Jest/Vitest)

```typescript
// Port interface
interface OrderRepository {
  save(order: Order): void;
  findById(orderId: OrderId): Order | undefined;
}

// In-memory adapter implementation
class InMemoryOrderRepository implements OrderRepository {
  private store: Map<OrderId, Order> = new Map();

  save(order: Order): void {
    this.store.set(order.id, order);
  }

  findById(orderId: OrderId): Order | undefined {
    return this.store.get(orderId);
  }

  // Test helper -- not on the port interface
  count(): number {
    return this.store.size;
  }

  findByIdRequired(orderId: OrderId): Order {
    const order = this.store.get(orderId);
    if (!order) {
      throw new Error(`Order not found: ${orderId}`);
    }
    return order;
  }
}

// Event publisher example
class InMemoryEventPublisher {
  private publishedEvents: DomainEvent[] = [];

  publish(event: DomainEvent): void {
    this.publishedEvents.push(event);
  }

  // Test helpers
  getPublishedEvents(): readonly DomainEvent[] {
    return [...this.publishedEvents]; // Return copy
  }

  getSingleEvent<T extends DomainEvent>(eventType: new (...args: any[]) => T): T {
    const matching = this.publishedEvents.filter(e => e instanceof eventType);
    if (matching.length === 0) {
      throw new Error(`No event of type ${eventType.name}`);
    }
    if (matching.length > 1) {
      throw new Error(`Multiple events of type ${eventType.name}`);
    }
    return matching[0] as T;
  }
}
```

### Go Example

```go
// Port interface
type OrderRepository interface {
    Save(order Order) error
    FindByID(orderID OrderID) (*Order, error)
}

// In-memory adapter implementation
type InMemoryOrderRepository struct {
    store map[OrderID]*Order
}

func NewInMemoryOrderRepository() *InMemoryOrderRepository {
    return &InMemoryOrderRepository{
        store: make(map[OrderID]*Order),
    }
}

func (r *InMemoryOrderRepository) Save(order Order) error {
    r.store[order.ID] = &order
    return nil
}

func (r *InMemoryOrderRepository) FindByID(orderID OrderID) (*Order, error) {
    order, exists := r.store[orderID]
    if !exists {
        return nil, nil
    }
    return order, nil
}

// Test helper -- not on the port interface
func (r *InMemoryOrderRepository) Count() int {
    return len(r.store)
}

func (r *InMemoryOrderRepository) FindByIDRequired(orderID OrderID) (*Order, error) {
    order, exists := r.store[orderID]
    if !exists {
        return nil, fmt.Errorf("order not found: %v", orderID)
    }
    return order, nil
}

// Event publisher example
type InMemoryEventPublisher struct {
    publishedEvents []DomainEvent
}

func NewInMemoryEventPublisher() *InMemoryEventPublisher {
    return &InMemoryEventPublisher{
        publishedEvents: make([]DomainEvent, 0),
    }
}

func (p *InMemoryEventPublisher) Publish(event DomainEvent) {
    p.publishedEvents = append(p.publishedEvents, event)
}

// Test helpers
func (p *InMemoryEventPublisher) GetPublishedEvents() []DomainEvent {
    result := make([]DomainEvent, len(p.publishedEvents))
    copy(result, p.publishedEvents)
    return result
}

func (p *InMemoryEventPublisher) GetSingleEvent(eventType string) (DomainEvent, error) {
    var matching []DomainEvent
    for _, e := range p.publishedEvents {
        if e.Type() == eventType {
            matching = append(matching, e)
        }
    }
    if len(matching) == 0 {
        return nil, fmt.Errorf("no event of type %s", eventType)
    }
    if len(matching) > 1 {
        return nil, fmt.Errorf("multiple events of type %s", eventType)
    }
    return matching[0], nil
}
```

## Test Structure

Use plain test frameworks without framework-specific test contexts. No Spring context, no Django test database, no framework dependency injection in tests.

Use `@Nested` inner classes to group related test scenarios (e.g., happy path vs error path).

### Java Example (JUnit 5)

Plain JUnit 5. No Spring context. No `@SpringBootTest`. No `@MockBean`.

```java
@DisplayName("PlaceOrderProcessor")
class PlaceOrderProcessorTest {

    private InMemoryOrderRepository orderRepository;
    private InMemoryProductRepository productRepository;
    private PlaceOrderProcessor placeOrderProcessor;

    @BeforeEach
    void setUp() {
        orderRepository = new InMemoryOrderRepository();
        productRepository = new InMemoryProductRepository();
        placeOrderProcessor = new PlaceOrderProcessor(orderRepository, productRepository);
    }

    @Test
    @DisplayName("should create order with submitted status when valid items provided")
    void should_create_order_with_submitted_status() {
        // Arrange
        var product = ProductFixture.aProduct().withPrice("29.99").build();
        productRepository.save(product);

        var command = new PlaceOrderCommand(
            CustomerId.of("customer-1"),
            List.of(new OrderItemCommand(product.getId(), 2))
        );

        // Act
        OrderId orderId = placeOrderProcessor.placeOrder(command);

        // Assert
        var savedOrder = orderRepository.findByIdRequired(orderId);
        assertThat(savedOrder.getStatus()).isEqualTo(OrderStatus.SUBMITTED);
        assertThat(savedOrder.getItems()).hasSize(1);
        assertThat(savedOrder.totalPrice().amount())
            .isEqualByComparingTo(new BigDecimal("59.98"));
    }

    @Test
    @DisplayName("should reject order when product not found")
    void should_reject_order_when_product_not_found() {
        var command = new PlaceOrderCommand(
            CustomerId.of("customer-1"),
            List.of(new OrderItemCommand(ProductId.of("nonexistent"), 1))
        );

        assertThatThrownBy(() -> placeOrderProcessor.placeOrder(command))
            .isInstanceOf(ProductNotFoundException.class);
    }
}
```

### Python Example (pytest)

Plain pytest. No Django test database. No framework fixtures for repositories.

```python
import pytest
from decimal import Decimal

class TestPlaceOrderProcessor:
    """PlaceOrderProcessor"""

    @pytest.fixture
    def order_repository(self):
        return InMemoryOrderRepository()

    @pytest.fixture
    def product_repository(self):
        return InMemoryProductRepository()

    @pytest.fixture
    def place_order_processor(self, order_repository, product_repository):
        return PlaceOrderProcessor(order_repository, product_repository)

    def test_should_create_order_with_submitted_status_when_valid_items_provided(
        self, place_order_processor, product_repository, order_repository
    ):
        # Arrange
        product = ProductFixture.a_product().with_price("29.99").build()
        product_repository.save(product)

        command = PlaceOrderCommand(
            customer_id=CustomerId.of("customer-1"),
            items=[OrderItemCommand(product_id=product.id, quantity=2)]
        )

        # Act
        order_id = place_order_processor.place_order(command)

        # Assert
        saved_order = order_repository.find_by_id_required(order_id)
        assert saved_order.status == OrderStatus.SUBMITTED
        assert len(saved_order.items) == 1
        assert saved_order.total_price.amount == Decimal("59.98")

    def test_should_reject_order_when_product_not_found(
        self, place_order_processor
    ):
        command = PlaceOrderCommand(
            customer_id=CustomerId.of("customer-1"),
            items=[OrderItemCommand(product_id=ProductId.of("nonexistent"), quantity=1)]
        )

        with pytest.raises(ProductNotFoundException):
            place_order_processor.place_order(command)
```

### TypeScript/JavaScript Example (Jest/Vitest)

Plain Jest/Vitest. No NestJS test module. No framework dependency injection.

```typescript
describe("PlaceOrderProcessor", () => {
  let orderRepository: InMemoryOrderRepository;
  let productRepository: InMemoryProductRepository;
  let placeOrderProcessor: PlaceOrderProcessor;

  beforeEach(() => {
    orderRepository = new InMemoryOrderRepository();
    productRepository = new InMemoryProductRepository();
    placeOrderProcessor = new PlaceOrderProcessor(orderRepository, productRepository);
  });

  it("should create order with submitted status when valid items provided", () => {
    // Arrange
    const product = ProductFixture.aProduct().withPrice("29.99").build();
    productRepository.save(product);

    const command = new PlaceOrderCommand(
      CustomerId.of("customer-1"),
      [new OrderItemCommand(product.getId(), 2)]
    );

    // Act
    const orderId = placeOrderProcessor.placeOrder(command);

    // Assert
    const savedOrder = orderRepository.findByIdRequired(orderId);
    expect(savedOrder.getStatus()).toBe(OrderStatus.SUBMITTED);
    expect(savedOrder.getItems()).toHaveLength(1);
    expect(savedOrder.totalPrice().amount).toEqual(new Decimal("59.98"));
  });

  it("should reject order when product not found", () => {
    const command = new PlaceOrderCommand(
      CustomerId.of("customer-1"),
      [new OrderItemCommand(ProductId.of("nonexistent"), 1)]
    );

    expect(() => placeOrderProcessor.placeOrder(command))
      .toThrow(ProductNotFoundException);
  });
});
```

### Go Example

Plain testing package. No framework test harness.

```go
func TestPlaceOrderProcessor(t *testing.T) {
    orderRepository := NewInMemoryOrderRepository()
    productRepository := NewInMemoryProductRepository()
    placeOrderProcessor := NewPlaceOrderProcessor(orderRepository, productRepository)

    t.Run("should create order with submitted status when valid items provided", func(t *testing.T) {
        // Arrange
        product := ProductFixture.
            AProduct().
            WithPrice("29.99").
            Build()
        productRepository.Save(product)

        command := PlaceOrderCommand{
            CustomerID: CustomerID("customer-1"),
            Items: []OrderItemCommand{
                {ProductID: product.ID, Quantity: 2},
            },
        }

        // Act
        orderID, err := placeOrderProcessor.PlaceOrder(command)
        if err != nil {
            t.Fatalf("unexpected error: %v", err)
        }

        // Assert
        savedOrder, err := orderRepository.FindByIDRequired(orderID)
        if err != nil {
            t.Fatalf("unexpected error: %v", err)
        }
        if savedOrder.Status != OrderStatusSubmitted {
            t.Errorf("expected status %v, got %v", OrderStatusSubmitted, savedOrder.Status)
        }
        if len(savedOrder.Items) != 1 {
            t.Errorf("expected 1 item, got %d", len(savedOrder.Items))
        }
        expectedTotal := decimal.NewFromString("59.98")
        if !savedOrder.TotalPrice.Amount.Equal(expectedTotal) {
            t.Errorf("expected total %v, got %v", expectedTotal, savedOrder.TotalPrice.Amount)
        }
    })

    t.Run("should reject order when product not found", func(t *testing.T) {
        command := PlaceOrderCommand{
            CustomerID: CustomerID("customer-1"),
            Items: []OrderItemCommand{
                {ProductID: ProductID("nonexistent"), Quantity: 1},
            },
        }

        _, err := placeOrderProcessor.PlaceOrder(command)
        if err == nil {
            t.Fatal("expected error, got nil")
        }
        if !errors.Is(err, ErrProductNotFound) {
            t.Errorf("expected ProductNotFound error, got %v", err)
        }
    })
}
```

## AAA Pattern

Every test follows Arrange-Act-Assert (universal across all languages):

1. **Arrange**: Set up in-memory adapters with test data. Instantiate real collaborators.
2. **Act**: Call the use case or domain method. One action per test.
3. **Assert**: Verify return value AND/OR state in in-memory adapters. Use your language's assertion library (AssertJ for Java, pytest assertions for Python, Jest/Vitest expect for TypeScript, testing package for Go).

Use AssertJ for all Java assertions. Import `assertThat` statically from `org.assertj.core.api.Assertions`.

## Test Naming

Use descriptive names that explain behavior. Use `@DisplayName` annotations at both class and method level to provide clear, readable test descriptions.

- Test class names mirror production class with `Test` suffix (e.g., `PlaceOrderProcessor` -> `PlaceOrderProcessorTest`).
- All unit test classes end with `Test` suffix. Integration tests use `IntegrationTest` suffix.
- Test classes mirror production package structure in `src/test/java/`.

### Class-Level Naming

Use `@DisplayName` at the class level to describe the unit of work or use case being tested:

```java
@DisplayName("PlaceOrderProcessor")
class PlaceOrderProcessorTest {
    // tests...
}
```

### Method-Level Naming

Use `@DisplayName` at the method level to describe the scenario followed by the expectation:

```java
@Test
@DisplayName("should create order with submitted status when valid items provided")
void should_create_order_with_submitted_status() {
    // test implementation...
}

@Test
@DisplayName("should reject order when product not found")
void should_reject_order_when_product_not_found() {
    // test implementation...
}
```

### Complete Example

```java
@DisplayName("PlaceOrderProcessor")
class PlaceOrderProcessorTest {

    private InMemoryOrderRepository orderRepository;
    private InMemoryProductRepository productRepository;
    private PlaceOrderProcessor placeOrderProcessor;

    @BeforeEach
    void setUp() {
        orderRepository = new InMemoryOrderRepository();
        productRepository = new InMemoryProductRepository();
        placeOrderProcessor = new PlaceOrderProcessor(orderRepository, productRepository);
    }

    @Test
    @DisplayName("should create order with submitted status when valid items provided")
    void should_create_order_with_submitted_status() {
        // Arrange
        var product = ProductFixture.aProduct().withPrice("29.99").build();
        productRepository.save(product);

        var command = new PlaceOrderCommand(
            CustomerId.of("customer-1"),
            List.of(new OrderItemCommand(product.getId(), 2))
        );

        // Act
        OrderId orderId = placeOrderProcessor.placeOrder(command);

        // Assert
        var savedOrder = orderRepository.findByIdRequired(orderId);
        assertThat(savedOrder.getStatus()).isEqualTo(OrderStatus.SUBMITTED);
        assertThat(savedOrder.getItems()).hasSize(1);
        assertThat(savedOrder.totalPrice().amount())
            .isEqualByComparingTo(new BigDecimal("59.98"));
    }

    @Test
    @DisplayName("should reject order when product not found")
    void should_reject_order_when_product_not_found() {
        var command = new PlaceOrderCommand(
            CustomerId.of("customer-1"),
            List.of(new OrderItemCommand(ProductId.of("nonexistent"), 1))
        );

        assertThatThrownBy(() -> placeOrderProcessor.placeOrder(command))
            .isInstanceOf(ProductNotFoundException.class);
    }
}
```

### Naming Guidelines

- **Class level**: Unit of work or use case name (e.g., "PlaceOrderProcessor", "CalculateOrderTotal")
- **Method level**: Scenario description + expectation (e.g., "should create order with submitted status when valid items provided")
- Use descriptive method names even with `@DisplayName` for IDE navigation
- Avoid implementation-focused names like `testPlaceOrder()` or `test1()`

## What to Assert

Assert on **outcomes**, not on **interactions**:

```java
// Good -- verifies outcome
var savedOrder = orderRepository.findByIdRequired(orderId);
assertThat(savedOrder.getStatus()).isEqualTo(OrderStatus.SUBMITTED);

// Bad -- verifies interaction (Mockito.verify)
verify(orderRepository).save(any(Order.class));
```

The exception: when the side effect IS the behavior (e.g., verifying an event was published):

```java
// Acceptable -- publishing the event IS the behavior we care about
var event = eventPublisher.getSingleEvent(OrderPlacedEvent.class);
assertThat(event.orderId()).isEqualTo(orderId);
```

## Test Fixtures

Use builder patterns for complex domain objects:

```java
public class ProductFixture {

    public static ProductBuilder aProduct() {
        return new ProductBuilder()
            .withId(ProductId.generate())
            .withName("Default Product")
            .withPrice("10.00");
    }

    public static class ProductBuilder {
        private ProductId id;
        private String name;
        private Money price;

        public ProductBuilder withId(ProductId id) { this.id = id; return this; }
        public ProductBuilder withName(String name) { this.name = name; return this; }
        public ProductBuilder withPrice(String amount) {
            this.price = new Money(new BigDecimal(amount), Currency.EUR);
            return this;
        }
        public Product build() { return new Product(id, name, price); }
    }
}
```

## Project-Specific Test Patterns

### Processor as the Mandatory Entry Point for Use-Case Testing

Every use case in this project is implemented as a `CommandProcessor<COMMAND, RESULT>`. **The Processor is the mandatory entry point for sociable testing of use-case logic.** Do not test use-case behavior by calling domain services or domain objects directly — always go through the Processor, which orchestrates the full collaborator chain (real domain model, real mappers, mocked output ports).

**Rules:**
- Every `CommandProcessor` MUST have a corresponding sociable test class extending `AbstractProcessorTest`.
- The test class exercises the real Processor with real domain objects and real mappers.
- Only infrastructure boundaries (repositories, external services) are mocked or faked.
- New use cases are NOT considered complete until a Processor test exists.

**Base class hierarchy for Processor tests:**
```
AbstractProcessorTest<COMMAND, RESULT, PROCESSOR>
  └── AbstractDraftTrainVariantProcessorTest
  └── AbstractOnDraftTimetableProcessorTest
        └── AbstractRequireNotAcceptedProcessorTest
              └── AbstractOnDraftTimetableEntryProcessorTest
```

Choose the most specific base class that matches your Processor's context. The base classes wire up shared mocks (`@MockitoBean` for repositories and external services) and shared real beans (mappers, `FakeVehicleTypeRepository`).

### Additional Patterns

- Domain module produces test-jar with shared test utilities (builders, fixtures). Other modules consume as `<type>test-jar</type>` dependency.

## Anti-Patterns

| Anti-Pattern | Problem | Fix |
|-------------|---------|-----|
| Mockito.mock() for domain service | Tests mock behavior, not real behavior | Use real instance |
| Mockito.verify() on internal call | Couples test to implementation | Assert on outcome instead |
| @SpringBootTest for unit test | Slow, tests Spring wiring not logic | Plain JUnit + in-memory adapters |
| @MockBean for output port | Still starts Spring context | In-memory implementation |
| One assertion per test (dogma) | Leads to dozens of tiny tests | Multiple related assertions are fine |
| Shared mutable test state | Tests affect each other | Fresh setup in @BeforeEach |
| Testing getters/setters | No behavior verified | Test meaningful behavior instead |
| Testing use case via service/domain directly | Bypasses Processor orchestration, misses mapper/wiring bugs | Test through the Processor using `AbstractProcessorTest` hierarchy |
| CommandProcessor without a test class | Use case has no sociable coverage | Add `*ProcessorTest` extending appropriate `AbstractProcessorTest` base |

## Relationship to Other Skills

- **architecture**: Defines the port/adapter structure (hexagonal architecture) that sociable tests exercise. The output port interfaces are what in-memory adapters implement. This pattern applies to any language.
- **narrow-integration-testing**: Tests the adapters that sociable tests replace with in-memory fakes. Use both: sociable for domain logic, narrow integration for adapter correctness.
- **test-driven-development**: Drives the Red-Green-Refactor cycle. This skill tells you WHAT kind of test to write; TDD tells you WHEN and HOW (test first, watch it fail).
- **general-coding**: References this skill for writing unit tests for domain/application logic. The sociable testing approach applies universally across languages.
- **code-mentor-communication**: When reviewing tests or coaching sociable testing practices, use supportive mentoring tone.

## When to Use This Skill vs. narrow-integration-testing

| Question | This skill | narrow-integration-testing |
|----------|-----------|---------------------------|
| What am I testing? | Domain logic, use cases, business rules | Adapter correctness (SQL, HTTP, JSON) |
| Framework context? | No (plain test framework) | Yes (framework test slices/modules) |
| Real database? | No (in-memory adapter) | Yes (Testcontainers or real DB) |
| Real HTTP? | No (in-memory adapter) | Yes (framework test clients, HTTP mocks) |
| Speed | Milliseconds | Seconds |
| Scope | Inside the hexagon | One adapter at a time |
