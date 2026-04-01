---
name: mutation-testing
description: Use when evaluating test quality, running mutation testing, interpreting mutation coverage reports, or writing tests that survive mutation analysis. Triggers on Pitest, PIT, mutation coverage, mutation score, surviving mutants, test strength, test effectiveness, and any discussion about whether tests actually verify behavior (not just execute code). Tool-agnostic with Pitest as primary example.
tags: [testing, quality, mutation]
categories: [testing, quality]
---

# Mutation Testing

## Core Principle

Line coverage tells you code was executed. Mutation testing tells you tests actually verify behavior. A test that executes code but doesn't assert on outcomes is useless -- mutation testing exposes this.

## How It Works

1. **Mutate**: The tool modifies production code in small ways (mutants)
2. **Test**: Run the test suite against each mutant
3. **Evaluate**: If tests fail, the mutant is "killed" (good). If tests pass, the mutant "survived" (bad -- tests don't catch the change)

```
Production Code              Mutant                        Test Result
─────────────────           ─────────────────              ───────────
if (age >= 18)       →      if (age > 18)                  Tests pass? BAD
return a + b;        →      return a - b;                  Tests fail? GOOD
list.add(item);      →      // removed                     Tests pass? BAD
return true;         →      return false;                  Tests fail? GOOD
```

## Common Mutant Types

| Mutant Type | What It Does | Example |
|-------------|-------------|---------|
| Conditional boundary | Changes `>=` to `>`, `<=` to `<` | `if (age >= 18)` → `if (age > 18)` |
| Negate conditional | Flips conditions | `if (a == b)` → `if (a != b)` |
| Math operator | Changes `+` to `-`, `*` to `/` | `return a + b` → `return a - b` |
| Return value | Changes returned value | `return true` → `return false` |
| Void method call | Removes method call | `list.add(item)` → removed |
| Constructor call | Replaces with null | `new Money(10)` → `null` |
| Increment/decrement | Changes `++` to `--` | `i++` → `i--` |

## Running Mutation Tests

### Pitest (Java -- most common)

**Maven**:
```xml
<plugin>
    <groupId>org.pitest</groupId>
    <artifactId>pitest-maven</artifactId>
    <version>${pitest.version}</version>
    <dependencies>
        <dependency>
            <groupId>org.pitest</groupId>
            <artifactId>pitest-junit5-plugin</artifactId>
            <version>${pitest-junit5.version}</version>
        </dependency>
    </dependencies>
    <configuration>
        <targetClasses>
            <param>com.company.product.*</param>
        </targetClasses>
        <targetTests>
            <param>com.company.product.*</param>
        </targetTests>
        <mutators>
            <mutator>DEFAULTS</mutator>
        </mutators>
    </configuration>
</plugin>
```

```bash
mvn org.pitest:pitest-maven:mutationCoverage
```

**Gradle**:
```groovy
plugins {
    id 'info.solidsoft.pitest' version '1.15.0'
}

pitest {
    junit5PluginVersion = '1.2.1'
    targetClasses = ['com.company.product.*']
    targetTests = ['com.company.product.*']
    mutators = ['DEFAULTS']
}
```

```bash
./gradlew pitest
```

**Report**: Open `target/pit-reports/index.html` (Maven) or `build/reports/pitest/index.html` (Gradle).

### Other tools

- **Stryker** (JavaScript/TypeScript): `npx stryker run`
- **mutmut** (Python): `mutmut run`
- **cargo-mutants** (Rust): `cargo mutants`

Concepts are identical across tools. Only configuration differs.

## Interpreting Results

### Mutation Score

```
Mutation Score = Killed Mutants / Total Mutants × 100%
```

| Score | Interpretation |
|-------|---------------|
| 90%+ | Strong tests. Most behavior verified. |
| 70-89% | Decent. Review surviving mutants. |
| 50-69% | Weak. Tests execute code but don't verify. |
| <50% | Tests are decorative. Rewrite needed. |

### Surviving Mutants -- What They Mean

Each surviving mutant reveals a specific gap:

| Surviving Mutant | What It Means | How to Kill It |
|-----------------|---------------|----------------|
| Conditional boundary changed | No test for boundary value | Add test at exact boundary (17 vs 18) |
| Negated conditional | No test for the false branch | Add test where condition is false |
| Return value changed | No assertion on return value | Assert on the returned value |
| Void method call removed | No test verifies side effect | Assert on the side effect (check state changed) |
| Math operator changed | No precision test | Assert on exact calculated value |

## Writing Mutation-Resistant Tests

### Assert on return values

```java
// Weak -- survives "return value" mutant
@Test
void should_calculate_total() {
    order.addItem(product, 2);
    order.totalPrice(); // No assertion!
}

// Strong -- kills the mutant
@Test
void should_calculate_total() {
    order.addItem(product, 2);
    assertThat(order.totalPrice().amount())
        .isEqualByComparingTo(new BigDecimal("59.98"));
}
```

### Test boundary values

```java
// Weak -- survives "conditional boundary" mutant
@Test
void should_allow_adult() {
    assertThat(isAdult(25)).isTrue();
}

// Strong -- kills boundary mutant (>= 18 vs > 18)
@Test
void should_allow_exactly_18() {
    assertThat(isAdult(18)).isTrue();
}

@Test
void should_reject_17() {
    assertThat(isAdult(17)).isFalse();
}
```

### Test both branches

```java
// Weak -- only tests happy path
@Test
void should_accept_valid_email() {
    assertThat(isValidEmail("user@example.com")).isTrue();
}

// Strong -- tests both branches
@Test
void should_accept_valid_email() {
    assertThat(isValidEmail("user@example.com")).isTrue();
}

@Test
void should_reject_invalid_email() {
    assertThat(isValidEmail("not-an-email")).isFalse();
}
```

### Verify side effects

```java
// Weak -- survives "void method call removed" mutant
@Test
void should_place_order() {
    service.placeOrder(command);
    // No verification that order was saved
}

// Strong -- kills the mutant
@Test
void should_place_order() {
    var orderId = service.placeOrder(command);
    var saved = orderRepository.findByIdRequired(orderId);
    assertThat(saved.getStatus()).isEqualTo(OrderStatus.SUBMITTED);
}
```

## When NOT to Chase 100%

Not all surviving mutants need killing:

| Situation | Action |
|-----------|--------|
| Equivalent mutant (change doesn't affect behavior) | Ignore -- false positive |
| Generated code (Lombok, MapStruct output) | Exclude from analysis |
| Logging statements | Exclude or ignore |
| Infrastructure/config code | Exclude from target classes |
| toString/hashCode/equals (if generated) | Exclude |

### Excluding packages (Pitest)

```xml
<excludedClasses>
    <param>com.company.product.*.config.*</param>
    <param>com.company.product.*.*Mapper</param>
</excludedClasses>
```

## CI Integration

### Fail build on threshold

```xml
<configuration>
    <mutationThreshold>80</mutationThreshold> <!-- Fail if below 80% -->
</configuration>
```

### Incremental mutation testing

Only test code changed since last run (faster CI):

```xml
<configuration>
    <withHistory>true</withHistory>
    <historyInputFile>target/pit-history.bin</historyInputFile>
    <historyOutputFile>target/pit-history.bin</historyOutputFile>
</configuration>
```

## Relationship to Other Skills

- **sociable-unit-testing**: Sociable tests with in-memory adapters are inherently better at killing mutants than mock-based tests. When you assert on real state in an in-memory repository (`orderRepository.findByIdRequired(orderId)`), a "void method call removed" mutant that deletes `repository.save(order)` is immediately caught -- the state simply isn't there. Mock-based `verify(repository).save(any())` catches the same mutant but tests interaction, not outcome.
- **test-driven-development**: TDD's test-first discipline naturally produces mutation-resistant tests because you see the test fail before writing code. If you write the assertion first (TDD), you're less likely to forget to assert on a return value or side effect.
- **narrow-integration-testing**: Mutation testing primarily targets domain and application layer code. Adapter code tested via narrow integration tests can be excluded from mutation analysis (see "Excluding packages" section).
- **verification-before-completion**: After killing surviving mutants, run the full mutation test suite and verify the score improved before claiming success.

## Workflow

1. Run mutation tests
2. Open HTML report
3. Find surviving mutants
4. For each surviving mutant:
   - Understand what the mutation changed
   - Determine if it's an equivalent mutant (ignore) or a real gap (fix)
   - Write a test that specifically kills the mutant
   - Re-run to confirm mutant is now killed
5. Repeat until satisfied with mutation score
