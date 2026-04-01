---
name: spring-boot-api-design
description: Use when designing or implementing REST APIs with Spring Boot in a hexagonal architecture. Triggers on REST controller design, DTO creation, request/response mapping, error handling with @ControllerAdvice, input validation, API versioning, pagination, OpenAPI documentation, HTTP status codes, and any discussion about the web adapter (driving/input adapter) layer in Spring Boot.
tags: [api, design, spring-boot]
categories: [api, architecture]
---

# Spring Boot API Design

## Core Principle

The controller is a thin driving adapter. Its only job is HTTP translation: receive request, map to domain command, call input port, map result to response. Zero business logic.

## Controller Structure

In contract-first projects, controllers implement OpenAPI-generated interfaces (e.g., `implements OrderApi`). The generated interface defines the API contract; the controller provides the implementation.

In this project, REST controllers use `ApiController` suffix (e.g., `DraftMacroTimetableApiController`), not just `Controller`.

```java
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final PlaceOrderUseCase placeOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;

    // Constructor injection -- no @Autowired
    public OrderController(PlaceOrderUseCase placeOrderUseCase,
                           GetOrderUseCase getOrderUseCase) {
        this.placeOrderUseCase = placeOrderUseCase;
        this.getOrderUseCase = getOrderUseCase;
    }

    @PostMapping
    ResponseEntity<PlaceOrderResponse> placeOrder(
            @Valid @RequestBody PlaceOrderRequest request) {
        // Map DTO → domain command
        var command = request.toCommand();

        // Call input port
        var orderId = placeOrderUseCase.placeOrder(command);

        // Map result → response DTO
        return ResponseEntity
            .created(URI.create("/api/v1/orders/" + orderId.value()))
            .body(new PlaceOrderResponse(orderId.value()));
    }

    @GetMapping("/{orderId}")
    ResponseEntity<OrderResponse> getOrder(@PathVariable String orderId) {
        var order = getOrderUseCase.getOrder(new GetOrderQuery(OrderId.of(orderId)));
        return ResponseEntity.ok(OrderResponse.from(order));
    }
}
```

## DTO Design

In this project, OpenAPI-generated DTOs use the `TO` (Transfer Object) suffix (e.g., `DraftMacroTimetableTO`, `VehicleTypeTO`), not `DTO`. Hand-written request/response DTOs may use `Request`/`Response` suffixes.

### Request DTOs

Belong to the web adapter. Contain validation annotations. Map to domain commands.

```java
public record PlaceOrderRequest(
    @NotBlank String customerId,
    @NotEmpty @Valid List<OrderItemRequest> items
) {
    public PlaceOrderCommand toCommand() {
        return new PlaceOrderCommand(
            CustomerId.of(customerId),
            items.stream()
                .map(i -> new OrderItemCommand(
                    ProductId.of(i.productId()), i.quantity()))
                .toList()
        );
    }
}

public record OrderItemRequest(
    @NotBlank String productId,
    @Min(1) int quantity
) {}
```

### Response DTOs

Separate from request DTOs. Map from domain objects. Never expose domain entities directly.

```java
public record OrderResponse(
    String orderId,
    String status,
    List<OrderItemResponse> items,
    String totalPrice
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
            order.getId().value(),
            order.getStatus().name(),
            order.getItems().stream()
                .map(OrderItemResponse::from)
                .toList(),
            order.totalPrice().amount().toPlainString()
        );
    }
}
```

### Mapping Approaches

Two common approaches. Both valid. Pick one per project.

**Manual mapping** (explicit, no magic):
```java
// In the request DTO
public PlaceOrderCommand toCommand() { ... }

// In the response DTO
public static OrderResponse from(Order order) { ... }
```

**MapStruct** (generated, less boilerplate):
```java
@Mapper(componentModel = "spring")
public interface OrderWebMapper {
    PlaceOrderCommand toCommand(PlaceOrderRequest request);
    OrderResponse toResponse(Order order);
}
```

Both keep mapping in the adapter layer. Domain objects never know about DTOs.

## Error Handling

Use `@ControllerAdvice` to map domain exceptions to HTTP responses.

In this project, use `ProblemDetailConverter.fromBusinessError()` to convert `BusinessError` instances into RFC 7807/9457 ProblemDetail responses. Controllers call `fromBusinessError(error)` rather than constructing ProblemDetail manually. Business error classes are annotated with `@ErrorResponseStatusCode` to declare their HTTP status mapping. `ProblemDetailConverter` reads this annotation to determine the correct HTTP status.

### Option A: RFC 9457 Problem Detail (Spring Boot 3.x built-in)

```java
@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(OrderNotFoundException.class)
    ProblemDetail handleNotFound(OrderNotFoundException ex) {
        var problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Order Not Found");
        problem.setProperty("orderId", ex.getOrderId().value());
        return problem;
    }

    @ExceptionHandler(IllegalStateException.class)
    ProblemDetail handleConflict(IllegalStateException ex) {
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleBadRequest(IllegalArgumentException ex) {
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST, ex.getMessage());
    }
}
```

### Option B: Custom Error Response

```java
public record ErrorResponse(
    String error,
    String message,
    Instant timestamp
) {
    public static ErrorResponse of(String error, String message) {
        return new ErrorResponse(error, message, Instant.now());
    }
}

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OrderNotFoundException.class)
    ResponseEntity<ErrorResponse> handleNotFound(OrderNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.of("NOT_FOUND", ex.getMessage()));
    }
}
```

### Domain Exception to HTTP Status Mapping

| Domain Exception | HTTP Status | When |
|-----------------|-------------|------|
| `*NotFoundException` | 404 Not Found | Resource doesn't exist |
| `IllegalArgumentException` | 400 Bad Request | Invalid input from client |
| `IllegalStateException` | 409 Conflict | Business rule violation (e.g., order already submitted) |
| Validation failure (`@Valid`) | 422 Unprocessable Entity | Request structure valid but content invalid |
| Unexpected exception | 500 Internal Server Error | Bug or infrastructure failure |

## Input Validation

Validation annotations (`@Valid`, `@NotNull`) only at API boundary on request DTOs. Domain validation uses Guard pattern (see domain-driven-design skill).

### Bean Validation on DTOs

```java
public record CreateUserRequest(
    @NotBlank @Email String email,
    @NotBlank @Size(min = 2, max = 100) String name,
    @NotNull @Min(18) Integer age
) {}
```

### Custom Validators

```java
@Target({FIELD, PARAMETER})
@Retention(RUNTIME)
@Constraint(validatedBy = ValidCurrencyValidator.class)
public @interface ValidCurrency {
    String message() default "Invalid currency code";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

public class ValidCurrencyValidator
        implements ConstraintValidator<ValidCurrency, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext ctx) {
        if (value == null) return true; // @NotNull handles null
        try {
            Currency.getInstance(value);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
```

### Validation Error Response

Override `handleMethodArgumentNotValid` in your `@ControllerAdvice`:

```java
@Override
protected ResponseEntity<Object> handleMethodArgumentNotValid(
        MethodArgumentNotValidException ex,
        HttpHeaders headers,
        HttpStatusCode status,
        WebRequest request) {
    var errors = ex.getBindingResult().getFieldErrors().stream()
        .map(e -> Map.of(
            "field", e.getField(),
            "message", e.getDefaultMessage(),
            "rejected", String.valueOf(e.getRejectedValue())))
        .toList();

    var problem = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
    problem.setTitle("Validation Failed");
    problem.setProperty("errors", errors);
    return ResponseEntity.unprocessableEntity().body(problem);
}
```

## Pagination

```java
@GetMapping
ResponseEntity<Page<OrderResponse>> listOrders(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
    var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
    var orders = getOrdersUseCase.getOrders(pageable);
    return ResponseEntity.ok(orders.map(OrderResponse::from));
}
```

## HTTP Status Codes

| Operation | Success Status | Response Body |
|-----------|---------------|---------------|
| Create resource (POST) | 201 Created | Created resource + Location header |
| Get resource (GET) | 200 OK | Resource |
| Update resource (PUT/PATCH) | 200 OK | Updated resource |
| Delete resource (DELETE) | 204 No Content | Empty |
| List resources (GET) | 200 OK | Page/List |

## API Versioning

Use URL versioning for clarity:

```java
@RestController
@RequestMapping("/api/v1/orders")   // Version in URL
public class OrderController { ... }
```

## OpenAPI Documentation

```java
@Operation(summary = "Place a new order")
@ApiResponses({
    @ApiResponse(responseCode = "201", description = "Order created"),
    @ApiResponse(responseCode = "400", description = "Invalid request"),
    @ApiResponse(responseCode = "404", description = "Product not found")
})
@PostMapping
ResponseEntity<PlaceOrderResponse> placeOrder(
        @Valid @RequestBody PlaceOrderRequest request) { ... }
```

## Resource Naming

```
GET    /api/v1/orders              # List orders
POST   /api/v1/orders              # Create order
GET    /api/v1/orders/{id}         # Get order
PUT    /api/v1/orders/{id}         # Replace order
PATCH  /api/v1/orders/{id}         # Update order
DELETE /api/v1/orders/{id}         # Delete order
GET    /api/v1/orders/{id}/items   # List order items (nested)
```

- Plural nouns for collections
- No verbs in URLs (use HTTP methods)
- Nested resources for parent-child relationships

## Security

- OAuth2 JWT resource server for all API endpoints. Service-to-service communication uses client credentials grant.
- Actuator (`/actuator/**`) and Togglz console are exempt (`permitAll`). All other endpoints require authentication.
- Security disabled on `local` profile (`@Profile("!local")`) for local development without OAuth2.

## Relationship to Other Skills

- **java-hexagonal-architecture**: The controller IS the driving (input) adapter. This skill details how to implement it. The hex-arch skill defines where it lives and the dependency rules it follows.
- **narrow-integration-testing**: Test controllers using `@WebMvcTest` + MockMvc. Mock the input port (use case) to test HTTP translation in isolation.
- **archunit-enforcement**: ArchUnit rules verify controllers live in `..adapter.in.web..` and follow naming conventions.

## Rules

1. **Controller has zero business logic.** If there's an `if` statement about business rules, it belongs in the domain.
2. **DTOs belong to the adapter.** Never reuse across adapters (web DTO vs. persistence entity).
3. **Request and response DTOs are separate.** Even if they look similar today.
4. **Mapping happens in the adapter.** Domain objects don't know about DTOs.
5. **Validate at the boundary.** Use `@Valid` + Bean Validation on request DTOs.
6. **Domain exceptions map to HTTP status codes.** Via `@ControllerAdvice`, not in the controller.
7. **Never expose domain entities as JSON.** Always map to a response DTO.
