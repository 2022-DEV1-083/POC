---
name: test-review
tags: [review, testing, test-review, angular, nx, cypress]
categories: [review, testing]
---

# Test Review

Full testing review of a module, feature, or entire Nx Angular codebase. Focuses exclusively on automated testing capabilities: test coverage, test quality, TDD adherence, and test structure.

## Input

- `$ARGUMENTS`: Optional path or Nx project name to scope the review.
  - If provided: review only files under that path or project.
  - If empty: review all production code under `apps/` and `libs/` and corresponding tests.

## Phase 1: Preparation

1. Determine scope:

   - If `$ARGUMENTS` is set, use it as the path. If it's an Nx project name, resolve its root via `nx show project $ARGUMENTS --json`.
   - If not, use `apps/` and `libs/` for production code.
   - List all `.ts` production files in scope (exclude `*.spec.ts`, `*.cy.ts`, `*.stories.ts`). Count them.
   - Identify corresponding test files:
     - Cypress component tests: `*.cy.ts` files co-located with components (primary testing strategy)
     - Cypress E2E tests: `*.cy.ts` files under `cypress/e2e/`
     - Unit tests: `*.spec.ts` files for pure services and domain logic (secondary, minimal)
   - If > 100 files, warn the user and ask whether to proceed or narrow scope.

2. Load these testing skills (read the SKILL.md files):

   - `.opencode/skills/cypress/SKILL.md` -- Primary: Cypress component tests and E2E
   - `.opencode/skills/test-driven-development/SKILL.md` -- TDD cycle and test-first discipline
   - `.opencode/skills/angular/SKILL.md` -- Angular patterns being tested (signals, OnPush, inject, httpResource)
   - `.opencode/skills/nx/SKILL.md` -- Nx test configuration, affected commands, project targets
   - `.opencode/skills/code-mentor-communication/SKILL.md` -- Apply to all report output and discussion

3. Identify test files by type:
   - **Cypress component tests** (primary): `*.cy.ts` co-located with components -- the main testing strategy for all interactive components
   - **Cypress E2E tests**: `*.cy.ts` under `cypress/e2e/` -- for critical user flows
   - **Unit tests** (secondary): `*.spec.ts` for pure services, domain logic, and utility functions only -- minimal, not the primary approach
   - **Nx module boundary enforcement**: `@nx/enforce-module-boundaries` in `.eslintrc.json`

## Phase 2: Review

For each production file and its corresponding test files, evaluate against the testing checklist. Record findings with severity.

**Load and apply the shared test review checklist from `.opencode/commands/partials/test-review-checklist.md`.**

Additionally, apply these **full-audit-only** checks:

### Test Coverage (full audit additions)

- **Module boundaries**: Is `@nx/enforce-module-boundaries` configured in `.eslintrc.json` with `type:` and `scope:` constraints?
- **Test-to-production ratio**: Is there adequate test coverage? (Components should have `.cy.ts`; pure services/domain should have `.spec.ts`)

### Test File Organization (full audit only)

- **Naming conventions**: Do all unit test files follow `*.spec.ts` naming? Do all Cypress tests follow `*.cy.ts` naming?
- **Nx project test targets**: Does each project have `test`, `lint`, and (where applicable) `e2e` or `component-test` targets in `project.json`?

## Phase 3: Report

IMPORTANT: Follow this format exactly. Keep findings to one line each plus one-line fix.

```
## Test Review: [scope]

**Files reviewed**: X production, Y test | **Findings**: C critical, W warning, I info

### Critical

1. `file:line` -- [one-line description] _(skill: [name])_
   Fix: [one-line imperative suggestion]
2. ...
(max 10. If more: "+ N more critical findings -- ask me to expand")

### Warning

1. `file:line` -- [one-line description] _(skill: [name])_
   Fix: [one-line imperative suggestion]
2. ...
(max 10. If more: "+ N more warnings -- ask me to expand")

### Info

1. `file:line` -- [one-line description] _(skill: [name])_
   Fix: [one-line imperative suggestion]
2. ...
(max 10. If more: "+ N more info findings -- ask me to expand")

### Missing Test Coverage

| Production File | Expected Test | Test Type | Status |
|----------------|---------------|-----------|--------|
| libs/orders/feature/src/lib/order.component.ts | order.component.cy.ts | Cypress component test | Missing |
| libs/orders/data-access/src/lib/order.service.ts | order.service.spec.ts | Unit test (HTTP service) | Missing |
| apps/my-app/cypress/e2e/ | order-flow.cy.ts | Cypress E2E | Missing |
| .eslintrc.json | @nx/enforce-module-boundaries | Nx boundary enforcement | Missing |

(only list gaps, not files that have tests)

### Test Quality Metrics

- **Cypress component tests**: X/Y components have `.cy.ts` tests (Z%) -- primary testing strategy
- **Cypress E2E tests**: X critical user flows covered
- **Unit tests (.spec.ts)**: X/Y pure services/domain classes have tests (Z%) -- secondary, for non-UI logic only
- **Nx module boundaries**: Configured / Not configured
- **describe/it naming**: X/Y test files use behavior-descriptive names (Z%)

### What's Done Well

- [2-5 bullets of positive observations about testing]
```

### Rules for findings

- Description: one sentence, states the problem.
- Fix: one sentence, imperative form ("Create `order.component.cy.ts` with `cy.mount()` and proper providers", "Add `data-cy` attribute to submit button", "Replace `expect(spy).toHaveBeenCalled()` with outcome assertion"). Be concrete: name the file, class, or method to change.
- If no findings for a severity level, omit that section entirely.

## Phase 4: Discussion

After the report, ask:

> "Would you like me to expand on any finding, suggest a fix for a specific issue, or review a different scope?"

Do NOT claim "everything looks good" unless you verified every file. If scope was too large to review thoroughly, say so.
