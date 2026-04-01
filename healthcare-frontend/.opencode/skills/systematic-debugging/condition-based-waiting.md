<!-- Source: obra/superpowers (MIT License) - https://github.com/obra/superpowers -->

# Condition-Based Waiting

## Overview

Flaky tests often guess at timing with arbitrary delays. This creates race conditions where tests pass on fast machines but fail under load or in CI.

**Core principle:** Wait for the actual condition you care about, not a guess about how long it takes.

## When to Use

**Use when:**

- Tests have arbitrary delays (`Thread.sleep`, `setTimeout`, `time.sleep()`)
- Tests are flaky (pass sometimes, fail under load)
- Tests timeout when run in parallel
- Waiting for async operations to complete

**Don't use when:**

- Testing actual timing behavior (debounce, throttle intervals)
- Always document WHY if using arbitrary timeout

## Core Pattern

```java
// ❌ BEFORE: Guessing at timing
Thread.sleep(500);
var result = getResult();
assertThat(result).isNotNull();

// ✅ AFTER: Waiting for condition
await().atMost(5, SECONDS)
    .until(() -> getResult() != null);
var result = getResult();
assertThat(result).isNotNull();
```

## Quick Patterns

| Scenario          | Pattern                                                                |
| ----------------- | ---------------------------------------------------------------------- |
| Wait for event    | `await().until(() -> events.stream().anyMatch(e -> e.type() == DONE))` |
| Wait for state    | `await().until(() -> machine.getState() == READY)`                     |
| Wait for count    | `await().until(() -> items.size() >= 5)`                               |
| Wait for file     | `await().until(() -> Files.exists(path))`                              |
| Complex condition | `await().until(() -> obj.isReady() && obj.getValue() > 10)`            |

## Implementation

Using Awaitility (Java):

```java
// Add dependency: org.awaitility:awaitility

import static org.awaitility.Awaitility.await;
import static java.util.concurrent.TimeUnit.SECONDS;

await()
    .atMost(5, SECONDS)
    .pollInterval(100, MILLISECONDS)
    .until(() -> orderRepository.findById(orderId).isPresent());
```

Generic polling function:

```java
public static <T> T waitFor(
        Supplier<T> condition,
        String description,
        Duration timeout) {
    Instant start = Instant.now();
    while (true) {
        T result = condition.get();
        if (result != null) return result;
        if (Duration.between(start, Instant.now()).compareTo(timeout) > 0) {
            throw new AssertionError(
                "Timeout waiting for " + description + " after " + timeout);
        }
        try { Thread.sleep(10); } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}
```

## Common Mistakes

**Polling too fast:** `Thread.sleep(1)` - wastes CPU. Fix: Poll every 10-100ms.

**No timeout:** Loop forever if condition never met. Fix: Always include timeout with clear error.

**Stale data:** Cache state before loop. Fix: Call getter inside loop for fresh data.

## When Arbitrary Timeout IS Correct

```java
// Tool ticks every 100ms - need 2 ticks to verify partial output
await().until(() -> toolStarted()); // First: wait for condition
Thread.sleep(200);                   // Then: wait for timed behavior
// 200ms = 2 ticks at 100ms intervals - documented and justified
```

**Requirements:**

1. First wait for triggering condition
2. Based on known timing (not guessing)
3. Comment explaining WHY
