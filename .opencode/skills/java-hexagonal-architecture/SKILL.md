---
name: java-hexagonal-architecture
description: Use when designing, implementing, or refactoring Java/Spring Boot applications using hexagonal architecture (ports and adapters). Triggers on package structure decisions, port/adapter creation, dependency direction questions, domain isolation, Spring wiring of ports to adapters, and any architectural boundary discussion in Java projects.
tags: [architecture, design]
categories: [architecture]
---

# Java Hexagonal Architecture

## Core Principle

The domain is the center. Everything else is an adapter. Dependencies point inward. Always.

## The Hexagon

```
                    Driving (Input) Adapters
                  ┌─────────────────────────┐
                  │  REST Controllers        │
                  │  CLI Commands            │
                  │  Message Listeners       │
                  │  Scheduled Tasks         │
                  └────────┬────────────────┘
                           │ calls
                  ┌────────▼────────────────┐
                  │     Input Ports          │
                  │   (Use Case interfaces)  │
                  ├─────────────────────────┤
                  │     Application Layer    │
                  │   (Use Case impls)       │
                  ├─────────────────────────┤
                  │     Domain Core          │
                  │   Entities, Value Objects │
                  │   Domain Services        │
                  │   Domain Events          │
                  ├─────────────────────────┤
                  │     Output Ports         │
                  │   (Repository/Gateway    │
                  │    interfaces)           │
                  └────────┬────────────────┘
                           │ implemented by
                  ┌────────▼────────────────┐
                  │  Driven (Output) Adapters│
                  │  JPA Repositories        │
                  │  HTTP Clients            │
                  │  Message Publishers      │
                  │  File System Access      │
                  └─────────────────────────┘
```

## Dependency Rule

```
Adapters → Application → Domain
           (never reversed)
```

- **Domain** depends on nothing. No Spring annotations. No JPA annotations. No framework imports. Pure Java.
- **Application** depends on domain. Defines input ports (use case interfaces) and output ports (repository/gateway interfaces). Implements use cases.
- **Adapters** depend on application and domain. Implement output ports. Call input ports.
- **Infrastructure/Config** wires everything together with Spring `@Configuration`.

In Maven multi-module projects, modules form a DAG. Domain has no outward deps. Adapter modules depend on domain. A single assembly module aggregates all adapters and is the only executable module.

## Package Structure

Two common conventions. Both valid. Pick one and be consistent.

- Keep package hierarchy to maximum 4-5 nesting levels.
- Domain layer uses `domain/model/`, `domain/service/`, `domain/repository/`, and `domain/guards/` for guard validation.
- Standard Maven layout: `src/main/java/`, `src/test/java/`, `src/main/resources/`.
- Base package: `be.infrabel.upmng.trainplanning`.

### Option A: Feature-based (hex layers inside feature)

```
com.company.product
├── order/
│   ├── domain/
│   │   ├── Order.java              # Entity
│   │   ├── OrderItem.java          # Entity
│   │   ├── Money.java              # Value Object
│   │   └── OrderStatus.java        # Enum
│   ├── application/
│   │   ├── port/
│   │   │   ├── in/
│   │   │   │   └── PlaceOrderUseCase.java    # Input Port
│   │   │   └── out/
│   │   │       └── OrderRepository.java      # Output Port
│   │   └── service/
│   │       └── PlaceOrderProcessor.java     # Use Case impl
│   └── adapter/
│       ├── in/
│       │   └── web/
│       │       ├── OrderController.java
│       │       ├── PlaceOrderRequest.java    # DTO
│       │       └── OrderResponse.java        # DTO
│       └── out/
│           └── persistence/
│               ├── JpaOrderRepository.java   # Output Port impl
│               ├── OrderJpaEntity.java       # JPA entity
│               └── OrderJpaMapper.java       # JPA ↔ Domain mapper
├── shared/
│   └── config/
│       └── OrderConfig.java                  # Spring wiring
```

### Option B: Layer-based (features inside layers)

```
com.company.product
├── domain/
│   └── order/
│       ├── Order.java
│       ├── Money.java
│       └── OrderStatus.java
├── application/
│   ├── port/
│   │   ├── in/
│   │   │   └── PlaceOrderUseCase.java
│   │   └── out/
│   │       └── OrderRepository.java
│   └── service/
│       └── PlaceOrderProcessor.java
├── adapter/
│   ├── in/
│   │   └── web/
│   │       └── OrderController.java
│   └── out/
│       └── persistence/
│           └── JpaOrderRepository.java
└── config/
    └── OrderConfig.java
```

## Key Components

### Domain Layer

Pure Java. No framework annotations. No dependencies on outer layers.

In projects using JPA entities directly in domain, entities may serve as data carriers while domain services encapsulate business rules. This is acceptable if domain services contain meaningful business logic.

```java
// Value Object -- immutable, equals by value
public record Money(BigDecimal amount, Currency currency) {
    public Money {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount must be non-negative");
        }
        Objects.requireNonNull(currency);
    }

    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currency mismatch");
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }
}

// Entity -- identity + behavior
public class Order {
    private final OrderId id;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status;

    public Order(OrderId id) {
        this.id = Objects.requireNonNull(id);
        this.status = OrderStatus.DRAFT;
    }

    public void addItem(Product product, int quantity) {
        if (status != OrderStatus.DRAFT) {
            throw new IllegalStateException("Cannot modify non-draft order");
        }
        items.add(new OrderItem(product, quantity));
    }

    public void submit() {
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot submit empty order");
        }
        this.status = OrderStatus.SUBMITTED;
    }

    public Money totalPrice() {
        return items.stream()
            .map(OrderItem::subtotal)
            .reduce(Money.ZERO, Money::add);
    }
}
```

### Input Ports (Use Cases)

Interfaces defining what the application can do. Defined in the application layer.

```java
public interface PlaceOrderUseCase {
    OrderId placeOrder(PlaceOrderCommand command);
}

// Command object -- plain data, no framework annotations
public record PlaceOrderCommand(
    CustomerId customerId,
    List<OrderItemCommand> items
) {}
```

### Use Case Implementation

Orchestrates domain objects and output ports. Lives in the application layer. Use case implementations are named with the suffix `Processor` to emphasize their orchestration role.

**Important**: Domain logic belongs in domain classes (entities, value objects, domain services). Processors should focus on orchestration: coordinating domain objects, calling output ports, and managing the flow. Keep business rules in the domain layer.

```java
public class PlaceOrderProcessor implements PlaceOrderUseCase {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public PlaceOrderProcessor(OrderRepository orderRepository,
                             ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Override
    public OrderId placeOrder(PlaceOrderCommand command) {
        var order = new Order(OrderId.generate());

        for (var item : command.items()) {
            var product = productRepository.findById(item.productId())
                .orElseThrow(() -> new ProductNotFoundException(item.productId()));
            order.addItem(product, item.quantity());
        }

        order.submit();
        orderRepository.save(order);
        return order.getId();
    }
}
```

Use `Either<BusinessError, SuccessType>` (Vavr) as the return type for use case methods that can fail with business errors. Define a `BusinessError` interface with `type()` and `title()` methods in the domain layer.

#### Transaction Boundaries

Apply `@Transactional` on processor or domain service methods, never on repository interfaces. Repositories auto-participate in the calling service's transaction. One transaction per use case execution.

### Domain Services vs Application Services

Domain services in `domain/service/` are pure business logic with no framework imports. Application services in `application/service/` may depend on Spring. Interfaces in domain, implementations in application layer.

### Output Ports

Interfaces for external dependencies. Defined in the application layer. Implemented by adapters.

```java
// Output port -- interface only, no implementation details
public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(OrderId id);
}
```

### Spring Wiring

`@Configuration` classes connect ports to adapters. Keep in a config/infrastructure package.

```java
@Configuration
public class OrderConfig {

    @Bean
    PlaceOrderUseCase placeOrderUseCase(
            OrderRepository orderRepository,
            ProductRepository productRepository) {
        return new PlaceOrderProcessor(orderRepository, productRepository);
    }
}
```

Note: Use case implementations do NOT have `@Service` or `@Component`. They are wired explicitly via `@Configuration`. This keeps the application layer free of Spring annotations.

- Use `@Value("${property.name}")` for injecting simple config values into adapter or application classes. Provide default values where appropriate: `@Value("${property.name:defaultValue}")`. Configuration classes belong in the adapter/config layer, not in the domain.
- Use Spring profiles (`@Profile`) and `@ConditionalOnProperty` to select between fake and real adapter implementations per environment.
- Secrets (database passwords, OAuth2 client secrets, API keys) must be injected via environment variables (`${VAR_NAME}` in YAML), never hardcoded.

## Rules

1. **Domain classes have zero framework imports.** No `@Entity`, `@Column`, `@Service`, `@Component`, `@Autowired`. If you need JPA, create a separate JPA entity in the persistence adapter and map to/from the domain entity.
2. **Output port interfaces live in the application layer**, not in the adapter. The adapter implements them.
3. **Input port interfaces are optional** when you have a single implementation. But they make testing and the adapter boundary explicit.
4. **Adapters never call other adapters directly.** Communication goes through the domain/application layer.
5. **DTOs belong to the adapter that creates them.** Request/Response DTOs are web adapter concerns. JPA entities are persistence adapter concerns. Never reuse across adapters.
6. **Mapping happens at the adapter boundary.** Each adapter maps between its own representation and domain objects. Use MapStruct for type-safe compile-time mapping between adapter DTOs/entities and domain objects. Configure MapStruct annotation processors in the root POM alongside Lombok. Mapper classes use `Mapper` suffix and are implemented with MapStruct (e.g., `DraftMacroTimetableViewMapper`).

## Views and Transfer Objects

Maintain separate read models (Views) in `domain/view/` for query projections. Use `View` suffix for read models / query projections (e.g., `DraftTrainVariantView`). REST Transfer Objects (TOs) live in the API adapter module. Processors map between domain views and adapter TOs.

## Fake/Real Adapter Pairs

Maintain paired fake and real implementations selectable via Spring profiles (`@ConditionalOnProperty` or `@Profile`). Fake adapters return stub data for local/test; real adapters call external APIs.

## Messaging Adapter Conventions

Kafka consumers use `@KafkaListener` with configurable concurrency. Use outbox pattern (`@EnableOutbox`) for transactional event publishing.

## Persistence Adapter Conventions

- Oracle column names use UPPER_SNAKE_CASE (e.g., `NET_ID`, `SHORT_NAME_FR`).
- All database tables prefixed with `S2284_TRPL_` for namespace isolation in shared Oracle schemas.
- Use JPA lifecycle callbacks (`@PrePersist`, `@PreUpdate`) via an `AuditListener` to automatically set audit fields.
- JPA repository implementations extend `JpaRepository<Entity, ID>` from Spring Data JPA.
- JPA repository implementations should be package-private in the persistence module.
- Liquibase migration files follow `NNNN_action_table_name.sql` pattern.
- Use Spring Data method name queries for simple lookups. Use `@Query` with JPQL for complex queries.
- Use Java `default` methods on JPA repository interfaces for shared common operations.

## Maven Multi-Module Conventions

- Centralize all internal library versions as properties in root POM `<dependencyManagement>`.
- Use correct Maven dependency scopes: `test` for test-only deps, `provided` for compile-time tools (Lombok), default `compile` for adapter and domain deps.
- All internal module dependencies use `<version>${project.version}</version>` to ensure version-locking.

## Project-Specific Module Layout

- Adapter modules named `trainplanning-adapter-{system}` (preferred prefix pattern). Some legacy modules use suffix pattern.
- Single assembly module (`service-train-planning`) contains `@SpringBootApplication` and imports all adapter modules. Only executable module.
- Database migrations isolated in `train-planning-database-migrations` module (Liquibase changelogs).
- All JPA repository implementations consolidated in single `train-planning-persistence` module.
- All REST controllers in single `train-planning-rest` module for unified API surface.
- Reporting modules: `train-planning-jacoco-report` (line coverage), `train-planning-mutation-report` (mutation testing).
- Shared adapter code in base modules (e.g., `trainplanning-adapter-base`) to avoid duplication.

## Project-Specific Patterns

- For cross-instance coordination, use distributed locks via a `CrossProcessLockerService` port in the domain layer, implemented by a Hazelcast adapter.
- Use Togglz enum-based feature flags for runtime feature toggling. Features are enum values implementing `Feature`, annotated with `@EnabledByDefault`. Check via `featureFlag.isActive()`.
- Hazelcast cluster for distributed topology caching (cluster name: TopologyCluster). Topology version must sync with Hazelcast client version.
- No `@Cacheable`/`@CacheEvict`/`@CachePut`. Use Hazelcast via repository adapters for distributed cache and Caffeine programmatically for local cache.

## Common Pitfalls

| Pitfall | Fix |
|---------|-----|
| `@Entity` on domain class | Create separate JPA entity in persistence adapter, map to/from domain |
| `@Service` on use case class | Wire via `@Configuration` bean method |
| Controller calls repository directly | Controller calls input port, use case calls output port |
| Domain depends on Spring | Remove framework imports. Domain is pure Java. |
| Adapter calls another adapter | Route through application/domain layer |
| Single DTO used for request, response, and persistence | Create separate DTOs per adapter concern |
| Anemic domain (getters/setters, no behavior) | Move business logic into entity methods |

## Testing Use Cases (Processors)

Use cases are implemented as `CommandProcessor<COMMAND, RESULT>` classes. **Always test Processors via the `AbstractProcessorTest` hierarchy**, which wires up real domain objects and real mappers while mocking only output ports (repositories, external services). The Processor is the mandatory entry point for sociable testing of use-case logic — do not bypass it by testing services or domain objects in isolation for use-case behavior. A use case is not complete until its Processor has a corresponding `*ProcessorTest`.

## Relationship to Other Skills

- **sociable-unit-testing**: Test domain and application layer code using real collaborators + in-memory implementations of output ports. Every `CommandProcessor` must have a sociable test via `AbstractProcessorTest`. No Spring context needed.
- **narrow-integration-testing**: Test each adapter in isolation against real infrastructure (Testcontainers for DB, WireMock for HTTP, MockMvc for controllers).
- **archunit-enforcement**: Enforce the dependency rules above as executable ArchUnit tests in CI. Every rule in this skill should have a corresponding ArchUnit fitness function.
- **spring-boot-api-design**: Details how to implement the driving (input) web adapter: thin controllers, DTOs, validation, error handling.
- **mutation-testing**: Run mutation tests against domain and application layer code to verify tests actually catch behavioral changes.

## When NOT to Use Full Hex Arch

Simple CRUD with no business logic does not need hexagonal architecture. If your entity is just data in/data out with no invariants, ports and adapters add ceremony without value. Use hex arch when you have meaningful domain logic to protect.
