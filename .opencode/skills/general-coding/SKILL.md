---
name: general-coding
description: Use for all coding, programming, code implementations, automated testing implementations, and software development tasks. Provides foundational guidance on clean architecture, design patterns, automated testing patterns, and TDD-driven development. Always apply this skill first, then use other relevant skills as needed.
tags: [coding, development, architecture, testing, tdd, clean-code]
categories: [development, architecture, testing]
---

# General Coding Skill

## Core Principle

All code should follow clean architecture principles, proper design patterns, comprehensive automated testing, and a test-driven development (TDD) approach. This skill provides the foundation for all coding work and references other specialized skills for specific aspects.

## When to Use

**Always use this skill when:**
- Writing new code or features
- Implementing bug fixes
- Refactoring existing code
- Writing automated tests
- Making architectural decisions
- Designing new components or modules
- Reviewing code for quality

This skill should be applied first, then supplemented with other relevant skills from `.opencode/skills/` as needed.

## Fundamental Approach

### 1. Test-Driven Development (TDD) First

**Always start with TDD.** Before writing any production code:

1. **Use the `test-driven-development` skill** - Follow the Red-Green-Refactor cycle strictly
2. Write a failing test first
3. Watch it fail (verify the failure is expected)
4. Write minimal code to pass
5. Watch it pass
6. Refactor while keeping tests green

**Never write production code without a failing test first.** This is non-negotiable.

See `.opencode/skills/test-driven-development/SKILL.md` for complete TDD guidance.

### 2. Architecture and Design Decisions

**For high-level architectural decisions, use the `architecture` skill. For domain modelling, use the `domain-driven-design` skill.**

When making architectural choices, designing components, or evaluating design patterns:
1. **Use the `architecture` skill** - Follow systematic decision-making process
2. Analyze 2-3 different options
3. Evaluate against codebase and user preferences
4. Document the architecture decision
5. Provide implementation insights

When implementing business logic, defining domain models, or splitting bounded contexts:
1. **Use the `domain-driven-design` skill** - Follow DDD tactical and strategic patterns
2. Model the domain using ubiquitous language
3. Identify aggregates, entities, and value objects
4. Enforce invariants inside aggregates
5. Use domain events for cross-aggregate communication

See `.opencode/skills/architecture/SKILL.md` for complete architectural guidance.
See `.opencode/skills/domain-driven-design/SKILL.md` for complete DDD guidance.

#### Clean Architecture Principles

Apply clean architecture to organize code:

#### Layered Architecture
```
┌─────────────────────────────────────┐
│     Presentation/API Layer          │  ← Controllers, REST endpoints
├─────────────────────────────────────┤
│     Application/Use Case Layer      │  ← Business logic, orchestration
├─────────────────────────────────────┤
│     Domain/Entity Layer             │  ← Core business entities, rules
├─────────────────────────────────────┤
│     Infrastructure Layer             │  ← Database, external services
└─────────────────────────────────────┘
```

#### Dependency Rule
- Dependencies point inward (toward the domain)
- Outer layers depend on inner layers
- Inner layers never depend on outer layers
- Use dependency inversion (interfaces/ports) at boundaries

#### Hexagonal Architecture (Ports & Adapters)
- **Ports**: Interfaces defining contracts (input/output ports)
- **Adapters**: Implementations of ports (REST controllers, JPA repositories, HTTP clients)
- **Domain**: Core business logic, independent of infrastructure

#### Loose Coupling
- Always prioritize loose coupling between components
- Depend on abstractions (interfaces), not concrete implementations
- Use dependency injection, events, and ports/adapters to achieve loose coupling

### 3. Design Patterns

Apply appropriate design patterns judiciously:

#### Creational Patterns
- **Factory**: Create objects without specifying exact classes
- **Builder**: Construct complex objects step by step
- **Dependency Injection**: Invert control of dependencies

#### Structural Patterns
- **Adapter**: Translate between incompatible interfaces
- **Facade**: Provide simplified interface to complex subsystem
- **Repository**: Abstract data access layer

#### Behavioral Patterns
- **Strategy**: Define family of algorithms, make them interchangeable
- **Observer**: Notify multiple objects about state changes
- **Command**: Encapsulate requests as objects

**Guideline**: Use patterns to solve problems, not to show off. If a pattern doesn't solve a real problem, don't use it. **For architectural pattern decisions, use the `architecture` skill to analyze options and make informed choices.**

### 4. Automated Testing Strategy

Use a comprehensive testing strategy with multiple test types:

#### Test Pyramid
```
        /\
       /  \      E2E Tests (few)
      /────\
     /      \    Integration Tests (some)
    /────────\
   /          \   Unit Tests (many)
  /────────────\
```

#### Unit Tests (Sociable)
- **Use `sociable-unit-testing` skill** for domain/application logic
- Test real objects collaborating together
- Mock only at architectural boundaries (databases, HTTP, messaging)
- Use in-memory adapters instead of mocks for ports
- **Every `CommandProcessor` MUST have a corresponding sociable test extending `AbstractProcessorTest`** — the Processor is the mandatory entry point for testing use-case logic. A new use case is not considered complete without its Processor test.

See `.opencode/skills/sociable-unit-testing/SKILL.md` for details.

#### Integration Tests (Narrow)
- **Use `narrow-integration-testing` skill** for adapters
- Test one adapter at a time against real infrastructure
- Verify correct translation between external systems and domain
- Use Testcontainers for databases, WireMock for HTTP

See `.opencode/skills/narrow-integration-testing/SKILL.md` for details.

#### Test Quality Verification
- **Use `mutation-testing` skill** to verify test quality
- Run mutation tests to ensure tests actually catch behavioral changes
- Aim for high mutation score, not just line coverage

See `.opencode/skills/mutation-testing/SKILL.md` for details.

### 5. Code Quality Standards

#### SOLID Principles
- **S**ingle Responsibility: One reason to change
- **O**pen/Closed: Open for extension, closed for modification
- **L**iskov Substitution: Subtypes must be substitutable
- **I**nterface Segregation: Many specific interfaces > one general
- **D**ependency Inversion: Depend on abstractions, not concretions

#### Clean Code Practices
- **Meaningful names**: Variables, functions, classes should reveal intent
- **Small functions**: Do one thing, do it well
- **Comments**: Explain why, not what (code should be self-documenting)
- **No duplication**: DRY (Don't Repeat Yourself)
- **Error handling**: Fail fast, handle errors explicitly
- **Minimize inline comments**: This codebase targets near-zero inline comments; code should be self-documenting. Javadoc is not required.
- **Prefer immutable objects**: Use `final` for fields. Use Java records for DTOs and commands. Avoid `@Setter`; use `@Getter` with Lombok.
- **Method length**: Methods should typically be 5-30 lines. Complex business logic methods may reach up to 50 lines, but prefer extraction.
- **Nullability**: Use `Optional<T>` for nullable returns. Use `@NonNull` (Lombok) or `Objects.requireNonNull()` for parameters. Avoid returning null.

#### Code Organization
- Group related functionality together
- Separate concerns (presentation, business logic, data access)
- Use packages/modules to enforce boundaries
- Keep dependencies minimal and explicit

#### Java Code Style
- Opening brace on same line (K&R/Egyptian style).

#### Java Naming Conventions
- Static final fields use `ALL_CAPS_WITH_UNDERSCORES`
- Prefix abstract base classes with `Abstract` (e.g., `AbstractBusinessError`, `AbstractProcessorTest`)
- JPA attribute converters use `Converter` suffix (e.g., `DurationConverter`, `LoadingTypeConverter`)
- Enums: PascalCase singular noun (e.g., `Language`, `TractionDirection`). Enum values in ALL_CAPS (e.g., `DUTCH`, `FRENCH`)
- Business domain errors use `Error` suffix (e.g., `NoRouteFoundError`). Technical failures use `Exception` suffix (e.g., `TrainPlanningException`)
- Event subscriber classes use `Listener` suffix (e.g., `AcceptedDraftRemovalListener`, `AuditListener`)
- Business logic coordination classes use `Service` suffix (e.g., `DraftTrainVariantService`). Domain services in `domain/service/`, application services in `application/service/`
- Name booleans with positive phrasing (e.g., `isActive` not `isNotActive`)
- Use plural form for collection constants
- Boolean methods use `is`, `has`, `can`, or `should` prefix
- Business operation methods use verb or verbPhrase in camelCase (e.g., `createDraftTrainVariantFrom()`, `calculateRouteFor()`)
- Static factory methods use descriptive names (e.g., `newDraftTrainVariantUuid()`, `fromBusinessError()`), not generic `of()`
- Boolean variables use `is`, `has`, `should`, `can` prefix or descriptive adjective
- Collection variables use plural nouns
- Local variables use camelCase, descriptive but concise
- Method parameters use camelCase and match ubiquitous domain language

#### Lombok Usage
- Use `@AllArgsConstructor` or `@RequiredArgsConstructor` for dependency injection
- Use `@Getter` but avoid `@Data` (it adds `@Setter`, `@EqualsAndHashCode`)
- The project-level `lombok.config` adds `@LombokGenerated` for coverage exclusion

#### Project Conventions
- Three-language support (EN, FR, NL). Message files: `messages_{locale}.properties` in `train-planning-application-domain/src/main/resources`
- Use Java `MessageFormat` with `{0}` placeholders for parameterized messages
- Logback with simple CONSOLE appender in tests (`logback-test.xml`). Logstash JSON encoder in production
- Use SLF4J for logging. Inject logger via Lombok `@Slf4j` annotation
- Micrometer with Prometheus exporter for observability
- Root-level config (`.editorconfig`, `lombok.config`). Module-specific config (`application.yml`, `messages*.properties`) in `src/main/resources/`
- Spring config and i18n files in `src/main/resources/`
- Base package: `be.infrabel.upmng.trainplanning`

### 6. Verification Before Completion

**Always verify your work:**

1. **Use `verification-before-completion` skill** - Never claim success without verification
2. Run the full test suite
3. Check for errors, warnings, or failures
4. Verify all tests pass
5. Check code quality metrics if available
6. Review your changes

See `.opencode/skills/verification-before-completion/SKILL.md` for details.

### 7. Systematic Debugging

When tests fail or bugs appear:

1. **Use `systematic-debugging` skill** - Don't guess, trace systematically
2. Reproduce the issue with a test
3. Trace execution path
4. Identify root cause
5. Fix with TDD (write failing test first)

See `.opencode/skills/systematic-debugging/SKILL.md` for debugging techniques.

## Workflow Summary

For any coding task, follow this workflow:

```
1. Understand requirements
   ↓
2. Apply TDD (test-driven-development skill)
   ├─ Write failing test
   ├─ Verify it fails correctly
   ├─ Write minimal code
   ├─ Verify it passes
   └─ Refactor
   ↓
3. Choose appropriate test type
   ├─ Domain/Application logic → sociable-unit-testing
   └─ Adapters → narrow-integration-testing
   ↓
4. Apply clean architecture principles
   ├─ Organize by layers
   ├─ Enforce dependency rule
   └─ Use ports & adapters
   ↓
5. Make architectural decisions (if needed)
   ├─ Use architecture skill for high-level decisions
   ├─ Analyze 2-3 options
   ├─ Evaluate against codebase and preferences
   └─ Document decisions
   ↓
6. Apply design patterns (if needed)
   ├─ Solve real problems
   └─ Don't over-engineer
   ↓
7. Verify quality
   ├─ Run mutation testing
   └─ Check test coverage
   ↓
8. Verify completion (verification-before-completion skill)
   ├─ All tests pass
   ├─ No errors/warnings
   └─ Code review ready
```

## Skill Integration

This skill works together with other skills:

| Skill | When to Use |
|-------|-------------|
| **test-driven-development** | Always - before writing any production code |
| **architecture** | Making architectural decisions, designing components, evaluating design patterns |
| **domain-driven-design** | Implementing business logic, defining domain models, splitting bounded contexts |
| **sociable-unit-testing** | Writing unit tests for domain/application logic |
| **narrow-integration-testing** | Writing tests for adapters (persistence, HTTP, messaging) |
| **mutation-testing** | Verifying test quality after writing tests |
| **verification-before-completion** | Before marking any task complete |
| **systematic-debugging** | When tests fail or bugs are found |
| **code-mentor-communication** | Always - when communicating findings, feedback, or advice to the developer |

## Red Flags - Stop and Reconsider

- Writing code before tests
- Skipping TDD "just this once"
- Mocking internal collaborators (use sociable testing)
- Testing implementation details instead of behavior
- Violating dependency rule (outer layers depending on inner)
- Making architectural decisions without analyzing multiple options
- Over-engineering with unnecessary patterns
- Claiming completion without verification
- Guessing at bugs instead of systematic debugging

## Example: Implementing a New Feature

**Feature**: Add order cancellation capability

**Note**: While examples below use specific languages, the TDD, architecture, and testing principles apply universally across all languages.

### Java Example

1. **Apply TDD** (`test-driven-development` skill):
   ```java
   @Test
   void should_cancel_order_when_in_pending_state() {
       var order = new Order(OrderId.generate(), OrderStatus.PENDING);

       order.cancel();

       assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
   }
   ```
   Run test → fails → implement → passes

2. **Choose test type** (`sociable-unit-testing` skill):
   - This is domain logic → use sociable unit test
   - Use real Order entity, no mocks

3. **Apply clean architecture**:
   - Domain: Order entity with cancel() method
   - Application: CancelOrderUseCase orchestrates
   - Adapter: REST controller calls use case

4. **Verify** (`verification-before-completion` skill):
   - All tests pass
   - Run mutation tests (`mutation-testing` skill)
   - Check coverage

### Python Example

1. **Apply TDD** (`test-driven-development` skill):
   ```python
   def test_should_cancel_order_when_in_pending_state():
       order = Order(OrderId.generate(), OrderStatus.PENDING)

       order.cancel()

       assert order.status == OrderStatus.CANCELLED
   ```
   Run test → fails → implement → passes

2. **Choose test type** (`sociable-unit-testing` skill):
   - This is domain logic → use sociable unit test
   - Use real Order entity, no mocks

3. **Apply clean architecture**:
   - Domain: Order entity with cancel() method
   - Application: CancelOrderUseCase orchestrates
   - Adapter: REST controller (FastAPI) calls use case

4. **Verify** (`verification-before-completion` skill):
   - All tests pass
   - Run mutation tests (mutmut)
   - Check coverage

### TypeScript Example

1. **Apply TDD** (`test-driven-development` skill):
   ```typescript
   it("should cancel order when in pending state", () => {
     const order = new Order(OrderId.generate(), OrderStatus.PENDING);

     order.cancel();

     expect(order.getStatus()).toBe(OrderStatus.CANCELLED);
   });
   ```
   Run test → fails → implement → passes

2. **Choose test type** (`sociable-unit-testing` skill):
   - This is domain logic → use sociable unit test
   - Use real Order entity, no mocks

3. **Apply clean architecture**:
   - Domain: Order entity with cancel() method
   - Application: CancelOrderUseCase orchestrates
   - Adapter: REST controller (Express) calls use case

4. **Verify** (`verification-before-completion` skill):
   - All tests pass
   - Run mutation tests (Stryker)
   - Check coverage

### Go Example

1. **Apply TDD** (`test-driven-development` skill):
   ```go
   func TestOrder_ShouldCancelWhenInPendingState(t *testing.T) {
       order := NewOrder(GenerateOrderID(), OrderStatusPending)

       err := order.Cancel()
       if err != nil {
           t.Fatalf("unexpected error: %v", err)
       }

       if order.Status != OrderStatusCancelled {
           t.Errorf("expected status %v, got %v", OrderStatusCancelled, order.Status)
       }
   }
   ```
   Run test → fails → implement → passes

2. **Choose test type** (`sociable-unit-testing` skill):
   - This is domain logic → use sociable unit test
   - Use real Order entity, no mocks

3. **Apply clean architecture**:
   - Domain: Order entity with Cancel() method
   - Application: CancelOrderUseCase orchestrates
   - Adapter: REST controller (Gin) calls use case

4. **Verify** (`verification-before-completion` skill):
   - All tests pass
   - Run mutation tests (if available)
   - Check coverage

## Final Checklist

Before considering any coding task complete:

- [ ] Followed TDD (test-driven-development skill)
- [ ] Used appropriate test type (sociable-unit-testing or narrow-integration-testing)
- [ ] Applied clean architecture principles
- [ ] Used design patterns appropriately (if needed)
- [ ] All tests pass
- [ ] Verified with mutation testing (mutation-testing skill)
- [ ] Verified completion (verification-before-completion skill)
- [ ] Code follows SOLID principles
- [ ] No duplication
- [ ] Meaningful names
- [ ] Error handling in place
- [ ] No warnings or errors

## Remember

**This skill is the foundation.** Always apply it first, then use other specialized skills as needed. Quality code comes from:
- Test-driven development
- Clean architecture
- Proper design patterns
- Comprehensive automated testing
- Systematic verification

No shortcuts. No exceptions without explicit permission from your human partner.
