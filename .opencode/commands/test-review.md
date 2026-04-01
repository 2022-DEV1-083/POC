---
name: test-review
tags: [review, testing, test-review]
categories: [review, testing]
---

# Test Review

Full testing review of a module, feature, or entire codebase. Focuses exclusively on automated testing capabilities: test coverage, test quality, TDD adherence, mutation testing, and test structure.

## Input

- `$ARGUMENTS`: Optional path or package to scope the review.
  - If provided: review only files under that path.
  - If empty: review all production code under `src/main/java/` and corresponding tests under `src/test/java/`.

## Phase 1: Preparation

1. Determine scope:
   - If `$ARGUMENTS` is set, use it as the path.
   - If not, use `src/main/java/` for production code.
   - List all `.java` production files in scope. Count them.
   - Identify corresponding test files in `src/test/java/` matching the production structure.
   - If > 100 files, warn the user and ask whether to proceed or narrow scope.

2. Load these testing skills (read the SKILL.md files):
   - `.opencode/skills/test-driven-development/SKILL.md`
   - `.opencode/skills/sociable-unit-testing/SKILL.md`
   - `.opencode/skills/narrow-integration-testing/SKILL.md`
   - `.opencode/skills/mutation-testing/SKILL.md`
   - `.opencode/skills/archunit-enforcement/SKILL.md`
   - `.opencode/skills/code-mentor-communication/SKILL.md` (apply its tone to all report output)

3. Identify test files:
   - Sociable unit tests (for use cases/Processors)
   - Narrow integration tests (for adapters)
   - ArchUnit tests (for architecture rules)
   - Any other test files

## Phase 2: Review

For each production file and its corresponding test files, evaluate against this testing checklist. Record findings with severity.

**IMPORTANT**: Load and apply the shared test review checklist from `.opencode/commands/partials/test-review-checklist.md`. This checklist contains all reusable testing checks.

Additionally, apply these checks specific to full-scope reviews:

### Test Coverage (full-scope specific)

- **Test-to-production ratio**: Is there adequate test coverage? (Aim for at least one test file per production file for domain/application layers)

### Test File Organization (full-scope specific)

- **Structure**: Do test files mirror production structure (same package hierarchy)?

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
| PlaceOrderProcessor.java | PlaceOrderProcessorTest.java | Sociable unit test | Missing |
| OrderController.java | OrderControllerIntegrationTest.java | Narrow integration test | Missing |
| (ArchUnit) | HexagonalArchitectureTest.java | ArchUnit test | Missing |

(only list gaps, not files that have tests)

### Test Quality Metrics

- **Sociable unit tests**: X/Y use cases have tests (Z%)
- **Integration tests**: X/Y adapters have tests (Z%)
- **ArchUnit tests**: X/Y architecture rules enforced (Z%)
- **Mutation score**: X% (if available)
- **@DisplayName usage**: X/Y test classes use @DisplayName (Z%)

### What's Done Well

- [2-5 bullets of positive observations about testing]
```

### Rules for findings

- Description: one sentence, states the problem.
- Fix: one sentence, imperative form ("Add @DisplayName to class", "Replace Mockito.verify with outcome assertion", "Add test for boundary value 18"). Be concrete: name the file, class, or method to change.
- If no findings for a severity level, omit that section entirely.
- **Tone**: Apply `code-mentor-communication` skill throughout. Use supportive, mentoring language. Avoid words like "wrong", "bad", "obvious", "just", "simply". Frame findings as opportunities, not failures.

## Phase 4: Discussion

After the report, ask:

> "Would you like me to expand on any finding, suggest a fix for a specific issue, review mutation test results, or review a different scope?"

Do NOT claim "everything looks good" unless you verified every file. If scope was too large to review thoroughly, say so.
