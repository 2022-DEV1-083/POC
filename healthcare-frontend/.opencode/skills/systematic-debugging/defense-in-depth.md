<!-- Source: obra/superpowers (MIT License) - https://github.com/obra/superpowers -->

# Defense-in-Depth Validation

## Overview

When you fix a bug caused by invalid data, adding validation at one place feels sufficient. But that single check can be bypassed by different code paths, refactoring, or mocks.

**Core principle:** Validate at EVERY layer data passes through. Make the bug structurally impossible.

## Why Multiple Layers

Single validation: "We fixed the bug"
Multiple layers: "We made the bug impossible"

## The Four Layers

### Layer 1: Entry Point Validation

**Purpose:** Reject obviously invalid input at API boundary

```java
public OrderId placeOrder(PlaceOrderCommand command) {
    Objects.requireNonNull(command, "command must not be null");
    if (command.items().isEmpty()) {
        throw new IllegalArgumentException("items must not be empty");
    }
    // ... proceed
}
```

### Layer 2: Business Logic Validation

**Purpose:** Ensure data makes sense for this operation

```java
public void submit() {
    if (items.isEmpty()) {
        throw new IllegalStateException("Cannot submit empty order");
    }
    if (status != OrderStatus.DRAFT) {
        throw new IllegalStateException("Order already submitted");
    }
    this.status = OrderStatus.SUBMITTED;
}
```

### Layer 3: Environment Guards

**Purpose:** Prevent dangerous operations in specific contexts

```java
// In tests, refuse destructive operations outside temp directories
if ("test".equals(System.getProperty("env"))) {
    Path normalized = directory.toAbsolutePath().normalize();
    if (!normalized.startsWith(Path.of(System.getProperty("java.io.tmpdir")))) {
        throw new IllegalStateException(
            "Refusing operation outside temp dir during tests: " + directory);
    }
}
```

### Layer 4: Debug Instrumentation

**Purpose:** Capture context for forensics

```java
log.debug("About to persist order: id={}, items={}, status={}, caller={}",
    order.getId(), order.getItems().size(), order.getStatus(),
    Thread.currentThread().getStackTrace()[2]);
```

## Applying the Pattern

When you find a bug:

1. **Trace the data flow** - Where does bad value originate? Where used?
2. **Map all checkpoints** - List every point data passes through
3. **Add validation at each layer** - Entry, business, environment, debug
4. **Test each layer** - Try to bypass layer 1, verify layer 2 catches it

## Key Insight

All four layers are often necessary. During testing, each layer catches bugs the others miss:

- Different code paths bypass entry validation
- Mocks bypass business logic checks
- Edge cases on different platforms need environment guards
- Debug logging identifies structural misuse

**Don't stop at one validation point.** Add checks at every layer.
