---
name: code-review-commits
tags: [review, code-review, commits]
categories: [review]
---

# Code Review: Commits

Review commits in a range. Scores each commit, validates findings against current codebase, and sorts from worst to best.

## Input

- `$ARGUMENTS`: The range to review. Supports multiple formats:
  - **Empty or not provided** → default to last 10 commits
  - **Number** (e.g., `10`) → last N commits
  - **Date** (e.g., `2025-01-15`) → commits since that date
  - **Ref range** (e.g., `main..feature/orders`) → use as git range directly
  - **Branch name** (e.g., `feature/orders`) → compare to main: `main..feature/orders`
  - If unparseable → ask the user for clarification

## Phase 1: Parse Range

Determine the git commands based on `$ARGUMENTS`:

- **Empty**: `git log -10 --format="%H %ad %an %s" --date=short` and `git diff HEAD~10..HEAD`
- **Number N**: `git log -N --format="%H %ad %an %s" --date=short` and `git diff HEAD~N..HEAD`
- **Date D**: `git log --since="D" --format="%H %ad %an %s" --date=short` and compute aggregate diff from oldest commit in range
- **Ref range R**: `git log R --format="%H %ad %an %s" --date=short` and `git diff R`
- **Branch B**: `git log main..B --format="%H %ad %an %s" --date=short` and `git diff main..B`

## Phase 2: Gather Context

1. Run the appropriate `git log` command to get: full hash, date, author full name, subject.
2. Run `git diff --stat` for the range to get file change summary.
3. Count total commits, files changed, lines added/removed.
4. If 0 commits found, tell user and stop.

## Phase 3: Load Skills

Load all skills (broad review across commits):

- `.opencode/skills/java-hexagonal-architecture/SKILL.md`
- `.opencode/skills/sociable-unit-testing/SKILL.md`
- `.opencode/skills/narrow-integration-testing/SKILL.md`
- `.opencode/skills/mutation-testing/SKILL.md`
- `.opencode/skills/archunit-enforcement/SKILL.md`
- `.opencode/skills/spring-boot-api-design/SKILL.md`
- `.opencode/skills/test-driven-development/SKILL.md`
- `.opencode/skills/code-mentor-communication/SKILL.md` (apply its tone to all report output)

## Phase 4: Two-Pass Review

### Pass 1: Per-Commit Review

For each commit in the range (chronological order):

1. Get the commit diff: `git show <hash> --stat` and `git show <hash>` for full diff.
2. Apply review checklist:
   - **IMPORTANT**: Load and apply the shared code review checklist from `.opencode/commands/partials/code-review-checklist.md`. This checklist contains all reusable code review checks.
   - Focus on what changed in this commit: architecture violations, code quality issues, API design problems, test accompaniment, test quality.
3. Record each finding with: commit hash, file, line, description, severity (critical/warning/info), skill name.

### Pass 2: Validate Against Current State

CRITICAL: This pass prevents reporting issues that were already fixed in later commits.

For each finding from Pass 1:

1. Check if the file still exists at HEAD: `git show HEAD:<file>` (or `git ls-files <file>`)
2. If the file exists, read the current version and check if the specific issue is still present.
3. If the issue is gone, find which later commit resolved it:
   - Use `git log <finding_commit>..HEAD -- <file>` to find commits that touched the file after the finding.
   - Identify the resolving commit.
4. Classify the finding:
   - **Open**: issue still present at HEAD → counts toward score, gets `Fix:` line
   - **Resolved**: issue no longer present at HEAD → strikethrough in report, note resolving commit, does NOT count toward score

Special cases:
- **File deleted in later commit**: finding is **Resolved** (file no longer exists)
- **File renamed**: check new path via `git log --follow`; if issue persists under new name, it's **Open**
- **Missing test file**: check if test file exists at HEAD; if it does now, finding is **Resolved**
- **Commit discipline findings** (bad message, non-atomic): these are about the commit itself, not the code. They go in the Commit Discipline section and do NOT affect the score.

## Phase 5: Score Calculation

For each commit, calculate score based on **open findings only**:

```
score = 10 - (open_criticals × 2) - (open_warnings × 1) - (open_infos × 0.5)
score = max(1, min(10, round(score)))
```

| Example | Score |
|---------|-------|
| 0 findings | 10 |
| 2 info | 9 |
| 1 warning | 9 |
| 1 critical | 8 |
| 1 critical + 2 warnings | 6 |
| 3 critical | 4 |
| 5 critical | 1 |

Resolved findings do NOT penalize the score.

## Phase 6: Report

IMPORTANT: Follow this format exactly. Keep it scannable.

```
## Review: [range description]

**Commits**: N | **Files changed**: X | **Lines**: +A / -B

### Summary

| Score | Commit | Date | Author | Description | Open | Resolved |
|------:|--------|------|--------|-------------|------|----------|
| 4/10  | abc123 | 2025-01-20 | Jane Doe | Add order placement use case | 3C 1W | -- |
| 7/10  | def456 | 2025-01-21 | John Smith | Add persistence adapter | 1W 1I | 2 resolved |
| 10/10 | ghi789 | 2025-01-22 | Jane Doe | Add sociable tests for order | -- | -- |
(sorted worst to best by score)

Open column: count of open criticals (C), warnings (W), infos (I). Use "--" if none.
Resolved column: count of findings that were fixed in later commits. Use "--" if none.

---

### [4/10] 2025-01-20 -- Jane Doe -- Add order placement use case

1. `order/domain/Order.java:3` -- Domain imports Spring annotation _(skill: java-hexagonal-architecture)_
   Fix: Remove @Service; wire via @Configuration bean method.
2. `order/application/PlaceOrderProcessor.java` -- No test accompanies this production code _(skill: test-driven-development)_
   Fix: Create PlaceOrderProcessorTest.java with in-memory adapters.
3. ~~`order/adapter/in/web/OrderController.java:52` -- Discount logic in controller _(skill: spring-boot-api-design)_~~
   Resolved in def456 (2025-01-21 -- John Smith -- Refactor controller)

---

### [7/10] 2025-01-21 -- John Smith -- Add persistence adapter

1. `order/adapter/out/persistence/JpaOrderRepositoryIntegrationTest.java:15` -- Uses H2 instead of Testcontainers _(skill: narrow-integration-testing)_
   Fix: Replace with Testcontainers PostgreSQLContainer matching production DB.
2. ~~`order/adapter/out/persistence/OrderJpaMapper.java:30` -- Mapping misses currency field _(skill: java-hexagonal-architecture)_~~
   Resolved in ghi789 (2025-01-22 -- Jane Doe -- Fix mapper)

---

### [10/10] 2025-01-22 -- Jane Doe -- Add sociable tests for order

No open findings.
```

### Rules for per-commit sections

- Only show commits that have at least one finding (open or resolved). If a commit has zero findings, include it in the summary table only.
- Open findings: numbered, with `Fix:` line. Max 10 per commit.
- Resolved findings: strikethrough, with note naming the resolving commit hash, date, author, and description. No `Fix:` line.
- List open findings first, then resolved findings.
- If more than 10 total findings for a commit: show top 10 by severity (criticals first), then "+ N more -- ask me to expand".
- **Tone**: Apply `code-mentor-communication` skill throughout. Use supportive, mentoring language. Avoid words like "wrong", "bad", "obvious", "just", "simply". Frame findings as opportunities, not failures.

### Commit Discipline section

After all per-commit sections, add:

```
### Commit Discipline

- [2-5 bullets about process quality across the range]
```

Cover:
- Are commits atomic (one logical change each)?
- Do commit messages explain "why"?
- Is there evidence of TDD (test commits before/alongside implementation)?
- Are there squash candidates ("fix typo", "oops", "WIP")?
- Pattern observation: if multiple commits introduced issues later fixed, note: "N commits introduced issues fixed in later commits -- consider running ArchUnit/tests before committing."

### What's Done Well section

```
### What's Done Well

- [2-5 bullets of positive observations across the range]
```

## Phase 7: Discussion

After the report, ask:

> "Want me to expand on any finding, review a specific commit in detail, or suggest fixes?"
