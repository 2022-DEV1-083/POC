## <!-- Source: obra/superpowers (MIT License) - https://github.com/obra/superpowers -->

name: test-driven-development
description: Use when implementing any feature or bugfix, before writing implementation code
tags: [testing, development, tdd]
categories: [testing, development]

---

> **Based on:** [obra/superpowers](https://github.com/obra/superpowers) (MIT License)

# Test-Driven Development (TDD)

## Overview

Write the test first. Watch it fail. Write minimal code to pass.

**Core principle:** If you didn't watch the test fail, you don't know if it tests the right thing.

**Violating the letter of the rules is violating the spirit of the rules.**

## When to Use

**Always:**

- New features
- Bug fixes
- Refactoring
- Behavior changes

**Exceptions (ask your human partner):**

- Throwaway prototypes
- Generated code
- Configuration files

Thinking "skip TDD just this once"? Stop. That's rationalization.

## The Iron Law

```
NO PRODUCTION CODE WITHOUT A FAILING TEST FIRST
```

Write code before the test? Delete it. Start over.

**No exceptions:**

- Don't keep it as "reference"
- Don't "adapt" it while writing tests
- Don't look at it
- Delete means delete

Implement fresh from tests. Period.

## Red-Green-Refactor

```dot
digraph tdd_cycle {
    rankdir=LR;
    red [label="RED\nWrite failing test", shape=box, style=filled, fillcolor="#ffcccc"];
    verify_red [label="Verify fails\ncorrectly", shape=diamond];
    green [label="GREEN\nMinimal code", shape=box, style=filled, fillcolor="#ccffcc"];
    verify_green [label="Verify passes\nAll green", shape=diamond];
    refactor [label="REFACTOR\nClean up", shape=box, style=filled, fillcolor="#ccccff"];
    next [label="Next", shape=ellipse];

    red -> verify_red;
    verify_red -> green [label="yes"];
    verify_red -> red [label="wrong\nfailure"];
    green -> verify_green;
    verify_green -> refactor [label="yes"];
    verify_green -> green [label="no"];
    refactor -> verify_green [label="stay\ngreen"];
    verify_green -> next;
    next -> red;
}
```

### RED - Write Failing Test

Write one minimal test showing what should happen.

<Good>
```typescript
test('retries failed operations 3 times', async () => {
  let attempts = 0;
  const operation = () => {
    attempts++;
    if (attempts < 3) throw new Error('fail');
    return 'success';
  };

const result = await retryOperation(operation);

expect(result).toBe('success');
expect(attempts).toBe(3);
});

````
Clear name, tests real behavior, one thing
</Good>

<Bad>
```typescript
test('retry works', async () => {
  const mock = jest.fn()
    .mockRejectedValueOnce(new Error())
    .mockRejectedValueOnce(new Error())
    .mockResolvedValueOnce('success');
  await retryOperation(mock);
  expect(mock).toHaveBeenCalledTimes(3);
});
````

Vague name, tests mock not code
</Bad>

**Requirements:**

- One behavior
- Clear name
- Real code (no mocks unless unavoidable)

**In hexagonal architecture projects:** Use the `sociable-unit-testing` skill to determine what kind of test to write. For domain/application logic: sociable unit test with in-memory adapters (no mocks). For adapter correctness: see `narrow-integration-testing` skill (mocking the port boundary is correct there).

### Verify RED - Watch It Fail

**MANDATORY. Never skip.**

Run the test. Use your project's test command:

```bash
# Java/Maven
mvn test -pl module -Dtest=ClassTest#method

# Java/Gradle
./gradlew test --tests "com.company.ClassTest.method"

# JavaScript/TypeScript
npm test path/to/test.test.ts

# Python (pytest)
pytest path/to/test_file.py::test_function_name

# Go
go test -run TestFunctionName ./path/to/package

# Rust (cargo)
cargo test test_function_name
```

Confirm:

- Test fails (not errors)
- Failure message is expected
- Fails because feature missing (not typos)

**Test passes?** You're testing existing behavior. Fix test.

**Test errors?** Fix error, re-run until it fails correctly.

### GREEN - Minimal Code

Write simplest code to pass the test.

Don't add features, refactor other code, or "improve" beyond the test.

### Verify GREEN - Watch It Pass

**MANDATORY.**

Run the same test command again.

Confirm:

- Test passes
- Other tests still pass
- Output pristine (no errors, warnings)

**Test fails?** Fix code, not test.

**Other tests fail?** Fix now.

### REFACTOR - Clean Up

After green only:

- Remove duplication
- Improve names
- Extract helpers

Keep tests green. Don't add behavior.

### Repeat

Next failing test for next feature.

## Good Tests

| Quality          | Good                                | Bad                                                 |
| ---------------- | ----------------------------------- | --------------------------------------------------- |
| **Minimal**      | One thing. "and" in name? Split it. | `test('validates email and domain and whitespace')` |
| **Clear**        | Name describes behavior             | `test('test1')`                                     |
| **Shows intent** | Demonstrates desired API            | Obscures what code should do                        |

## Why Order Matters

**"I'll write tests after to verify it works"**

Tests written after code pass immediately. Passing immediately proves nothing:

- Might test wrong thing
- Might test implementation, not behavior
- Might miss edge cases you forgot
- You never saw it catch the bug

Test-first forces you to see the test fail, proving it actually tests something.

**"I already manually tested all the edge cases"**

Manual testing is ad-hoc. You think you tested everything but:

- No record of what you tested
- Can't re-run when code changes
- Easy to forget cases under pressure
- "It worked when I tried it" ≠ comprehensive

Automated tests are systematic. They run the same way every time.

**"Deleting X hours of work is wasteful"**

Sunk cost fallacy. The time is already gone. Your choice now:

- Delete and rewrite with TDD (X more hours, high confidence)
- Keep it and add tests after (30 min, low confidence, likely bugs)

The "waste" is keeping code you can't trust. Working code without real tests is technical debt.

**"TDD is dogmatic, being pragmatic means adapting"**

TDD IS pragmatic:

- Finds bugs before commit (faster than debugging after)
- Prevents regressions (tests catch breaks immediately)
- Documents behavior (tests show how to use code)
- Enables refactoring (change freely, tests catch breaks)

"Pragmatic" shortcuts = debugging in production = slower.

**"Tests after achieve the same goals - it's spirit not ritual"**

No. Tests-after answer "What does this do?" Tests-first answer "What should this do?"

Tests-after are biased by your implementation. You test what you built, not what's required. You verify remembered edge cases, not discovered ones.

Tests-first force edge case discovery before implementing. Tests-after verify you remembered everything (you didn't).

30 minutes of tests after ≠ TDD. You get coverage, lose proof tests work.

## Common Rationalizations

| Excuse                                 | Reality                                                                 |
| -------------------------------------- | ----------------------------------------------------------------------- |
| "Too simple to test"                   | Simple code breaks. Test takes 30 seconds.                              |
| "I'll test after"                      | Tests passing immediately prove nothing.                                |
| "Tests after achieve same goals"       | Tests-after = "what does this do?" Tests-first = "what should this do?" |
| "Already manually tested"              | Ad-hoc ≠ systematic. No record, can't re-run.                           |
| "Deleting X hours is wasteful"         | Sunk cost fallacy. Keeping unverified code is technical debt.           |
| "Keep as reference, write tests first" | You'll adapt it. That's testing after. Delete means delete.             |
| "Need to explore first"                | Fine. Throw away exploration, start with TDD.                           |
| "Test hard = design unclear"           | Listen to test. Hard to test = hard to use.                             |
| "TDD will slow me down"                | TDD faster than debugging. Pragmatic = test-first.                      |
| "Manual test faster"                   | Manual doesn't prove edge cases. You'll re-test every change.           |
| "Existing code has no tests"           | You're improving it. Add tests for existing code.                       |

## Red Flags - STOP and Start Over

- Code before test
- Test after implementation
- Test passes immediately
- Can't explain why test failed
- Tests added "later"
- Rationalizing "just this once"
- "I already manually tested it"
- "Tests after achieve the same purpose"
- "It's about spirit not ritual"
- "Keep as reference" or "adapt existing code"
- "Already spent X hours, deleting is wasteful"
- "TDD is dogmatic, I'm being pragmatic"
- "This is different because..."

**All of these mean: Delete code. Start over with TDD.**

## Example: Bug Fix

**Bug:** Empty order can be submitted

### Java Example

**RED**

```java
@Test
void should_reject_empty_order_submission() {
    var order = new Order(OrderId.generate());
    // No items added

    assertThatThrownBy(() -> order.submit())
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Cannot submit empty order");
}
```

**Verify RED**

```bash
$ mvn test -Dtest=OrderTest#should_reject_empty_order_submission
FAIL: Expected IllegalStateException but no exception was thrown
```

**GREEN**

```java
public void submit() {
    if (items.isEmpty()) {
        throw new IllegalStateException("Cannot submit empty order");
    }
    this.status = OrderStatus.SUBMITTED;
}
```

**Verify GREEN**

```bash
$ mvn test -Dtest=OrderTest#should_reject_empty_order_submission
PASS
```

### Python Example (pytest)

**RED**

```python
def test_should_reject_empty_order_submission():
    order = Order(OrderId.generate())
    # No items added

    with pytest.raises(ValueError, match="Cannot submit empty order"):
        order.submit()
```

**Verify RED**

```bash
$ pytest test_order.py::test_should_reject_empty_order_submission
FAILED: ValueError not raised
```

**GREEN**

```python
def submit(self):
    if not self.items:
        raise ValueError("Cannot submit empty order")
    self.status = OrderStatus.SUBMITTED
```

**Verify GREEN**

```bash
$ pytest test_order.py::test_should_reject_empty_order_submission
PASSED
```

### Go Example

**RED**

```go
func TestOrder_ShouldRejectEmptyOrderSubmission(t *testing.T) {
    order := NewOrder(GenerateOrderID())
    // No items added

    err := order.Submit()
    if err == nil {
        t.Fatal("expected error, got nil")
    }
    if !errors.Is(err, ErrEmptyOrder) {
        t.Errorf("expected ErrEmptyOrder, got %v", err)
    }
    if !strings.Contains(err.Error(), "Cannot submit empty order") {
        t.Errorf("expected error message to contain 'Cannot submit empty order', got %v", err)
    }
}
```

**Verify RED**

```bash
$ go test -run TestOrder_ShouldRejectEmptyOrderSubmission
FAIL: expected error, got nil
```

**GREEN**

```go
func (o *Order) Submit() error {
    if len(o.Items) == 0 {
        return fmt.Errorf("Cannot submit empty order: %w", ErrEmptyOrder)
    }
    o.Status = OrderStatusSubmitted
    return nil
}
```

**Verify GREEN**

```bash
$ go test -run TestOrder_ShouldRejectEmptyOrderSubmission
PASS
```

### Rust Example

**RED**

```rust
#[test]
fn should_reject_empty_order_submission() {
    let mut order = Order::new(OrderId::generate());
    // No items added

    let result = order.submit();
    assert!(result.is_err());
    assert_eq!(
        result.unwrap_err().to_string(),
        "Cannot submit empty order"
    );
}
```

**Verify RED**

```bash
$ cargo test should_reject_empty_order_submission
FAILED: assertion failed: `result.is_err()`
```

**GREEN**

```rust
impl Order {
    pub fn submit(&mut self) -> Result<(), OrderError> {
        if self.items.is_empty() {
            return Err(OrderError::EmptyOrder(
                "Cannot submit empty order".to_string()
            ));
        }
        self.status = OrderStatus::Submitted;
        Ok(())
    }
}
```

**Verify GREEN**

```bash
$ cargo test should_reject_empty_order_submission
PASSED
```

**REFACTOR** (applies to all languages)
Extract validation if multiple state transitions need similar checks.

## Verification Checklist

Before marking work complete:

- [ ] Every new function/method has a test
- [ ] Watched each test fail before implementing
- [ ] Each test failed for expected reason (feature missing, not typo)
- [ ] Wrote minimal code to pass each test
- [ ] All tests pass
- [ ] Output pristine (no errors, warnings)
- [ ] Tests use real code (mocks only if unavoidable)
- [ ] Edge cases and errors covered

Can't check all boxes? You skipped TDD. Start over.

## When Stuck

| Problem                | Solution                                                             |
| ---------------------- | -------------------------------------------------------------------- |
| Don't know how to test | Write wished-for API. Write assertion first. Ask your human partner. |
| Test too complicated   | Design too complicated. Simplify interface.                          |
| Must mock everything   | Code too coupled. Use dependency injection.                          |
| Test setup huge        | Extract helpers. Still complex? Simplify design.                     |

## Debugging Integration

Bug found? Write failing test reproducing it. Follow TDD cycle. Test proves fix and prevents regression.

Never fix bugs without a test.

## Testing Anti-Patterns

When adding mocks or test utilities, read @testing-anti-patterns.md to avoid common pitfalls:

- Testing mock behavior instead of real behavior
- Adding test-only methods to production classes
- Mocking without understanding dependencies

## Relationship to Other Skills

- **sociable-unit-testing** - WHAT to test for domain/application logic in Java: real collaborators, in-memory adapters, no mocks inside the hexagon.
- **narrow-integration-testing** - WHAT to test for adapters: one adapter at a time against real infrastructure. Mocking the port boundary is correct there.
- **mutation-testing** - HOW to verify test quality after TDD: run mutation tests to confirm your tests actually catch behavioral changes.
- **verification-before-completion** - Forces you to actually run the test suite and see the output before claiming success.
- **systematic-debugging** - When a test fails unexpectedly during TDD, use systematic debugging instead of guessing.

## Final Rule

```
Production code → test exists and failed first
Otherwise → not TDD
```

No exceptions without your human partner's permission.

## Sources & References

This skill was sourced from:

- [obra/superpowers](https://github.com/obra/superpowers) (MIT License) — A collection of AI agent skills by Jesse Vincent
