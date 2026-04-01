# Test Review Checklist (Shared)

This checklist is shared by all test-review commands and referenced by code-review commands. Do not duplicate -- reference this file.

## Test Coverage (from cypress, angular, test-driven-development)

- **Components** (primary): Does each interactive component have a Cypress component test (`*.cy.ts`)? This is the main testing strategy.
- **E2E flows**: Are critical user flows covered by Cypress E2E tests (`cypress/e2e/*.cy.ts`)?
- **Pure services/domain logic** (secondary): Do pure services, use cases, and domain classes have a `.spec.ts` unit test? (Only for code with no Angular template -- pure TypeScript logic.)
- **HTTP adapter services**: Do services calling `HttpClient`/`httpResource()` have a `.spec.ts` using `provideHttpClientTesting()`?
- Exception: config files, pure interfaces/types with no logic, `index.ts` barrel exports, environment files do not require tests.

## Test Quality (from cypress, test-driven-development)

- **Cypress tests verify real DOM**: Are Cypress component tests asserting on rendered output and user interactions (not internal component state or spy calls)?
- **data-cy selectors**: Do Cypress tests use `data-cy` attributes for element selection instead of CSS classes or tag names?
- **Unit test assertions**: Are `.spec.ts` tests asserting on outcomes (not spy interactions like `expect(spy).toHaveBeenCalledWith()`)?
- **Boundary values**: Are boundary values tested (e.g., form validation limits, pagination edges)?
- **Both branches**: Are both branches of conditionals tested (happy path and error path)?
- **Test names**: Do `describe`/`it` blocks describe behavior ("should display error when API returns 404") not implementation ("should call handleError")?

## Angular-Specific Test Patterns (from angular, cypress skills)

- **Cypress component mounting**: Do Cypress component tests use `cy.mount()` with proper Angular providers (`provideHttpClient()`, `provideRouter()`, etc.)?
- **Cypress zoneless**: Do Cypress component tests for zoneless apps import from `cypress/angular-zoneless`?
- **Signal verification**: Are signal-based components tested by verifying rendered output after signal changes (in Cypress) or `signal()` values (in `.spec.ts`)?
- **OnPush testing**: Do tests trigger change detection properly for OnPush components?
- **httpResource testing**: Are `httpResource()` tests using `HttpTestingController` to verify loading/error/value states?
- **provideHttpClientTesting()**: Are HTTP service `.spec.ts` tests using `provideHttpClientTesting()` (not deprecated `HttpClientTestingModule`)?

## TDD Adherence (from test-driven-development)

- **Test-first evidence**: Is there evidence that tests were written before production code?
- **Test accompaniment**: Does every production code file/change have a corresponding test file/change?
- **Red-Green-Refactor**: Is there evidence of the TDD cycle?

## Test Structure & Organization

- **Real collaborators**: Are `.spec.ts` domain/application tests using real collaborators instead of mocks? (Mocks only at HTTP/external boundaries.)
- **Minimal provider setup**: Are Cypress component tests using minimal, focused providers in `cy.mount()` config? Are `.spec.ts` component tests using minimal TestBed providers (not importing entire feature modules)?
- **Test isolation**: Is there shared mutable test state? (Cypress: fresh mount per `it`; Jest: fresh `beforeEach`)
- **AAA pattern**: Do tests follow Arrange-Act-Assert structure?
- **Test file placement**: Are new test files in the right location? (`*.cy.ts` co-located with components; `*.spec.ts` co-located with production files; E2E tests under `cypress/e2e/`)
