## <!-- Source: Custom — authored for this project -->

name: domain-driven-design
description: Use when implementing or changing business logic, defining domain models, splitting modules into bounded contexts, or when service spaghetti indicates missing domain boundaries. Focuses on DDD tactical patterns (entities, value objects, aggregates, domain events) and strategic DDD (bounded contexts, context mapping). Keeps domain pure, enforces invariants, and prevents anemic models. Works together with clean architecture and TDD.
tags: [ddd, domain, modelling, aggregates, bounded-context, domain-events, invariants]
categories: [architecture, design, development]

---

# Domain-Driven Design (DDD) Skill

## Core Principle

Model the business in code. The domain model is the source of truth:
invariants live inside aggregates, the ubiquitous language is reflected
in names, and boundaries are explicit via bounded contexts.

DDD is not more layers. It is less distance between business rules and
code.

---

## When to Use

Use this skill when:

- Implementing or changing business rules (pricing, eligibility,
  policies, workflows)
- Introducing new domain concepts
- Refactoring god services into meaningful boundaries
- Defining or revising bounded contexts
- Introducing domain events
- Cleaning up integrations with Anti-Corruption Layers (ACL)
- Tests are hard because everything depends on everything

---

## Fundamental Principles

### 1. Ubiquitous Language (UL)

- Use business terminology in code
- Avoid generic names like Manager, Helper, Processor, Util
- Rename until the code reads like the business story

### 2. Entity vs Value Object

Entity: - Has identity and lifecycle

Value Object: - Immutable - Validated on creation - Equality by value -
No setters

### 3. Aggregates

- One aggregate root is the public entry point
- Invariants enforced inside aggregate methods
- Prefer small aggregates
- One transaction per aggregate

### 4. Repositories

- Return aggregates, not ORM entities
- Interface belongs to domain boundary (port)
- Implementation is infrastructure adapter

### 5. Domain Services

Use only when logic does not belong naturally on an entity or value
object.

### 6. Domain Events

- Represent something that happened (past tense)
- Published by aggregates
- Handled outside domain (application layer)

### 7. Bounded Contexts

A bounded context: - Has its own language - Has its own model - Has
explicit integration contracts

Split contexts when: - Different ownership - Different meaning of
terms - Different rate of change - Different consistency needs

### 8. Anti-Corruption Layer (ACL)

- Translate external concepts into your domain
- Prevent external field names leaking into domain
- Keep adapters ugly, domain clean

---

## Step-by-Step Application

1.  Describe the domain change in business language.
2.  Identify aggregate and invariants.
3.  Drive model using TDD.
4.  Add domain events if needed.
5.  Wire adapters using hexagonal principles.

---

## Red Flags

- Entities with only getters/setters
- Business logic in controllers
- Cross-aggregate transactions everywhere
- External API names leaking into domain
- One giant aggregate

---

## Integration with Other Skills

### With Architecture Skill

When domain modelling requires structural decisions (layer organization, integration patterns between bounded contexts):

1. **Use the `architecture` skill** to analyze options and document decisions
2. Return to this skill for domain-internal design (aggregates, invariants, events)

### With Test-Driven Development Skill

DDD and TDD reinforce each other:

1. **Use the `test-driven-development` skill** to drive the domain model API
2. Write failing tests that express business rules in ubiquitous language
3. Let aggregate invariants emerge from red-green-refactor cycles

### With Sociable Unit Testing Skill

Domain logic tests should use real collaborators:

1. **Use the `sociable-unit-testing` skill** for testing aggregates and domain services
2. Test aggregate behavior with real value objects and entities -- no mocks inside the domain

## Checklist

- Domain language matches business language
- Clear aggregate root and invariants
- Value objects immutable and validated
- Repositories are ports
- Domain events meaningful and past tense
- Tests drive domain API
