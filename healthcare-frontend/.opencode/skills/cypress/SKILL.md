## <!-- Sources: docs.cypress.io official documentation (MIT License) -->

name: cypress
description: Use when writing Cypress tests. Covers E2E testing, Angular component testing (including signals and zoneless), cy.intercept for network control, custom commands, and Cypress best practices. Includes Angular-specific mounting patterns with cy.mount().
tags: [cypress, testing, e2e, component-testing, angular]
categories: [testing, frontend]

---

# Cypress

> Cypress supports Angular ^18 through ^21, including zoneless apps via `cypress/angular-zoneless`.

Cypress is a front-end testing tool for E2E and component testing. It runs in the same event loop as your application, providing automatic waiting, real-time reloading, and direct access to the DOM.

## When to Use

- Writing end-to-end tests for Angular applications
- Writing component tests for Angular components
- Stubbing or spying on network requests
- Testing user flows, forms, navigation, and authentication
- Setting up custom commands for reusable test logic

## Core Concepts

### Automatic Waiting

Cypress automatically waits for commands and assertions. Never add arbitrary `cy.wait(ms)` calls. Instead, wait for specific conditions:

```typescript
// Bad — arbitrary wait
cy.wait(5000);

// Good — wait for a network request
cy.intercept('GET', '/api/users').as('getUsers');
cy.get('[data-cy="load"]').click();
cy.wait('@getUsers');

// Good — assertion-based waiting (retries until true)
cy.get('table tr').should('have.length', 5);
```

### Retry-ability

Cypress retries commands and assertions until they pass or time out. This is built into every query command (`cy.get`, `cy.contains`, `cy.find`) and every assertion (`.should`).

Commands that change state (`cy.click`, `cy.type`, `cy.request`) are **not** retried.

### Command Chaining

Cypress commands are asynchronous and chained. Do not assign their return values to variables:

```typescript
// Bad
const button = cy.get('[data-cy="submit"]');
button.click();

// Good
cy.get('[data-cy="submit"]').click();

// Good — use aliases when you need to reference later
cy.get('[data-cy="submit"]').as('submitBtn');
cy.get('@submitBtn').click();
```

### Test Isolation

Each test starts from a clean state. Cypress automatically clears cookies, local storage, and session storage between tests. Do not rely on the state from a previous test.

---

## Selecting Elements

Always use `data-cy` attributes for test selectors. They are decoupled from CSS styling and JavaScript behavior.

```html
<button data-cy="submit" class="btn btn-primary">Submit</button>
```

```typescript
cy.get('[data-cy="submit"]').click();
```

### Selector Priority

| Selector                       | Recommendation    | Why                   |
| ------------------------------ | ----------------- | --------------------- |
| `cy.get('button')`             | Never             | Too generic           |
| `cy.get('.btn-primary')`       | Never             | Coupled to CSS        |
| `cy.get('#submit')`            | Sparingly         | Coupled to styling/JS |
| `cy.contains('Submit')`        | When text matters | Fails if text changes |
| `cy.get('[data-cy="submit"]')` | Always            | Isolated from changes |

Use `cy.contains()` when the text content is part of what you are testing. Use `data-cy` for everything else.

---

## E2E Testing

### Test Structure

```typescript
describe('User registration', () => {
  beforeEach(() => {
    cy.visit('/register');
  });

  it('shows validation errors for empty form', () => {
    cy.get('[data-cy="submit"]').click();
    cy.get('[data-cy="error-name"]').should('be.visible');
    cy.get('[data-cy="error-email"]').should('be.visible');
  });

  it('registers a new user successfully', () => {
    cy.get('[data-cy="name"]').type('Jane Doe');
    cy.get('[data-cy="email"]').type('jane@example.com');
    cy.get('[data-cy="password"]').type('SecurePass123!');
    cy.get('[data-cy="submit"]').click();

    cy.url().should('include', '/dashboard');
    cy.get('[data-cy="welcome"]').should('contain', 'Jane');
  });
});
```

### Set a Global baseUrl

Always set `baseUrl` in config to avoid hardcoding URLs:

```typescript
// cypress.config.ts
export default defineConfig({
  e2e: {
    baseUrl: 'http://localhost:4200',
  },
});
```

Then use relative paths:

```typescript
cy.visit('/register'); // resolves to http://localhost:4200/register
```

### Authentication with cy.session()

Cache login state across tests to avoid repeating the login flow:

```typescript
Cypress.Commands.add('login', (email: string, password: string) => {
  cy.session([email, password], () => {
    cy.visit('/login');
    cy.get('[data-cy="email"]').type(email);
    cy.get('[data-cy="password"]').type(password);
    cy.get('[data-cy="submit"]').click();
    cy.url().should('include', '/dashboard');
  });
});

// In tests
beforeEach(() => {
  cy.login('user@example.com', 'password');
  cy.visit('/dashboard');
});
```

---

## Network Control with cy.intercept()

### Stubbing Responses

Replace real API calls with fixture data:

```typescript
cy.intercept('GET', '/api/users', { fixture: 'users.json' }).as('getUsers');
cy.visit('/users');
cy.wait('@getUsers');
cy.get('[data-cy="user-row"]').should('have.length', 3);
```

### Spying on Requests

Monitor requests without changing the response:

```typescript
cy.intercept('POST', '/api/users').as('createUser');
cy.get('[data-cy="name"]').type('Jane');
cy.get('[data-cy="submit"]').click();
cy.wait('@createUser').its('request.body').should('include', { name: 'Jane' });
```

### Error Responses

```typescript
cy.intercept('GET', '/api/users', {
  statusCode: 500,
  body: { error: 'Internal Server Error' },
}).as('getUsers');

cy.visit('/users');
cy.get('[data-cy="error-message"]').should('be.visible');
```

### Conditional Intercepting

```typescript
cy.intercept('GET', '/api/users*', (req) => {
  if (req.query.page === '2') {
    req.reply({ fixture: 'users-page-2.json' });
  }
  // else let the real request through
});
```

---

## Angular Component Testing

Cypress component testing mounts Angular components in a real browser, giving you access to the full DOM and all Angular features.

### Configuration

```typescript
// cypress.config.ts
import { defineConfig } from 'cypress';

export default defineConfig({
  component: {
    devServer: {
      framework: 'angular',
      bundler: 'webpack',
    },
    specPattern: '**/*.cy.ts',
  },
});
```

### Zoneless vs Zone-based

Angular 21 defaults to zoneless. Choose the right import:

| Harness                    | When to use                        |
| -------------------------- | ---------------------------------- |
| `cypress/angular`          | Apps that still use `zone.js`      |
| `cypress/angular-zoneless` | Zoneless apps (Angular 21 default) |

```typescript
// For zoneless apps
import { mount } from 'cypress/angular-zoneless';

// For zone-based apps
import { mount } from 'cypress/angular';
```

### Mounting Standalone Components

Standalone components (the default since Angular v20) can be mounted directly:

```typescript
import { UserCardComponent } from './user-card.component';

it('renders the user name', () => {
  cy.mount(UserCardComponent, {
    componentProperties: {
      name: 'Jane Doe',
      email: 'jane@example.com',
    },
  });
  cy.get('[data-cy="user-name"]').should('contain', 'Jane Doe');
});
```

### Providing Services and Imports

When a component has dependencies:

```typescript
import { UserListComponent } from './user-list.component';
import { UserService } from './user.service';
import { HttpClientModule } from '@angular/common/http';

it('loads and displays users', () => {
  cy.mount(UserListComponent, {
    imports: [HttpClientModule],
    providers: [UserService],
  });
});
```

Note: `imports`, `declarations`, and `providers` do not apply to standalone components — those components declare their own dependencies. Use these options only for non-standalone components.

### Testing Signals

Pass signal-based inputs using their generic type — Cypress wraps them in a `signal()` automatically:

```typescript
import { TestComponent } from './test.component';

it('displays the title from an input signal', () => {
  cy.mount(TestComponent, {
    componentProperties: {
      title: 'Hello World', // Cypress wraps this in signal('Hello World')
      count: 5,
    },
  });
  cy.get('[data-cy="title"]').should('have.text', 'Hello World');
  cy.get('[data-cy="count"]').should('have.text', '5');
});
```

To update a signal input after mounting, pass a writable signal:

```typescript
import { signal } from '@angular/core';
import { TestComponent } from './test.component';

it('reacts to signal changes', () => {
  const title = signal('Initial');

  cy.mount(TestComponent, {
    componentProperties: { title },
  });

  cy.get('[data-cy="title"]').should('have.text', 'Initial');

  cy.then(() => title.set('Updated'));
  cy.get('[data-cy="title"]').should('have.text', 'Updated');
});
```

### Testing Outputs and Event Emitters

Use `createOutputSpy` from `cypress/angular`:

```typescript
import { createOutputSpy } from 'cypress/angular';
import { StepperComponent } from './stepper.component';

it('emits change event on increment', () => {
  cy.mount(StepperComponent, {
    componentProperties: {
      count: 0,
      change: createOutputSpy('changeSpy'),
    },
  });
  cy.get('[data-cy="increment"]').click();
  cy.get('@changeSpy').should('have.been.calledWith', 1);
});
```

### Custom Mount Command

Reduce boilerplate by creating a custom `cy.mount()` with shared configuration:

```typescript
// cypress/support/component.ts
import { Type } from '@angular/core';
import { mount, MountConfig } from 'cypress/angular';
import { SharedModule } from 'src/app/shared/shared.module';

declare global {
  namespace Cypress {
    interface Chainable {
      mount: typeof customMount;
    }
  }
}

function customMount<T>(component: Type<T>, config?: MountConfig<T>) {
  return mount(component, {
    ...config,
    imports: [SharedModule, ...(config?.imports || [])],
  });
}

Cypress.Commands.add('mount', customMount);
```

---

## Custom Commands

### Creating Commands

```typescript
// cypress/support/commands.ts
Cypress.Commands.add('getBySel', (selector: string, ...args: any[]) => {
  return cy.get(`[data-cy="${selector}"]`, ...args);
});

Cypress.Commands.add('getBySelLike', (selector: string, ...args: any[]) => {
  return cy.get(`[data-cy*="${selector}"]`, ...args);
});
```

### TypeScript Declarations

```typescript
// cypress/support/index.d.ts
declare namespace Cypress {
  interface Chainable {
    getBySel(selector: string, ...args: any[]): Chainable<JQuery<HTMLElement>>;
    getBySelLike(selector: string, ...args: any[]): Chainable<JQuery<HTMLElement>>;
    login(email: string, password: string): Chainable<void>;
  }
}
```

---

## Debugging

- **Time Travel**: Hover over commands in the Command Log to see DOM snapshots at each step.
- **`.debug()`**: Pause execution and open browser DevTools at that point in the chain.
- **`cy.pause()`**: Pause test execution and step through commands one at a time.
- **Screenshots**: Cypress automatically takes screenshots on failure. Configure with `screenshotOnRunFailure`.
- **Videos**: Enable recording with `video: true` in config.

```typescript
cy.get('[data-cy="submit"]').debug().click(); // opens DevTools here
```

---

## CI Integration

### Headless Mode

```shell
npx cypress run                    # E2E tests headless
npx cypress run --component        # Component tests headless
npx cypress run --browser chrome   # Specify browser
```

### GitHub Actions Example

```yaml
- name: Cypress E2E
  uses: cypress-io/github-action@v6
  with:
    start: npm start
    wait-on: 'http://localhost:4200'
    browser: chrome
```

### Nx Integration

In an Nx workspace, run Cypress through Nx targets:

```shell
nx e2e my-app-e2e
nx e2e my-app-e2e --watch    # Interactive mode
nx component-test my-lib     # Component tests for a library
```

---

## Best Practices Summary

| Practice                                     | Details                                                                 |
| -------------------------------------------- | ----------------------------------------------------------------------- |
| Use `data-cy` selectors                      | Decoupled from CSS and JS changes                                       |
| Do not use arbitrary `cy.wait(ms)`           | Wait for routes (`cy.wait('@alias')`) or assertions                     |
| Keep tests independent                       | Each test should pass when run with `it.only`                           |
| Clean state in `beforeEach`, not `afterEach` | `afterEach` is not guaranteed to run                                    |
| Combine assertions in one test               | Multiple assertions per test are fine in E2E                            |
| Programmatic login                           | Use `cy.session()` or `cy.request()` instead of UI login for every test |
| Set `baseUrl` in config                      | Avoid hardcoding full URLs                                              |
| Test what the user sees                      | Do not test implementation details                                      |
| Use `cy.intercept()` for network control     | Stub external APIs, spy on requests                                     |
| Start your server before Cypress             | Do not start servers from `cy.exec()` or `cy.task()`                    |

---

## Mock Data Builders

### `buildMock*` Factory Pattern

Test data is created using `buildMock*` factory functions located in `cypress/support/mock-data/`. Each factory uses a `fake<T>(Partial<T>)` helper to produce objects with sensible defaults that can be selectively overridden:

```typescript
// cypress/support/mock-data/train-variant.mock.ts
import { fake } from '../helpers';
import { TrainVariant } from '@upm-ng/data/train-planning';

export function buildMockTrainVariant(overrides?: Partial<TrainVariant>): TrainVariant {
  return fake<TrainVariant>({
    id: '1',
    name: 'IC 1234',
    status: 'ACTIVE',
    ...overrides,
  });
}
```

Usage in tests:

```typescript
const variant = buildMockTrainVariant({ status: 'DRAFT' });
cy.intercept('GET', '/api/train-variants/1', variant).as('getVariant');
```

Conventions:

- Factory functions are named `buildMock*` (e.g., `buildMockTrainVariant`, `buildMockOperationalTrainVariant`)
- Factories live in `cypress/support/mock-data/` with one file per domain entity
- The `fake<T>(Partial<T>)` helper provides type safety and sensible defaults
- Override only the fields relevant to the test scenario

---

## Anti-patterns

| Do not                                 | Do instead                                                   |
| -------------------------------------- | ------------------------------------------------------------ |
| Use `cy.wait(5000)`                    | Use `cy.wait('@alias')` or assertion-based waiting           |
| Assign command results to variables    | Use aliases: `cy.get(...).as('name')` then `cy.get('@name')` |
| Couple tests to each other             | Each test must pass independently                            |
| Use `after` / `afterEach` for cleanup  | Use `beforeEach` for setup and reset                         |
| Select by CSS class or tag             | Use `data-cy` attributes                                     |
| Write many tiny single-assertion tests | Combine related assertions in one test                       |
| Visit or test third-party sites        | Use `cy.request()` for external API interactions             |
| Start web servers from Cypress         | Start the server before running Cypress                      |

---

## Related Skills

| Skill                              | When to use together                                                                                     |
| ---------------------------------- | -------------------------------------------------------------------------------------------------------- |
| **angular**                        | For understanding Angular component patterns (signals, zoneless, `inject()`) that Cypress tests exercise |
| **nx-run-tasks**                   | For running Cypress tests via Nx (`nx e2e`, `nx component-test`) and CI configuration                    |
| **test-driven-development**        | For the Red-Green-Refactor cycle — write the failing Cypress test first, then implement                  |
| **specification-by-example**       | For translating acceptance criteria into concrete Cypress test scenarios                                 |
| **verification-before-completion** | For ensuring all Cypress tests pass before claiming work is complete                                     |

## Sources & References

This skill was authored using the following official documentation:

- [Why Cypress?](https://docs.cypress.io/app/get-started/why-cypress) — Architecture, key features, trade-offs
- [Best Practices](https://docs.cypress.io/app/core-concepts/best-practices) — Selectors, test isolation, waiting, state management
- [Angular Component Testing Overview](https://docs.cypress.io/app/component-testing/angular/overview) — Setup, configuration, framework support
- [Angular Component Testing Examples](https://docs.cypress.io/app/component-testing/angular/examples) — Mounting, signals, outputs, custom commands
- [Angular Component Testing API](https://docs.cypress.io/app/component-testing/angular/api) — MountConfig, createOutputSpy
- [Network Requests](https://docs.cypress.io/app/guides/network-requests) — cy.intercept(), stubbing, spying
- [Retry-ability](https://docs.cypress.io/app/core-concepts/retry-ability) — How Cypress retries commands and assertions
- [Test Isolation](https://docs.cypress.io/app/core-concepts/test-isolation) — State cleanup between tests
- [Writing and Organizing Tests](https://docs.cypress.io/app/core-concepts/writing-and-organizing-tests) — File structure, hooks, support files
- [GitHub Actions CI](https://docs.cypress.io/app/continuous-integration/github-actions) — CI configuration examples

Documentation licensed under [MIT License](https://github.com/cypress-io/cypress/blob/develop/LICENSE).
Cypress version at time of writing: supports Angular ^18 through ^21.
