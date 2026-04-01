---
name: code-review-local-staged-changes
tags: [review, code-review, staged-changes]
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

Classify each changed file by layer:

- **Domain**: files in `..domain..` packages
- **Application**: files in `..application..` packages
- **Adapter (in)**: files in `..adapter.in..` packages
- **Adapter (out)**: files in `..adapter.out..` packages
- **Config**: files in `..config..` packages
- **Test**: files in `src/test/`

## Phase 3: Load Relevant Skills

Only load skills relevant to the changed layers:

- Domain or Application changed → `.opencode/skills/java-hexagonal-architecture/SKILL.md`, `.opencode/skills/sociable-unit-testing/SKILL.md`
- Adapter (in/web) changed → `.opencode/skills/spring-boot-api-design/SKILL.md`, `.opencode/skills/narrow-integration-testing/SKILL.md`
- Adapter (out) changed → `.opencode/skills/narrow-integration-testing/SKILL.md`
- Test files changed → `.opencode/skills/sociable-unit-testing/SKILL.md`, `.opencode/skills/narrow-integration-testing/SKILL.md`, `.opencode/skills/mutation-testing/SKILL.md`
- Always load: `.opencode/skills/test-driven-development/SKILL.md` (to check test accompaniment)
- Always load: `.opencode/skills/code-mentor-communication/SKILL.md` (apply its tone to all report output)

## Phase 4: Review the Diff

Focus ONLY on the diff, not the entire file (unless surrounding context is needed to understand the change).

**IMPORTANT**: Load and apply the shared code review checklist from `.opencode/commands/partials/code-review-checklist.md`. This checklist contains all reusable code review checks.

Apply the checklist focusing on what changed in the diff:

### Test Accompaniment (CRITICAL check)

For every changed production file, is there a corresponding test file change?
- If production code was added/modified but no test was added/modified: CRITICAL finding.
- Exception: config files, DTOs with no logic, pure renames.

### Security (local-staged-changes specific)

- Are there secrets, tokens, or credentials in the diff?
- Are `.env` files or `application-*.yml` with passwords being committed?

## Phase 5: Report

IMPORTANT: Follow this format exactly. Keep findings to one line each plus one-line fix.

```
## Review: Local Changes

**Changed files**: X production, Y test | **Findings**: C critical, W warning, I info

### Changes Summary

| File | Type | Change |
|------|------|--------|
| PlaceOrderProcessor.java | Application | Modified |
| PlaceOrderProcessorTest.java | Test | Modified |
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

- [ ] Tests pass? Run: `mvn test` or `./gradlew test`
- [ ] Build clean? Run: `mvn verify` or `./gradlew build`
- [ ] Mutation coverage? Run: `mvn pitest:mutationCoverage`
```

### Rules for findings

- Description: one sentence, states the problem.
- Fix: one sentence, imperative form. Be concrete: name the file, class, or method.
- If no findings for a severity level, omit that section entirely.
- **Tone**: Apply `code-mentor-communication` skill throughout. Use supportive, mentoring language. Avoid words like "wrong", "bad", "obvious", "just", "simply". Frame findings as opportunities, not failures.

## Phase 6: Discussion

After the report, ask:

> "Want me to expand on any finding, suggest a fix, or run the verification commands for you?"
