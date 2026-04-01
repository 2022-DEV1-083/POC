---
name: code-review
tags: [review, code-review, quality]
categories: [review]
---

# Code Review

Full code review of a module, feature, or entire codebase.

## Input

- `$ARGUMENTS`: Optional path or package to scope the review.
  - If provided: review only files under that path.
  - If empty: review all production code under `src/main/java/`.

## Phase 1: Preparation

1. Determine scope:
   - If `$ARGUMENTS` is set, use it as the path.
   - If not, use `src/main/java/`.
   - List all `.java` files in scope. Count them.
   - If > 100 files, warn the user and ask whether to proceed or narrow scope.

2. Load these skills (read the SKILL.md files):
   - `.opencode/skills/java-hexagonal-architecture/SKILL.md`
   - `.opencode/skills/sociable-unit-testing/SKILL.md`
   - `.opencode/skills/narrow-integration-testing/SKILL.md`
   - `.opencode/skills/mutation-testing/SKILL.md`
   - `.opencode/skills/archunit-enforcement/SKILL.md`
   - `.opencode/skills/spring-boot-api-design/SKILL.md`
   - `.opencode/skills/code-mentor-communication/SKILL.md` (apply its tone to all report output)

3. Identify corresponding test files for the production code in scope.

## Phase 2: Review

For each file in scope, evaluate against this checklist. Record findings with severity.

**IMPORTANT**: Load and apply the shared code review checklist from `.opencode/commands/partials/code-review-checklist.md`. This checklist includes all test review checks (via test-review-checklist.md) plus code review specific checks.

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
- **Tone**: Apply `code-mentor-communication` skill throughout. Use supportive, mentoring language. Avoid words like "wrong", "bad", "obvious", "just", "simply". Frame findings as opportunities, not failures.

## Phase 4: Discussion

After the report, ask:

> "Would you like me to expand on any finding, suggest a fix for a specific issue, or review a different scope?"

Do NOT claim "everything looks good" unless you verified every file. If scope was too large to review thoroughly, say so.
