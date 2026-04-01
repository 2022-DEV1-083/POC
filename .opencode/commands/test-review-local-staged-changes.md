---
name: test-review-local-staged-changes
tags: [review, testing, test-review, staged-changes]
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

- **Production**: files in `src/main/java/` (domain, application, adapters)
- **Test**: files in `src/test/java/` (unit tests, integration tests, ArchUnit tests)
- **Config**: files in `..config..` packages or build files

Further classify test files:
- **Sociable unit test**: test files for use cases/Processors (e.g., `*ProcessorTest.java`)
- **Integration test**: test files for adapters (e.g., `*IntegrationTest.java`)
- **ArchUnit test**: architecture enforcement tests (e.g., `*ArchitectureTest.java`)

## Phase 3: Load Testing Skills

Load all testing skills relevant to the changed files:

- Always load: `.opencode/skills/test-driven-development/SKILL.md` (to check test accompaniment)
- Always load: `.opencode/skills/code-mentor-communication/SKILL.md` (apply its tone to all report output)
- Production files changed → `.opencode/skills/sociable-unit-testing/SKILL.md`, `.opencode/skills/narrow-integration-testing/SKILL.md`
- Test files changed → `.opencode/skills/sociable-unit-testing/SKILL.md`, `.opencode/skills/narrow-integration-testing/SKILL.md`, `.opencode/skills/mutation-testing/SKILL.md`
- Architecture-related changes → `.opencode/skills/archunit-enforcement/SKILL.md`

## Phase 4: Review the Diff

Focus ONLY on the diff, not the entire file (unless surrounding context is needed to understand the change).

**IMPORTANT**: Load and apply the shared test review checklist from `.opencode/commands/partials/test-review-checklist.md`. This checklist contains all reusable testing checks.

Apply the checklist focusing on what changed in the diff:

### Test Accompaniment (CRITICAL check)

For every changed production file, is there a corresponding test file change?
- If production code was added/modified but no test was added/modified: CRITICAL finding.
- Exception: config files, DTOs with no logic, pure renames, getters/setters only.

## Phase 5: Report

IMPORTANT: Follow this format exactly. Keep findings to one line each plus one-line fix.

```
## Test Review: Local Changes

**Changed files**: X production, Y test | **Findings**: C critical, W warning, I info

### Changes Summary

| File | Type | Change |
|------|------|--------|
| PlaceOrderProcessor.java | Production | Modified |
| PlaceOrderProcessorTest.java | Sociable unit test | Modified |
| OrderController.java | Production | Added |
| OrderControllerIntegrationTest.java | Integration test | Missing |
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
| OrderController.java | OrderControllerIntegrationTest.java | Narrow integration test | Missing |

(only list gaps introduced by these changes)

### What's Done Well

- [1-3 bullets about testing in these changes]

### Before You Push

- [ ] Tests pass? Run: `mvn test` or `./gradlew test`
- [ ] All tests green? Verify no test failures
- [ ] Mutation coverage? Run: `mvn pitest:mutationCoverage` or `./gradlew pitest`
- [ ] Test quality: Do new tests use @DisplayName? Assert on outcomes?
```

### Rules for findings

- Description: one sentence, states the problem.
- Fix: one sentence, imperative form. Be concrete: name the file, class, or method.
- If no findings for a severity level, omit that section entirely.
- **Tone**: Apply `code-mentor-communication` skill throughout. Use supportive, mentoring language. Avoid words like "wrong", "bad", "obvious", "just", "simply". Frame findings as opportunities, not failures.

## Phase 6: Discussion

After the report, ask:

> "Want me to expand on any finding, suggest a fix, run the verification commands for you, or check if tests pass?"
