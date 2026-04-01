---
name: code-review
tags: [review, code-review, quality, angular, nx]
categories: [review]
---

# Code Review

Full code review of a module, feature, or entire Nx Angular codebase.

## Input

- `$ARGUMENTS`: Optional path or Nx project name to scope the review.
  - If provided: review only files under that path or project.
  - If empty: review all production code under `apps/` and `libs/`.

## Phase 1: Preparation

1. Determine scope:

   - If `$ARGUMENTS` is set, use it as the path. If it's an Nx project name, resolve its root via `nx show project $ARGUMENTS --json`.
   - If not, use `apps/` and `libs/` (excluding `node_modules`, `dist`, `.nx`).
   - List all `.ts` files in scope (exclude `*.spec.ts`, `*.cy.ts`, `*.stories.ts`). Count them.
   - If > 100 files, warn the user and ask whether to proceed or narrow scope.

2. Load these skills (read the SKILL.md files):

   - `.opencode/skills/angular/SKILL.md`
   - `.opencode/skills/architecture/SKILL.md`
   - `.opencode/skills/nx/SKILL.md`
   - `.opencode/skills/cypress/SKILL.md`
   - `.opencode/skills/typescript-advanced-types/SKILL.md`
   - `.opencode/skills/error-handling-patterns/SKILL.md`
   - `.opencode/skills/angular-naming-conventions/SKILL.md`
   - `.opencode/skills/project-structure/SKILL.md`
   - `.opencode/skills/code-mentor-communication/SKILL.md` -- Apply to all report output and discussion

3. Identify corresponding test files for the production code in scope:
   - Cypress component tests: `*.cy.ts` files co-located with components (primary testing strategy)
   - Cypress E2E tests: `*.cy.ts` files under `cypress/e2e/`
   - Unit tests: `*.spec.ts` files for pure services and domain logic (secondary, minimal)

## Phase 2: Review

For each file in scope, evaluate against the review checklists. Record findings with severity.

**Load and apply the shared code review checklist from `.opencode/commands/partials/code-review-checklist.md`.**

**Load and apply the Test Coverage and Test Quality sections from `.opencode/commands/partials/test-review-checklist.md`.**

## Phase 3: Report

IMPORTANT: Follow this format exactly. Keep findings to one line each plus one-line fix.

```
## Code Review: [scope]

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

| Production File | Expected Test | Status |
|----------------|---------------|--------|
(only list gaps, not files that have tests)

### What's Done Well

- [2-5 bullets of positive observations]
```

### Rules for findings

- Description: one sentence, states the problem.
- Fix: one sentence, imperative form ("Move X to Y", "Replace X with Y", "Add test for Z"). Be concrete: name the file, class, or method to change.
- If no findings for a severity level, omit that section entirely.

## Phase 4: Discussion

After the report, ask:

> "Would you like me to expand on any finding, suggest a fix for a specific issue, or review a different scope?"

Do NOT claim "everything looks good" unless you verified every file. If scope was too large to review thoroughly, say so.
