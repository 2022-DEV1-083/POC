## <!-- Source: Custom — authored for this project -->

name: architecture
description: Use when making architectural decisions, designing components, evaluating design patterns, or when systematic debugging reveals architectural issues. Focuses on clean architecture, loose coupling, proper design patterns, and systematic decision-making. Always analyze multiple options, evaluate against codebase and user preferences, document decisions, and provide implementation insights.
tags: [architecture, design, patterns, coupling, decisions]
categories: [architecture, design]

---

# Architecture Skill

## Core Principle

Architectural decisions should prioritize clean architecture, loose coupling, and appropriate design patterns. When choices must be made, systematically analyze multiple options, evaluate against the codebase and user preferences, document decisions, and provide clear implementation guidance.

## When to Use

**Use this skill when:**

- Making architectural decisions or design choices
- Designing new components, modules, or systems
- Evaluating which design pattern to apply
- Refactoring to improve architecture
- Systematic debugging reveals architectural problems (3+ fixes failed)
- Code review identifies coupling or architectural issues
- Choosing between multiple implementation approaches
- Deciding on dependency structure or module boundaries

**This skill should be referenced by:**

- `general-coding` skill for high-level architectural decisions during development
- `systematic-debugging` skill when debugging reveals architectural problems
- `domain-driven-design` skill when domain modelling requires architectural decisions

## Fundamental Principles

### 1. Clean Architecture

Always apply clean architecture principles:

#### Dependency Rule

- **Dependencies point inward** (toward the domain/core)
- Outer layers depend on inner layers
- Inner layers never depend on outer layers
- Use dependency inversion (interfaces/ports) at boundaries

#### Layer Separation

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

#### Hexagonal Architecture (Ports & Adapters)

- **Ports**: Interfaces defining contracts (input/output ports)
- **Adapters**: Implementations of ports (REST controllers, JPA repositories, HTTP clients)
- **Domain**: Core business logic, independent of infrastructure
- **Rule**: Domain never knows about adapters; adapters depend on domain through ports

### 2. Loose Coupling

**Always prioritize loose coupling:**

#### What is Loose Coupling?

- Components depend on abstractions (interfaces), not concrete implementations
- Changes in one component don't require changes in others
- Components can be tested independently
- Components can be replaced without affecting others

#### Coupling Indicators (Avoid These)

- Direct instantiation of concrete classes
- Shared mutable state between components
- Circular dependencies
- Tight coupling to specific frameworks or libraries
- Components knowing about internal details of other components

#### Achieving Loose Coupling

- **Dependency Injection**: Depend on interfaces, inject implementations
- **Event-Driven**: Use events/messages instead of direct calls
- **Ports & Adapters**: Define ports (interfaces), implement adapters
- **Facade Pattern**: Provide simplified interface to complex subsystems
- **Observer Pattern**: Decouple event producers from consumers

### 3. Design Patterns

Apply design patterns appropriately, but only when they solve real problems:

#### Creational Patterns

- **Factory**: Create objects without specifying exact classes
- **Builder**: Construct complex objects step by step
- **Dependency Injection**: Invert control of dependencies

#### Structural Patterns

- **Adapter**: Translate between incompatible interfaces
- **Facade**: Provide simplified interface to complex subsystem
- **Repository**: Abstract data access layer
- **Decorator**: Add behavior dynamically without modifying structure

#### Behavioral Patterns

- **Strategy**: Define family of algorithms, make them interchangeable
- **Observer**: Notify multiple objects about state changes
- **Command**: Encapsulate requests as objects
- **Mediator**: Reduce coupling by having components communicate through mediator

**Guideline**: Patterns solve problems. Don't force patterns where they don't fit. If a pattern doesn't solve a real problem in your codebase, don't use it.

## Decision-Making Process

When architectural choices must be made, follow this systematic process:

### Step 1: Identify the Decision Point

Clearly state what architectural decision needs to be made:

- What problem are we solving?
- What are the constraints?
- What are the requirements?

**Example:**

- "How should we handle asynchronous processing for order fulfillment?"
- "Should we use event-driven architecture or direct service calls?"
- "How should we structure the payment integration?"

### Step 2: Analyze 2-3 Options

**Always analyze multiple options (minimum 2, ideally 3):**

For each option, document:

- **Approach**: How it works
- **Pros**: Benefits, advantages
- **Cons**: Drawbacks, trade-offs
- **Complexity**: Implementation complexity
- **Coupling**: How tightly coupled it is
- **Testability**: How easy to test
- **Maintainability**: Long-term maintenance considerations

**Example Analysis:**

**Option 1: Direct Service Call**

- Approach: OrderService directly calls PaymentService
- Pros: Simple, immediate feedback, easy to understand
- Cons: Tight coupling, synchronous blocking, hard to scale
- Complexity: Low
- Coupling: High (direct dependency)
- Testability: Medium (need to mock PaymentService)
- Maintainability: Low (changes ripple through)

**Option 2: Event-Driven (Async)**

- Approach: OrderService publishes OrderCreated event, PaymentService subscribes
- Pros: Loose coupling, scalable, resilient
- Cons: More complex, eventual consistency, harder to debug
- Complexity: High
- Coupling: Low (event-based)
- Testability: High (test events independently)
- Maintainability: High (components independent)

**Option 3: Message Queue (Request-Response)**

- Approach: OrderService sends message, waits for response via queue
- Pros: Decoupled, reliable, can retry
- Cons: Infrastructure dependency, latency, complexity
- Complexity: Medium-High
- Coupling: Low (message-based)
- Testability: Medium (need queue infrastructure)
- Maintainability: Medium-High

### Step 3: Evaluate Against Codebase

**Analyze how each option fits the existing codebase:**

- **Existing patterns**: Does the codebase already use similar patterns?
- **Consistency**: Which option is most consistent with current architecture?
- **Team familiarity**: Which approach does the team understand best?
- **Infrastructure**: What infrastructure already exists?
- **Migration path**: How easy is it to migrate from current state?

**Questions to ask:**

- "Does the codebase already use event-driven patterns?"
- "Are there similar components we can reference?"
- "What patterns are already established?"
- "What infrastructure is already in place?"

### Step 4: Evaluate Against User Preferences

**Consider user/team preferences:**

- **Performance requirements**: Does user prioritize speed or scalability?
- **Complexity tolerance**: Is user comfortable with more complex solutions?
- **Timeline**: Is there time pressure that favors simpler solutions?
- **Team expertise**: What does the team know best?
- **Long-term vision**: What aligns with long-term goals?

**If preferences are unclear, ask:**

- "Do you prioritize simplicity or scalability?"
- "Is there a preference for synchronous vs asynchronous?"
- "What's the timeline constraint?"
- "What's the team's comfort level with [pattern/approach]?"

### Step 5: Make Recommendation or Ask for Decision

**If clear winner:**

- Recommend the best option with justification
- Explain why it's best given codebase and preferences
- Acknowledge trade-offs

**If unclear or significant trade-offs:**

- Present all options with analysis
- Highlight key trade-offs
- **Ask user for decision**: "Given [constraints], which approach do you prefer: [Option A] or [Option B]? Here's why each might be better..."

**Never assume** - if there are significant trade-offs or unclear preferences, ask rather than guess.

### Step 6: Document Architecture Decision

**Always document the decision:**

Create an Architecture Decision Record (ADR) or document in code comments:

```markdown
## Architecture Decision: [Decision Name]

**Date**: [Date]
**Context**: [What problem are we solving?]
**Decision**: [Which option was chosen]
**Rationale**: [Why this option]

- Fits codebase: [How it fits]
- User preference: [What user preferred]
- Trade-offs: [What we're giving up]
  **Alternatives Considered**: [Other options and why not chosen]
  **Implementation Notes**: [How to implement]
  **Consequences**: [What this means for future work]
```

**Example:**

```markdown
## Architecture Decision: Event-Driven Order Processing

**Date**: 2026-02-06
**Context**: Need to decouple order processing from payment processing to improve scalability and resilience.

**Decision**: Use event-driven architecture with async event publishing.

**Rationale**:

- Fits codebase: Codebase already uses events for notifications
- User preference: Team values scalability and loose coupling
- Trade-offs: Accepting eventual consistency for better decoupling

**Alternatives Considered**:

1. Direct service calls - rejected due to tight coupling
2. Message queue with request-response - rejected due to complexity

**Implementation Notes**:

- Use existing EventBus infrastructure
- OrderService publishes OrderCreatedEvent
- PaymentService subscribes and processes asynchronously
- Add idempotency handling for event processing

**Consequences**:

- Future services can subscribe to OrderCreatedEvent easily
- Need to handle eventual consistency in UI
- Monitoring becomes more important
```

### Step 7: Provide Implementation Insights

**After decision is made, provide clear implementation guidance:**

- **Step-by-step approach**: How to implement incrementally
- **Key components**: What needs to be created/modified
- **Dependencies**: What other parts of codebase are affected
- **Testing strategy**: How to test the new architecture
- **Migration path**: How to migrate existing code if needed
- **Potential pitfalls**: What to watch out for

**Example:**

```markdown
## Implementation Plan

1. **Define Event Interface**

   - Create OrderCreatedEvent in domain/events package
   - Include order ID, customer ID, total amount

2. **Modify OrderService**

   - After order creation, publish OrderCreatedEvent
   - Keep existing direct call as fallback initially

3. **Create PaymentEventHandler**

   - Subscribe to OrderCreatedEvent
   - Process payment asynchronously
   - Handle errors and retries

4. **Add Tests**

   - Test event publishing
   - Test event handler independently
   - Test error scenarios

5. **Monitor and Verify**
   - Add logging for event flow
   - Verify events are processed correctly
   - Remove fallback after verification
```

## Integration with Other Skills

### With General Coding Skill

When `general-coding` skill is applied and architectural decisions arise:

1. **Use this architecture skill** to make the decision
2. Follow the decision-making process (analyze options, evaluate, document)
3. Return to `general-coding` with the architectural decision made
4. Continue implementation following the documented architecture

### With Systematic Debugging Skill

When `systematic-debugging` reveals architectural problems (3+ fixes failed):

1. **Use this architecture skill** to analyze the architectural issue
2. Apply decision-making process to architectural refactoring
3. Document why current architecture is problematic
4. Propose architectural changes with multiple options
5. Get user decision before refactoring
6. Document the architectural change

**Example Integration:**

```
Systematic Debugging Phase 4.5: Question Architecture

After 3+ fixes failed, systematic-debugging skill identifies:
- Each fix reveals coupling issues in different places
- Fixes require massive refactoring
- Symptoms keep appearing elsewhere

→ Apply architecture skill:
  1. Analyze current architecture (what's causing coupling?)
  2. Propose 2-3 architectural refactoring options
  3. Evaluate against codebase and user preferences
  4. Get decision on architectural change
  5. Document the architectural decision
  6. Provide implementation plan for refactoring
```

### With Domain-Driven Design Skill

When architectural analysis reveals missing domain boundaries or service spaghetti:

1. **Use the `domain-driven-design` skill** to model bounded contexts and aggregates
2. Use this architecture skill for cross-cutting structural decisions (layer organization, integration patterns)
3. Use the DDD skill for domain-internal design (aggregate boundaries, invariants, domain events)
4. Document both architectural and domain modelling decisions

**Example Integration:**

```
Architecture skill identifies:
- Multiple services sharing the same database tables
- Business rules scattered across services
- No clear ownership of domain concepts

→ Apply domain-driven-design skill:
  1. Identify bounded contexts from business capabilities
  2. Define aggregate boundaries and invariants
  3. Introduce domain events for cross-context communication
  4. Use ACL to isolate contexts from each other

→ Return to architecture skill:
  5. Decide integration pattern between contexts (events, API, shared kernel)
  6. Document the architectural decision
```

### With Angular State Patterns Skill

When architectural analysis involves Angular container-model services with reactive state management:

1. **Use the `angular-state-patterns` skill** for BehaviorSubject loading/paging state, Subject-per-action pattern, and subscription lifecycle
2. Use this architecture skill for the overall container-model pattern structure and service boundaries
3. Use the state patterns skill for the internal reactive implementation details

## Red Flags - Stop and Reconsider

- **Single option considered** - Always analyze multiple options
- **No evaluation against codebase** - Must check existing patterns
- **No user input on significant trade-offs** - Ask when unclear
- **Decision not documented** - Always document architecture decisions
- **Tight coupling accepted without justification** - Loose coupling is priority
- **Pattern forced without solving problem** - Patterns solve problems, don't force them
- **Implementation plan missing** - Must provide clear guidance

## Checklist

Before finalizing any architectural decision:

- [ ] Analyzed 2-3 different options
- [ ] Evaluated each option against codebase (existing patterns, consistency)
- [ ] Evaluated each option against user preferences (or asked if unclear)
- [ ] Made recommendation or asked for decision on significant trade-offs
- [ ] Documented the architecture decision (ADR or equivalent)
- [ ] Provided implementation insights and step-by-step plan
- [ ] Considered loose coupling and clean architecture principles
- [ ] Chosen appropriate design patterns (if any)
- [ ] Considered testing strategy for the architecture
- [ ] Identified potential pitfalls and mitigation strategies

## Example: Complete Decision Process

**Scenario**: Need to add caching layer for frequently accessed data.

**Step 1: Identify Decision**

- Problem: Database queries are slow for frequently accessed user profiles
- Constraint: Must not break existing code
- Requirement: Improve performance for read-heavy operations

**Step 2: Analyze Options**

**Option A: In-Memory Cache (Caffeine/Guava)**

- Pros: Fast, simple, no external dependency
- Cons: Lost on restart, single instance only
- Complexity: Low
- Coupling: Low (can be abstracted)

**Option B: Distributed Cache (Redis)**

- Pros: Shared across instances, persistent, scalable
- Cons: External dependency, network latency, more complex
- Complexity: High
- Coupling: Medium (infrastructure dependency)

**Option C: Database Query Optimization + Read Replica**

- Pros: No code changes, uses existing infrastructure
- Cons: Still slower than cache, doesn't solve root cause
- Complexity: Medium
- Coupling: Low (existing infrastructure)

**Step 3: Evaluate Against Codebase**

- Codebase already uses Redis for session storage
- Team familiar with Redis
- Infrastructure already in place
- No existing caching patterns

**Step 4: Evaluate User Preferences**

- User values: Performance > Simplicity
- Timeline: Can accommodate Redis setup
- Team comfortable with Redis

**Step 5: Recommendation**

- **Recommend Option B (Redis)** - Fits codebase, aligns with preferences, solves problem properly
- Acknowledge: More complex than Option A, but necessary for distributed system

**Step 6: Document Decision**

- Create ADR documenting Redis choice, rationale, alternatives

**Step 7: Implementation Insights**

- Use existing Redis infrastructure
- Create CacheRepository interface (port)
- Implement RedisCacheRepository (adapter)
- Add cache invalidation strategy
- Test with Testcontainers Redis

## Remember

**Architecture is about making informed decisions:**

- Analyze multiple options
- Evaluate against codebase and preferences
- Ask when trade-offs are significant
- Document decisions for future reference
- Provide clear implementation guidance

**Priorities:**

1. Clean architecture and loose coupling
2. Appropriate design patterns
3. Systematic decision-making
4. Clear documentation
5. Implementation guidance

No architectural decisions without analysis. No implementation without documentation.

## Project-Specific Architecture Conventions

The following conventions are specific to this Angular/Nx monorepo project. Apply them when making architectural decisions, reviewing code, or generating new components.

### Monorepo Layout

- Single application lives in `apps/upm-ng/`.
- Libraries live in `libs/` with standard subdirectories: `app-config/`, `data/{domain}/`, `feat/{domain}/`, `ui/`, `validators/`.
- Use `@upm-ng/*` path aliases for all cross-library imports. Never use relative paths across library boundaries.
- Every library must have a `src/index.ts` barrel file re-exporting its public API. Internal files are NOT exported through the barrel.
- Library scope is enforced via Nx tags (`scope:application`, `scope:feat`, `scope:data`, `scope:shared-ui`, etc.) and ESLint dependency direction rules.
- Feature route configs are exported as `*Routes` const from the feature library barrel.

### API Service Layer

API services act as the repository layer for each bounded context.

- **Location**: `data/*/api-services/` directories.
- **DI scope**: `@Injectable({ providedIn: 'root' })` -- application-wide singletons.
- **Dependencies**: inject `API_CONFIG`, `HttpClient`, and `ToastService`.
- **Return type**: `Observable<DomainType>` -- always return domain-typed Observables, never raw HTTP responses.
- **Error handling**: pipe every HTTP call through `toastService.showAndThrowError()` for consistent toast-based error handling.
- **HTTP verb conventions**: GET for reads, POST for creates/commands/search, PUT for updates, DELETE for removals.
- **Date serialization**: send dates as `'yyyy-MM-dd'` strings using `formatDateToApiDateString()` and the `API_DATE_FORMAT` constant. All `string -> Date` conversions happen inside API service methods; feature code never handles raw date strings. The `DateInterval` domain type uses `Date | null`.
- **Query parameters**: build query params via `HttpParams` class with `.append()`. Never construct inline URL query strings.
- **Pagination**: use `Paginated<T> { pageInfo, results }` as the standard response envelope and `PagingFilter { page, size }` for requests. API services normalize different backend pagination envelopes into `Paginated<T>` via `map()`.
- **Search/filter pattern**: POST-based search with a request body containing `page`, `size`, `searchTextFilter`, and `searchCriteria`.

### Container-Model Service Pattern

Model services sit between container components and lower-level state/API services.

- **Naming**: `*-model.service.ts`, co-located with the container component.
- **DI scope**: bare `@Injectable()` (no `providedIn`) -- listed in the container's `providers: [...]` array for component-scoped lifetime.
- **Role as facade**: model services compose multiple lower-level state/API services and expose only derived observables and command methods. They are the single entry point for container components.
- **Isolation**: model services are private to their container directory, enforced by ESLint boundaries plugin. They are never imported from outside.
- **State providers**: related state services can be grouped in a `state-providers.ts` array that shares the same component-scoped lifetime as the model service.

### Domain Type System

- **Generated types**: the project uses a generated REST API. Generated types use a `TO` suffix (e.g., `TrainSeriesTO`).
- **Barrel re-export**: generated API types are re-exported via internal barrel files (e.g., `internal/train-planning-rest-api.ts`).
- **Public type derivation**: public domain interfaces derive from generated TOs using the `Omit<XTO, ...> & { ... }` pattern. This allows replacing backend-specific fields (e.g., string dates) with domain-appropriate types (e.g., `Date | null`). Place derived types in `public-interfaces/`.
- **API interface suffix**: types representing raw backend shapes use the `ApiInterface` suffix and live in `api-interfaces/`.
- **Separation**: data libraries maintain strict separation between `api-interfaces/` (raw backend shapes) and `public-interfaces/` (domain-facing types).
