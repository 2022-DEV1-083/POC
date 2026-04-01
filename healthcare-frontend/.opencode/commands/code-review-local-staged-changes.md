---
name: code-review-local-staged-changes
tags: [review, code-review, staged-changes, angular, nx]
categories: [review]
---

# Code Review: Local Staged Changes

Review all staged and unstaged changes before pushing.

## Phase 1: Gather Changes

1. Run `git status` to see the overall state.
2. Run `git diff --name-only` and `git diff --cached --name-only` to list changed files.
3. Run `git diff` and `git diff --cached` to see actual changes.
4. Run `git diff --stat` for a summary.
5. If no changes exist, tell the user: "No local changes found. Nothing to review." and stop.

## Phase 2: Classify Changes

Classify each changed file by layer (based on Nx project structure):

- **Domain/Model**: files in `libs/*/domain/`, `libs/*/models/`, or files containing pure TypeScript classes/interfaces with no Angular imports
- **Feature (smart components)**: files in `libs/*/feature/` or `apps/*/src/app/` containing components that inject services
- **UI (presentational components)**: files in `libs/*/ui/` containing components with only `input()`/`output()`, no injected services
- **Data-access (services/adapters)**: files in `libs/*/data-access/` or services that call `HttpClient`/`httpResource()`
- **Util**: files in `libs/*/util/` containing pure functions, pipes, validators
- **Config**: `project.json`, `tsconfig*.json`, `angular.json`, `.eslintrc.json`, `nx.json`, environment files
- **Test**: files matching `*.spec.ts`, `*.cy.ts`, `cypress/` directories

## Phase 3: Load Relevant Skills

Only load skills relevant to the changed layers:

- Domain or Model changed -> `.opencode/skills/architecture/SKILL.md`, `.opencode/skills/domain-driven-design/SKILL.md`
- Feature or UI component changed -> `.opencode/skills/angular/SKILL.md`, `.opencode/skills/cypress/SKILL.md`, `.opencode/skills/angular-naming-conventions/SKILL.md`, `.opencode/skills/project-structure/SKILL.md`
- Data-access (service/adapter) changed -> `.opencode/skills/angular/SKILL.md`, `.opencode/skills/error-handling-patterns/SKILL.md`, `.opencode/skills/angular-naming-conventions/SKILL.md`, `.opencode/skills/project-structure/SKILL.md`
- Cypress test changed -> `.opencode/skills/cypress/SKILL.md`
- Nx config changed -> `.opencode/skills/nx/SKILL.md`
- `.spec.ts` test files changed -> `.opencode/skills/angular/SKILL.md` (for `provideHttpClientTesting()` patterns)
- Always load: `.opencode/skills/test-driven-development/SKILL.md` (to check test accompaniment)
- Always load: `.opencode/skills/code-mentor-communication/SKILL.md` -- Apply to all report output and discussion

## Phase 4: Review the Diff

Focus ONLY on the diff, not the entire file (unless surrounding context is needed to understand the change).

**Load and apply the shared code review checklist from `.opencode/commands/partials/code-review-checklist.md`** against the diff.

**Load and apply the Test Coverage and Test Quality sections from `.opencode/commands/partials/test-review-checklist.md`** against the diff.

## Phase 5: Report

IMPORTANT: Follow this format exactly. Keep findings to one line each plus one-line fix.

```
## Review: Local Changes

**Changed files**: X production, Y test | **Findings**: C critical, W warning, I info

### Changes Summary

| File | Type | Change |
|------|------|--------|
| libs/orders/feature/src/lib/order.component.ts | Feature | Modified |
| libs/orders/feature/src/lib/order.component.spec.ts | Test | Modified |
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

### What's Done Well

- [1-3 bullets]

### Before You Push

- [ ] Cypress component tests pass? Run: `nx affected -t component-test`
- [ ] Unit tests pass? Run: `nx affected -t test`
- [ ] Lint clean? Run: `nx affected -t lint`
- [ ] Build clean? Run: `nx affected -t build`
- [ ] E2E pass? Run: `nx affected -t e2e`
```

### Rules for findings

- Description: one sentence, states the problem.
- Fix: one sentence, imperative form. Be concrete: name the file, class, or method.
- If no findings for a severity level, omit that section entirely.

## Phase 6: Discussion

After the report, ask:

> "Want me to expand on any finding, suggest a fix, or run the verification commands for you?"
