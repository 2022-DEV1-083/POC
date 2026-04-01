---
name: test-review-local-staged-changes
tags: [review, testing, test-review, staged-changes, angular, nx, cypress]
categories: [review, testing]
---

# Test Review: Local Staged Changes

Review all staged and unstaged changes before pushing, focusing exclusively on automated testing capabilities: test accompaniment, test quality, TDD adherence, and test structure.

## Phase 1: Gather Changes

1. Run `git status` to see the overall state.
2. Run `git diff --name-only` and `git diff --cached --name-only` to list changed files.
3. Run `git diff` and `git diff --cached` to see actual changes.
4. Run `git diff --stat` for a summary.
5. If no changes exist, tell the user: "No local changes found. Nothing to review." and stop.

## Phase 2: Classify Changes

Classify each changed file by type:

- **Production**: `.ts` files in `apps/` or `libs/` (excluding test files) -- components, services, models, pipes, directives, guards, interceptors, resolvers
- **Unit test**: `*.spec.ts` files (sociable unit tests, component tests, integration tests)
- **Cypress test**: `*.cy.ts` files (component tests, E2E tests)
- **Config**: `project.json`, `tsconfig*.json`, `.eslintrc.json`, `nx.json`, `cypress.config.ts`, environment files

Further classify test files:

- **Cypress component test** (primary): `*.cy.ts` co-located with components -- the main testing strategy for interactive components
- **Cypress E2E test**: `*.cy.ts` under `cypress/e2e/` -- for critical user flows
- **Unit test** (secondary): `*.spec.ts` for pure services, domain logic, and utility functions -- minimal, not the primary approach
- **HTTP service test**: `*.spec.ts` for services calling `HttpClient`/`httpResource()` (using `provideHttpClientTesting()`)

## Phase 3: Load Testing Skills

Load all testing skills relevant to the changed files:

- Always load: `.opencode/skills/cypress/SKILL.md` (primary testing strategy)
- Always load: `.opencode/skills/test-driven-development/SKILL.md` (to check test accompaniment and TDD discipline)
- Always load: `.opencode/skills/code-mentor-communication/SKILL.md` -- Apply to all report output and discussion
- Production files changed -> `.opencode/skills/angular/SKILL.md`
- Nx config changed -> `.opencode/skills/nx/SKILL.md`

## Phase 4: Review the Diff

Focus ONLY on the diff, not the entire file (unless surrounding context is needed to understand the change).

**Load and apply the shared test review checklist from `.opencode/commands/partials/test-review-checklist.md`** against the diff. For TDD Adherence, check diff order if possible to assess test-first evidence.

## Phase 5: Report

IMPORTANT: Follow this format exactly. Keep findings to one line each plus one-line fix.

```
## Test Review: Local Changes

**Changed files**: X production, Y test | **Findings**: C critical, W warning, I info

### Changes Summary

| File | Type | Change |
|------|------|--------|
| libs/orders/feature/src/lib/order.component.ts | Production | Modified |
| libs/orders/feature/src/lib/order.component.spec.ts | Component unit test | Modified |
| libs/orders/data-access/src/lib/order.service.ts | Production | Added |
| libs/orders/data-access/src/lib/order.service.spec.ts | Unit test (HTTP service) | Missing |
(one line per file, compact)

### Critical

1. `file:line` -- [one-line description] _(skill: [name])_
   Fix: [one-line imperative suggestion]
(max 10. If more: "+ N more -- ask me to expand")

### Warning

1. `file:line` -- [one-line description] _(skill: [name])_
   Fix: [one-line imperative suggestion]
(max 10)

### Info

1. `file:line` -- [one-line description] _(skill: [name])_
   Fix: [one-line imperative suggestion]
(max 10)

### Missing Test Coverage

| Production File | Expected Test | Test Type | Status |
|----------------|---------------|-----------|--------|
| libs/orders/feature/src/lib/order.component.ts | order.component.cy.ts | Cypress component test | Missing |
| libs/orders/data-access/src/lib/order.service.ts | order.service.spec.ts | Unit test (HTTP service) | Missing |

(only list gaps introduced by these changes)

### What's Done Well

- [1-3 bullets about testing in these changes]

### Before You Push

- [ ] Cypress component tests pass? Run: `nx affected -t component-test`
- [ ] Unit tests pass? Run: `nx affected -t test`
- [ ] Lint clean? Run: `nx affected -t lint`
- [ ] E2E pass? Run: `nx affected -t e2e`
- [ ] Test quality: Do new Cypress tests use `data-cy` selectors and verify DOM output? Do `.spec.ts` tests assert on outcomes?
```

### Rules for findings

- Description: one sentence, states the problem.
- Fix: one sentence, imperative form. Be concrete: name the file, class, or method.
- If no findings for a severity level, omit that section entirely.

## Phase 6: Discussion

After the report, ask:

> "Want me to expand on any finding, suggest a fix, run `nx affected -t component-test,test` for you, or check if tests pass?"
