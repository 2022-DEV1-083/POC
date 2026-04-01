## <!-- Source: Custom — authored for this project -->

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

See `.opencode/skills/sociable-unit-testing/SKILL.md` for details.

#### Integration Tests (Narrow)

- **Use `narrow-integration-testing` skill** for adapters
- Test one adapter at a time against real infrastructure
- Verify correct translation between external systems and domain
- Use Testcontainers for databases, WireMock for HTTP

See `.opencode/skills/narrow-integration-testing/SKILL.md` for details.

#### Test Quality Verification

- Verify tests catch real behavioral changes, not just achieve line coverage
- Check that tests assert on outcomes (not spy interactions)
- Use Cypress component tests for interactive components; `.spec.ts` for pure logic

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

#### No Console Logging in Production Code

Do not use `console.log`, `console.error`, or other `console.*` methods in production code. There is no formal logging service in this project. Console statements should only appear in tests or temporary debugging and must be removed before committing.

#### No Map or Set in Production Code

Do not use `new Map()` or `new Set()` in Angular production code. They break change detection (mutating a Map/Set doesn't change the reference), are not JSON-serializable, and conflict with immutable state patterns used by signals and RxJS.

- Use `Record<K, V>` or plain objects instead of `Map`
- Use arrays with filtering/deduplication instead of `Set`
- This is enforced by `no-restricted-syntax` in `eslint.config.mjs`

#### Directory Naming

All directory names must use **kebab-case** (lowercase words separated by hyphens). No camelCase, PascalCase, or snake_case for directory names.

```
// Good
libs/data/train-planning/src/api-services/
libs/feat/operational-train-variant/src/components/

// Bad
libs/data/trainPlanning/src/ApiServices/
libs/feat/operational_train_variant/src/Components/
```

#### Code Organization

- Group related functionality together
- Separate concerns (presentation, business logic, data access)
- Use packages/modules to enforce boundaries
- Keep dependencies minimal and explicit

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
   ├─ Run tests (Cypress component tests + unit tests)
   └─ Check test coverage
   ↓
8. Verify completion (verification-before-completion skill)
   ├─ All tests pass
   ├─ No errors/warnings
   └─ Code review ready
```

## Skill Integration

This skill works together with other skills:

| Skill                              | When to Use                                                                                                                |
| ---------------------------------- | -------------------------------------------------------------------------------------------------------------------------- |
| **test-driven-development**        | Always - before writing any production code                                                                                |
| **architecture**                   | Making architectural decisions, designing components, evaluating design patterns                                           |
| **domain-driven-design**           | Implementing business logic, defining domain models, splitting bounded contexts                                            |
| **sociable-unit-testing**          | Writing unit tests for domain/application logic                                                                            |
| **narrow-integration-testing**     | Writing tests for adapters (persistence, HTTP, messaging)                                                                  |
| **verification-before-completion** | Before marking any task complete                                                                                           |
| **systematic-debugging**           | When tests fail or bugs are found                                                                                          |
| **user-story-writing**             | Writing, reviewing, or refining user stories before implementation                                                         |
| **specification-by-example**       | Defining concrete examples that specify expected behavior before implementation                                            |
| **code-mentor-communication**      | Always - when delivering feedback, reviews, or explaining decisions                                                        |
| **angular**                        | When building Angular components, services, directives, or pipes — modern Angular patterns (signals, standalone, zoneless) |
| **nx-workspace**                   | When exploring Nx workspace structure, module boundaries, project configuration, and debugging Nx issues                   |
| **nx-run-tasks**                   | When running build, test, lint, serve, and other Nx tasks                                                                  |
| **nx-generate**                    | When scaffolding new apps or libs with Nx generators                                                                       |
| **cypress**                        | When writing E2E or component tests with Cypress for Angular applications                                                  |
| **vite**                           | When investigating build configuration — Angular's `@angular/build` wraps Vite internally                                  |
| **error-handling-patterns**        | When implementing error handling, HTTP interceptors, circuit breakers, or retry patterns                                   |
| **typescript-advanced-types**      | When implementing complex type logic, generic components, or type-safe APIs                                                |
| **angular-naming-conventions**     | When naming Angular files, classes, observables, or selectors -- enforces project-specific naming conventions              |
| **angular-state-patterns**         | When implementing reactive state management in Angular containers -- BehaviorSubject, Subject-per-action                   |
| **project-structure**              | When creating or reorganizing library directories, i18n files, or state service folders                                    |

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
   - Check coverage

### TypeScript Example

1. **Apply TDD** (`test-driven-development` skill):

   ```typescript
   it('should cancel order when in pending state', () => {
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
   - Check coverage

## Final Checklist

Before considering any coding task complete:

- [ ] Followed TDD (test-driven-development skill)
- [ ] Used appropriate test type (sociable-unit-testing or narrow-integration-testing)
- [ ] Applied clean architecture principles
- [ ] Used design patterns appropriately (if needed)
- [ ] All tests pass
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
