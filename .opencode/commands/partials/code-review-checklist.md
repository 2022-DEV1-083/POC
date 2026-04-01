# Code Review Checklist

This is a shared checklist used by all code-review commands. It contains reusable code review checks that can be applied across different review contexts (full review, commit review, staged changes review).

**IMPORTANT**: This checklist includes all test review checks. Load and apply `.opencode/commands/partials/test-review-checklist.md` first, then apply the additional code review checks below.

## Test Review Checks

All test-related checks are covered by the test review checklist. See `.opencode/commands/partials/test-review-checklist.md` for:
- Test Coverage (use cases, adapters, ArchUnit)
- Test Quality (assertions, boundary values, both branches, side effects, test names, @DisplayName)
- TDD Adherence (test-first, test accompaniment, Red-Green-Refactor)
- Mutation Testing (coverage, score, surviving mutants, mutation-resistant tests, test strength)
- Test Structure & Organization (in-memory adapters, mock usage, test isolation, test fixtures, AAA pattern, Spring context)
- Test File Organization (naming conventions, location)

## Architecture (from java-hexagonal-architecture, archunit-enforcement)

- **Dependency direction**: Does this file depend only on allowed layers?
- **Domain purity**: Are there framework imports (Spring, JPA, Jackson) in domain classes?
- **Adapter isolation**: Do adapters depend on other adapters?
- **Use case wiring**: Are use cases annotated with @Service/@Component (they shouldn't be)?

## Code Quality

- **File size**: Is the file under 300 lines?
- **Method size**: Are methods small and single-purpose?
- **Naming**: Do class/method names reveal intent?
- **DRY**: Is there duplicated logic?
- **Rich domain**: Do entities have behavior or are they anemic (getters/setters only)?

## API Design (from spring-boot-api-design, for adapter.in.web files only)

- **Controller thinness**: Is there business logic in the controller?
- **DTOs**: Separate request/response? Domain entities never exposed as JSON?
- **Validation**: @Valid on request bodies? Custom validators where needed?
- **Error handling**: Exceptions mapped via @ControllerAdvice?
- **Status codes**: Correct HTTP semantics (201 for create, 204 for delete, etc.)?

## Test Accompaniment (from test-driven-development)

- **Test accompaniment**: Does every production code change have a corresponding test change?
