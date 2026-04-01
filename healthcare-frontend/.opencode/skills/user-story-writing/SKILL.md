## <!-- Source: Custom — authored for this project -->

name: user-story-writing
description: Use when writing, reviewing, or refining user stories. Covers story format, acceptance criteria, Elephant Carpaccio slicing, Story Mapping, splitting strategies, prioritization, edge cases, and INVEST principles. Ensures stories are small, testable, and implementation-ready.
tags: [stories, requirements, agile, planning, elephant-carpaccio, story-mapping]
categories: [development, planning]

---

# User Story Writing

## Core Principle

A user story is a promise to have a conversation, not a contract. But when an AI agent writes or refines stories, they must be precise enough to implement without further clarification -- because the conversation already happened.

**Good stories drive good code.** Vague stories produce vague implementations, missed edge cases, and rework.

## Scope Boundary: Stories Only

This skill is strictly about writing user stories. When using this skill, do not include:

- **Implementation details** -- no database schemas, API designs, class hierarchies, or algorithm choices
- **Code examples** -- no code snippets, pseudocode, or programming language references
- **Technical architecture** -- no component diagrams, service boundaries, or infrastructure decisions
- **Test implementations** -- no test code or framework-specific assertions (acceptance criteria describe _behavior_, not test code)

Stories describe **what** the user needs and **why** -- never **how** it should be built. The "how" belongs to the implementation phase, guided by other skills (`architecture`, `domain-driven-design`, `test-driven-development`).

**Technical Notes** in a story are the one exception: brief, non-prescriptive constraints that affect the story ("must work offline", "existing API rate-limited to 100 req/s"). These inform the team without dictating the solution.

If a story discussion surfaces an architectural decision, flag it and defer to the `architecture` skill. If it reveals a domain modeling question, defer to `domain-driven-design`. Keep stories clean.

## When to Use

**Use this skill when:**

- Writing new user stories from requirements or feature requests
- Breaking down a validated PRD (from the `prd-interviewer` agent) into implementable stories
- Refining or splitting existing stories that are too large
- Reviewing stories for completeness before implementation
- Converting bug reports or feature ideas into actionable stories
- Breaking epics into implementable stories
- Adding acceptance criteria to existing stories
- The user asks to "write a story for..." or "create a ticket for..."

**This skill complements:**

- `prd-interviewer` agent -- PRD phases become the epics this skill breaks into stories
- `specification-by-example` skill -- expand acceptance criteria into precise, concrete examples
- `architecture` skill -- when story analysis reveals architectural decisions
- `domain-driven-design` skill -- when stories touch aggregate boundaries or domain events
- `test-driven-development` skill -- acceptance criteria become test cases

## Story Format

### Standard Template

```
As a [role/persona],
I want [capability/action],
So that [business value/outcome].
```

Every part matters:

| Part        | Purpose                                     | Anti-pattern                                       |
| ----------- | ------------------------------------------- | -------------------------------------------------- |
| **As a**    | Who benefits? Identifies the persona.       | "As a user" (too generic)                          |
| **I want**  | What capability? One specific thing.        | "I want to manage orders" (too broad)              |
| **So that** | Why? The business value justifies priority. | Omitted or restated ("so that I can do the thing") |

### Persona Guidelines

Use specific personas, not generic "user":

| Instead of     | Use                                                                               |
| -------------- | --------------------------------------------------------------------------------- |
| As a user      | As a **registered customer**                                                      |
| As an admin    | As a **warehouse manager**                                                        |
| As the system  | As a **payment processor** (or rephrase -- systems don't have stories, people do) |
| As a developer | As a **team member deploying to production**                                      |

If the project has defined personas, use them consistently. If not, suggest creating them.

### Title

Write a concise title (5-10 words) that summarizes the capability:

```
Good:  "Customer can filter orders by date range"
Bad:   "Order filtering"
Bad:   "As a customer I want to be able to filter my orders by selecting a date range"
```

## INVEST Criteria

Every story must pass INVEST. If it doesn't, fix it before considering it ready.

| Criterion       | Question                                                   | Fail action                                                     |
| --------------- | ---------------------------------------------------------- | --------------------------------------------------------------- |
| **I**ndependent | Can this be built and delivered without other stories?     | Remove dependency or merge stories                              |
| **N**egotiable  | Is there room for the team to decide _how_?                | Remove implementation details from story; keep _what_ and _why_ |
| **V**aluable    | Does the user or business get value when this ships alone? | Rewrite to deliver end-to-end value, even if minimal            |
| **E**stimable   | Can the team estimate effort?                              | Spike first, or add missing context                             |
| **S**mall       | Can it be completed in one iteration/sprint?               | Split (see splitting strategies)                                |
| **T**estable    | Can you write a concrete test for it?                      | Rewrite acceptance criteria until testable                      |

### Red Flags on INVEST

- Story requires another story to ship first -- **not Independent**
- Story specifies database schema or API shape -- **not Negotiable**
- Story is a tech task ("refactor X", "upgrade Y") with no user impact -- **not Valuable** (reframe from user perspective or make it a tech task, not a story)
- Story has unknowns that block estimation -- **not Estimable** (write a spike story first)
- Story will take multiple sprints -- **not Small** (split it)
- "It should work correctly" is the only criterion -- **not Testable**

## Acceptance Criteria

Acceptance criteria are the contract between story and implementation. They become your test cases.

Each acceptance criterion follows a two-layer pattern:

1. **The rule** -- a simple Given-When-Then statement expressing the behavior
2. **The examples** -- a Specification by Example table expanding that rule with concrete values, boundaries, and edge cases

The rule tells you _what_ the behavior is. The examples make it _unambiguous_ by showing exactly what happens with real data. See the `specification-by-example` skill for the full SBE methodology; what follows is how to apply it inline within stories.

### Format: Given-When-Then + Example Table

```
**[Rule name]:**
- Given [precondition/context],
  When [action/trigger],
  Then [expected outcome].

  | Input 1 | Input 2 | Expected | Notes |
  |---------|---------|----------|-------|
  | value   | value   | result   | why   |
  | ...     | ...     | ...      | ...   |
```

The Given-When-Then describes the rule in plain language. The table pins it down with concrete data -- including the happy path value, boundary values, and key edge cases.

Not every criterion needs a table. Use tables when:

- The rule has multiple input combinations that affect the outcome
- Boundary values matter (thresholds, limits, rounding)
- The same rule applies differently to different data variations

Skip the table when:

- The behavior is binary (one input, one outcome, no variations)
- The Given-When-Then already contains concrete values and the rule is simple enough

### Rules for Good Acceptance Criteria

1. **One behavior per criterion** -- if you write "and" in the Then clause, split it
2. **Concrete values** -- not "appropriate error message" but "displays 'Email already registered'"
3. **Cover the happy path first**, then edge cases, then error cases
4. **Include boundaries** -- min/max values, empty states, limits
5. **Specify what does NOT happen** when relevant -- "Then the order total does NOT include deleted items"
6. **Expand with examples** -- when a rule has variations or boundaries, add an example table showing the concrete cases

### Example: Complete Story with Acceptance Criteria

```markdown
## Customer can apply a discount code at checkout

As a registered customer,
I want to apply a discount code during checkout,
So that I receive the advertised discount on my order.

### Acceptance Criteria

**Discount applied to order:**

- Given I have items in my cart,
  When I enter a valid discount code,
  Then the discount is applied and the order total is reduced.

  | Cart Total | Code   | Discount Type | Discount | New Total | Shown As           |
  | ---------- | ------ | ------------- | -------- | --------- | ------------------ |
  | $100.00    | SAVE20 | 20% off       | $20.00   | $80.00    | "-$20.00 (SAVE20)" |
  | $49.99     | SAVE20 | 20% off       | $10.00   | $39.99    | "-$10.00 (SAVE20)" |
  | $100.00    | FLAT15 | $15 flat off  | $15.00   | $85.00    | "-$15.00 (FLAT15)" |
  | $10.00     | FLAT15 | $15 flat off  | $10.00   | $0.00     | "-$10.00 (FLAT15)" |

  Note: discount cannot exceed cart total (last row).

**Only one code per order:**

- Given I have already applied discount code "SAVE20",
  When I try to apply another code "EXTRA10",
  Then I see "Only one discount code can be applied per order"
  And the original discount "SAVE20" remains applied.

**Invalid or expired code rejected:**

- Given I am at checkout,
  When I enter a discount code that is not valid,
  Then I see an error message and the order total remains unchanged.

  | Code       | Reason             | Error Message                      |
  | ---------- | ------------------ | ---------------------------------- |
  | EXPIRED123 | Does not exist     | "This discount code is not valid"  |
  | SUMMER24   | Expired 2024-09-01 | "This discount code has expired"   |
  | SAVE20     | Already used once  | "This discount code has been used" |

**Minimum order not met:**

- Given a discount code requires a minimum order amount,
  When I apply it with a cart below that threshold,
  Then the discount is not applied and I see the minimum requirement.

  | Code   | Minimum | Cart Total | Applied? | Message                                        |
  | ------ | ------- | ---------- | -------- | ---------------------------------------------- |
  | SAVE20 | $50     | $30.00     | No       | "This code requires a minimum order of $50.00" |
  | SAVE20 | $50     | $50.00     | Yes      | (discount applied normally)                    |
  | SAVE20 | $50     | $49.99     | No       | "This code requires a minimum order of $50.00" |

**Empty cart:**

- Given my cart is empty,
  When I try to apply discount code "SAVE20",
  Then I see "Add items to your cart before applying a discount"
  And no discount is stored.

### Out of Scope

- Stacking multiple discount codes (separate story)
- Discount code management for admins (separate story)
- Percentage vs fixed-amount discount logic differences (covered by existing discount engine)

### Technical Notes

- Discount validation happens server-side; do not trust client-side validation alone
- Existing DiscountService.validate() can be extended
```

Notice the pattern: each criterion starts with a simple Given-When-Then rule, then an example table expands it with concrete values, boundaries, and edge cases. The "Only one code per order" and "Empty cart" criteria are simple enough that they don't need tables -- the GWT alone is unambiguous.

## Edge Cases Checklist

When writing acceptance criteria, systematically check these categories:

### Data Edge Cases

- [ ] Empty/null input
- [ ] Maximum length input
- [ ] Special characters (unicode, emoji, SQL injection attempts)
- [ ] Whitespace (leading, trailing, only spaces)
- [ ] Numeric boundaries (zero, negative, max int, decimals)
- [ ] Date boundaries (leap year, timezone, midnight, DST transitions)

### State Edge Cases

- [ ] First-time use (no prior data)
- [ ] Concurrent modification (two users editing same thing)
- [ ] Stale data (user has old version in browser)
- [ ] Partially completed flow (user abandons mid-process)
- [ ] Already performed action (double-submit, replay)

### Access Edge Cases

- [ ] Unauthorized user
- [ ] Expired session mid-action
- [ ] User accessing another user's resource
- [ ] Deleted or deactivated account performing action

### Infrastructure Edge Cases

- [ ] Network timeout during action
- [ ] External service unavailable
- [ ] Rate limiting triggered
- [ ] File upload size limits

Not every story needs all categories checked. Use judgment -- but when in doubt, add the criterion. It's cheaper to remove a test than to miss a bug.

## Elephant Carpaccio: Slice Thin

Before reaching for a specific splitting strategy, apply the Elephant Carpaccio mindset: **slice stories into the thinnest possible vertical slices that still deliver end-to-end value.**

The name comes from Alistair Cockburn's exercise: imagine slicing an elephant into paper-thin pieces. Each slice is tiny, but it's a complete cross-section -- not a leg, not a trunk, but a full slice through the whole animal.

### The Principle

Every slice must be:

- **Vertical** -- cuts through all layers (UI, logic, persistence), not a horizontal layer in isolation
- **End-to-end** -- a user can interact with it and get value
- **As thin as possible** -- the smallest increment that is still meaningful

### How to Apply

```
1. Start with the full feature
   ↓
2. Ask: "What is the absolute thinnest version a user could use?"
   ↓
3. That's your first story
   ↓
4. Ask: "What's the next thinnest increment on top of that?"
   ↓
5. Repeat until the feature is fully covered
```

### Example: Elephant Carpaccio Applied

```
Feature: "Customer can search for products"

Too thick (horizontal slices -- wrong):
  1. Build search database index
  2. Create search API endpoint
  3. Build search UI

Thin vertical slices (Elephant Carpaccio -- right):
  1. Customer can search by exact product name (one field, exact match, list results)
  2. Customer can search by partial keyword (adds fuzzy matching)
  3. Customer can filter results by category (adds one filter)
  4. Customer can sort results by price (adds sorting)
  5. Customer can paginate through results (adds pagination)
```

Each slice ships independently. Each delivers user value. The first slice might take a day; by the end you have full search.

### When Stories Feel Too Small

If a story feels trivially small, that's a signal you're doing it right. Small stories:

- Reduce risk (less work to throw away if wrong)
- Accelerate feedback (ship and learn sooner)
- Simplify estimation (small things are easier to estimate)
- Reduce merge conflicts (less code per story)

Only stop slicing when a slice would no longer deliver independent user value.

## Splitting Strategies

When a story is too large, split it using one of these proven strategies:

### 1. Split by Workflow Step

```
Original: "Customer can place an order"

Split into:
1. Customer can add items to cart
2. Customer can review cart before checkout
3. Customer can enter shipping address
4. Customer can select payment method
5. Customer can confirm and place order
```

### 2. Split by Business Rule

```
Original: "System validates order before processing"

Split into:
1. Order is rejected if cart is empty
2. Order is rejected if shipping address is missing
3. Order is rejected if payment method is declined
4. Order is rejected if item is out of stock
```

### 3. Split by Data Variation

```
Original: "Customer can pay for an order"

Split into:
1. Customer can pay with credit card
2. Customer can pay with PayPal
3. Customer can pay with store credit
```

### 4. Split by Happy Path vs Edge Cases

```
Original: "Customer can update their profile"

Split into:
1. Customer can update name and email (happy path)
2. System validates email format on profile update
3. System prevents duplicate email on profile update
4. Customer sees confirmation after profile update
```

### 5. Split by Interface

```
Original: "User can search for products"

Split into:
1. User can search by keyword (text input)
2. User can filter search results by category
3. User can sort search results by price
4. User can paginate through search results
```

### 6. Split by CRUD

Only when each operation delivers independent value:

```
Original: "Admin can manage product catalog"

Split into:
1. Admin can add a new product
2. Admin can edit product details
3. Admin can remove a product from catalog
4. Admin can view product list with search
```

### 7. Split by Failure Points (Last Resort)

Use this only when strategies 1-6 don't produce thin enough slices. Peel off error scenarios one at a time until the remaining happy path is the thinnest deliverable slice.

The idea: each distinct failure a user can encounter is independently valuable and testable. Deliver proper handling for the first error, then the second, and so on. Once the remaining story is small enough to deliver, stop splitting -- don't extract every last error into its own story.

```
Original: "Customer can transfer money to another account"

Split into:
1. Transfer fails if recipient account does not exist
2. Transfer fails if sender has insufficient funds
3. Transfer fails if amount exceeds daily limit
4. Customer can transfer money to another account (happy path -- now thin enough)
```

Notice the order: errors first, happy path last. Each error story is small, independently testable, and delivers value (the user gets clear feedback instead of a crash). The happy path story, stripped of error handling, is now simple enough to estimate and deliver in one sprint.

**Stop condition:** Once the remaining story is small enough, stop. Don't mechanically extract every possible error -- only split until the story fits.

### When NOT to Split

- Don't split if the pieces aren't independently valuable
- Don't split into "frontend" and "backend" stories (vertical, not horizontal)
- Don't split below 1-2 days of work unless there's a good reason
- Don't create "As a developer" stories for technical implementation steps

## Story Mapping

When breaking down an epic or feature area into multiple stories, use Story Mapping to organize them into a coherent backlog. Story Mapping (Jeff Patton) arranges stories in a two-dimensional grid that reveals both the big picture and the delivery sequence.

### Structure

```
Backbone (user activities, left to right):
┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐
│ Browse   │  │ Add to   │  │ Checkout │  │ Track    │
│ Products │  │ Cart     │  │          │  │ Order    │
└──────────┘  └──────────┘  └──────────┘  └──────────┘
     │              │              │              │
Walking skeleton (thinnest end-to-end path):
─────┼──────────────┼──────────────┼──────────────┼─────
     │              │              │              │
  View list      Add one item   Pay with card  View status
     │              │              │              │
Release 2:
─────┼──────────────┼──────────────┼──────────────┼─────
     │              │              │              │
  Search         Edit quantity  Pay with PayPal  Email
  by keyword                                    updates
     │              │              │              │
Release 3:
─────┼──────────────┼──────────────┼──────────────┼─────
     │              │              │              │
  Filter by      Save for       Apply discount  Return
  category       later                          request
```

### When to Use Story Mapping

- Breaking an epic into a release plan
- Identifying the walking skeleton (minimum end-to-end path)
- Finding gaps in coverage ("we have no story for what happens after checkout")
- Communicating scope and sequencing to stakeholders
- Planning incremental releases

### How to Apply

```
1. Identify user activities (backbone)
   - What are the major things users do, left to right in time?
   ↓
2. List tasks under each activity
   - What specific stories support each activity?
   ↓
3. Draw the walking skeleton
   - What is the thinnest horizontal slice that delivers end-to-end value?
   - This becomes Release 1 / MVP
   ↓
4. Slice additional releases
   - Group remaining stories into incremental releases
   - Each release adds depth to the backbone
```

The walking skeleton connects directly to Elephant Carpaccio -- it's the thinnest vertical slice through the entire user journey.

## Prioritization and Sequencing

After splitting stories, order them deliberately. The sequence matters as much as the stories themselves.

### Ordering Heuristics

Evaluate each story against these four dimensions and prioritize stories that score high on multiple:

| Dimension          | Question                                                          | Why it matters                                      |
| ------------------ | ----------------------------------------------------------------- | --------------------------------------------------- |
| **Risk reduction** | Does this story reduce an unknown?                                | Tackle unknowns early; late surprises are expensive |
| **User value**     | How much value does the user get from this alone?                 | Deliver value early and often                       |
| **Learning**       | Will building this teach us something that changes later stories? | Front-load learning to avoid rework                 |
| **Dependencies**   | Do other stories need this one first?                             | Unblock the most downstream work                    |

### Sequencing Rules

1. **Walking skeleton first** -- the thinnest end-to-end path, always
2. **Risk before comfort** -- tackle the story you're least sure about early, not last
3. **Core before edge** -- happy path stories before error-handling stories
4. **Shared foundations before variations** -- if three stories need the same capability, build that capability in the first story
5. **User-facing before internal** -- a story users can see beats an invisible improvement

### Example: Sequencing a Notification Feature

```
Bad order (easiest first):
  1. Admin can configure notification templates
  2. System sends email notifications
  3. User can set notification preferences
  4. User receives in-app notifications

Good order (risk + value driven):
  1. User receives in-app notification on order status change  ← walking skeleton, highest value
  2. User can set notification preferences (on/off per type)   ← user autonomy, learning about preferences model
  3. System sends email notifications for opted-in events       ← extends to new channel
  4. Admin can configure notification templates                 ← lowest risk, can use defaults until now
```

## Anti-Patterns

### Stories to Rewrite

| Anti-pattern                                            | Problem                                       | Fix                                                                                                                                        |
| ------------------------------------------------------- | --------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------ |
| "As a user, I want the system to be fast"               | Non-functional requirement disguised as story | Define specific performance criteria: "Search results load within 200ms for up to 1000 products"                                           |
| "As a developer, I want to refactor the payment module" | Tech task, not user value                     | Reframe: "As a customer, I want checkout to complete within 3 seconds" (if performance is the motivation) or track as tech debt separately |
| "Implement the API for orders"                          | Implementation task, no user perspective      | "As a mobile app user, I want to view my order history so I can track past purchases"                                                      |
| "As a user, I want everything to work"                  | Untestable, unbounded                         | Split into specific behaviors with concrete criteria                                                                                       |
| Giant story with 15 acceptance criteria                 | Too large to implement in one iteration       | Split using strategies above                                                                                                               |
| "As a user, I want a button that saves"                 | Specifies UI implementation                   | "As a user, I want to save my draft so I don't lose work if I navigate away"                                                               |

### Acceptance Criteria Anti-Patterns

| Anti-pattern                | Problem                   | Fix                                                                      |
| --------------------------- | ------------------------- | ------------------------------------------------------------------------ |
| "It should work correctly"  | Untestable                | Specify exact input and expected output                                  |
| "Appropriate error message" | Vague                     | Specify exact message text                                               |
| "User-friendly interface"   | Subjective                | Define specific behaviors ("form validates on submit, not on keystroke") |
| "System handles edge cases" | Incomplete                | List each edge case explicitly                                           |
| No error scenarios          | Missing half the behavior | Add Given-When-Then for each error path                                  |

## Story Readiness Checklist

Before considering a story ready for implementation:

- [ ] Follows "As a / I want / So that" format with specific persona
- [ ] Title is concise (5-10 words)
- [ ] Passes all INVEST criteria
- [ ] Has acceptance criteria in Given-When-Then format
- [ ] Criteria with variations/boundaries are expanded with example tables
- [ ] Happy path is covered
- [ ] Key edge cases are covered (use edge case checklist)
- [ ] Error scenarios are covered
- [ ] Out of scope is explicitly stated
- [ ] No implementation details in the story (negotiable)
- [ ] Story can be completed in one sprint (small)
- [ ] Each acceptance criterion has concrete values, not vague descriptions
- [ ] Technical notes included if there are non-obvious constraints

## Workflow: Writing Stories from Scratch

When asked to write user stories:

```
1. Understand the context
   - What is the feature or requirement?
   - Who are the users/personas?
   - What business value does it deliver?
   ↓
2. Draft the story
   - Write As a / I want / So that
   - Write a concise title
   ↓
3. Check INVEST
   - Independent? Valuable? Small enough?
   - If too large → split (see strategies)
   ↓
4. Write acceptance criteria
   - Happy path first
   - Then edge cases (use checklist)
   - Then error scenarios
   - Use Given-When-Then format
   ↓
5. Expand with examples (Specification by Example)
   - For each criterion with variations or boundaries, add an example table
   - Use concrete values, boundary values, and key edge cases
   - Skip tables for simple binary criteria where GWT alone is unambiguous
   - See `specification-by-example` skill for discovery techniques
   ↓
6. Add context
   - Out of scope section
   - Technical notes if relevant
   - Links to related stories if applicable
   ↓
7. Review against checklist
   - Walk through readiness checklist
   - Fix any gaps
   ↓
8. Validate completeness
   - Do the stories collectively cover the full problem?
   - Are there gaps between stories (things no story covers)?
   - Are there overlaps (two stories covering the same behavior)?
   - Does the walking skeleton deliver end-to-end value?
   - Would a stakeholder reading all stories understand the full feature?
```

## Workflow: Reviewing Existing Stories

When asked to review stories:

```
1. Check format
   - Does it follow As a / I want / So that?
   - Is the persona specific enough?
   - Is there clear business value?
   ↓
2. Check INVEST
   - Flag any violations
   - Suggest fixes for each violation
   ↓
3. Review acceptance criteria
   - Are they in Given-When-Then format?
   - Are values concrete?
   - Missing happy path? Edge cases? Error scenarios?
   ↓
4. Check example coverage
   - Do criteria with variations or boundaries have example tables?
   - Are boundary values tested (threshold, one above, one below)?
   - Are tables using concrete values, not vague descriptions?
   - Are simple binary criteria left without unnecessary tables?
   ↓
5. Check for splitting opportunities
   - Is it too large? (> 8-10 acceptance criteria is a signal)
   - Can it be split while maintaining independent value?
   ↓
6. Provide feedback
   - List what's good (briefly)
   - List what needs improvement (with specific suggestions)
   - Rewrite if requested
```

## Output Format

When writing a batch of stories (e.g., breaking down an epic or feature), structure the output as follows:

```markdown
# [Feature/Epic Name] -- User Stories

## Problem Summary

[1-3 sentences describing the problem being solved and why it matters]

## User Personas

- **[Persona 1]**: [Brief description and key needs]
- **[Persona 2]**: [Brief description and key needs]

## Stories (Prioritized)

### 1. [Story title -- walking skeleton]

As a [persona], I want [capability], So that [value].

**Acceptance Criteria:**

- Given ... When ... Then ...

**Out of Scope:** ...

### 2. [Next story]

...

## Decomposition Rationale

[Brief explanation of why you split the stories this way,
what slicing strategy was used, and how sequencing was decided]

## Coverage Summary

[How the stories collectively solve the original problem.
Note any intentional gaps deferred to future work.]
```

### Guidelines

- **Always prioritize** -- stories should be ordered by the sequencing heuristics, not randomly
- **Walking skeleton first** -- the first story (or first few) should form the thinnest end-to-end path
- **Rationale matters** -- explain your decomposition so the reader can challenge or refine it
- **Coverage summary closes the loop** -- explicitly connect stories back to the original problem

## Integration with Other Skills

| Skill / Agent                      | Integration                                                                                                                                             |
| ---------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **prd-interviewer** (agent)        | PRD phases are the primary input for story writing. Each phase maps to an epic that gets broken into stories.                                           |
| **specification-by-example**       | After writing stories, use SBE to expand acceptance criteria into precise example tables with concrete values, boundary cases, and equivalence classes. |
| **test-driven-development**        | Each acceptance criterion becomes a test case. Write the test name from the criterion before implementing.                                              |
| **architecture**                   | If a story reveals an architectural decision (e.g., "should we cache this?"), flag it and use the architecture skill.                                   |
| **domain-driven-design**           | If a story crosses aggregate boundaries or introduces new domain concepts, flag it for DDD analysis. Stories should align with bounded contexts.        |
| **verification-before-completion** | After implementing a story, verify each acceptance criterion passes before marking complete.                                                            |

## Remember

- **One story, one capability.** If you write "and" in the "I want" clause, you probably need two stories.
- **Acceptance criteria are tests.** If you can't test it, rewrite it.
- **Concrete beats abstract.** "$80" beats "the correct amount". "Email already registered" beats "appropriate error".
- **Edge cases are not optional.** The happy path is the easy part. Edge cases are where bugs live.
- **Out of scope prevents scope creep.** Explicitly state what this story does NOT cover.
- **Small is beautiful.** A story that ships in 2 days delivers value 3 days sooner than one that takes 5.
