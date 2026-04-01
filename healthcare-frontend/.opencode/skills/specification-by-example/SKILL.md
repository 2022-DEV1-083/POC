## <!-- Source: Custom — authored for this project -->

name: specification-by-example
description: Use when defining concrete examples that specify expected behavior. Takes any input (user stories, prompts, bug reports, feature requests) and produces structured example tables and scenarios in business language. Focuses on discovering the right examples, not implementing them.
tags: [specification, examples, requirements, bdd, acceptance-criteria]
categories: [development, planning]

---

# Specification by Example

## Core Principle

Examples are the most unambiguous way to describe expected behavior. A rule says "discounts cannot exceed the order total." An example says "Given an order of $30 and a discount of $50, Then the discount applied is $30 and the remainder is forfeited." The example leaves no room for misinterpretation.

**Specification by Example (SBE)** is the practice of defining system behavior through concrete, real-world examples rather than abstract statements. These examples become the single source of truth -- precise enough to drive automated tests, readable enough for any stakeholder to verify.

This skill is about **discovering and writing** specifications. It is not about implementing them as automated tests -- that belongs to the `test-driven-development`, `sociable-unit-testing`, and `narrow-integration-testing` skills.

## Scope Boundary: Specifications Only

This skill produces specifications, not implementations. When using this skill, do not include:

- **Test code** -- no assertions, test frameworks, or programming language constructs
- **Implementation details** -- no class names, method signatures, or database queries
- **Technical architecture** -- no service boundaries, API contracts, or infrastructure concerns

Specifications describe **what the system does** in business terms. Examples use concrete values a domain expert would recognize. If writing an example requires knowledge of the codebase, you've crossed the boundary.

The one exception: **key examples** may reference domain concepts (e.g., "OrderStatus.SHIPPED") when those terms are part of the ubiquitous language shared by the team and stakeholders.

## When to Use

**Use this skill when:**

- Turning user story acceptance criteria into precise, tabular specifications
- Exploring a requirement to discover missing edge cases and boundary conditions
- A user provides a prompt, feature request, or bug report that needs concrete examples before implementation
- Clarifying ambiguous business rules through examples
- Building a shared understanding of behavior between stakeholders and developers
- Preparing specifications that will later drive automated tests

**This skill complements:**

- `user-story-writing` skill -- stories provide the _what_ and _why_; SBE provides the concrete _examples_
- `test-driven-development` skill -- SBE examples become the test cases for TDD
- `domain-driven-design` skill -- examples use ubiquitous language and reveal domain rules
- `architecture` skill -- when examples reveal cross-cutting concerns or integration boundaries

## Input Sources

SBE can work from any input that provides enough context:

| Input                                       | What to extract                                                               |
| ------------------------------------------- | ----------------------------------------------------------------------------- |
| **User story with acceptance criteria**     | Expand each criterion into concrete examples with real values                 |
| **User prompt** ("I need the system to...") | Derive rules first, then examples for each rule                               |
| **Bug report**                              | The bug is a failed example; add the expected example and surrounding cases   |
| **Feature request**                         | Identify the behavioral rules, then specify examples for each                 |
| **Existing code**                           | Reverse-engineer the examples the code implies, then verify with stakeholders |
| **Conversation or meeting notes**           | Extract implicit rules and make them explicit through examples                |

Regardless of input, the output is the same: structured examples in business language.

## The SBE Process

```
1. Identify the behavioral rules
   - What are the business rules governing this behavior?
   - One rule = one group of examples
   ↓
2. Write the key example
   - For each rule, write the simplest example that illustrates it
   - Use concrete, realistic values
   ↓
3. Explore boundaries
   - What happens at the edges? (zero, max, just below threshold, just above)
   - Apply equivalence partitioning: which inputs produce the same outcome?
   ↓
4. Explore variations
   - What data variations exist? (different types, formats, states)
   - What combinations of inputs matter?
   ↓
5. Explore failures
   - What should happen when things go wrong?
   - Invalid input, missing data, conflicting state
   ↓
6. Validate completeness
   - Does every rule have at least one example?
   - Are boundary conditions covered?
   - Would a developer know exactly what to build from these examples alone?
```

## Example Formats

### Scenario Format (Given-When-Then)

Use for behavior that involves state transitions or user interactions:

```gherkin
Rule: Discount codes cannot be applied to orders below the minimum threshold

  Example: Order meets minimum threshold
    Given a discount code "SAVE20" with minimum order $50
    And a cart with items totaling $75
    When the customer applies "SAVE20"
    Then the discount of 20% is applied
    And the order total becomes $60

  Example: Order below minimum threshold
    Given a discount code "SAVE20" with minimum order $50
    And a cart with items totaling $30
    When the customer applies "SAVE20"
    Then the discount is not applied
    And the customer sees "This code requires a minimum order of $50.00"

  Example: Order exactly at minimum threshold
    Given a discount code "SAVE20" with minimum order $50
    And a cart with items totaling $50
    When the customer applies "SAVE20"
    Then the discount of 20% is applied
    And the order total becomes $40
```

### Example Table Format

Use when multiple examples follow the same pattern and differ only in data:

```
Rule: Shipping cost depends on order weight and destination

| Weight (kg) | Destination | Expected Cost | Notes                    |
|-------------|-------------|---------------|--------------------------|
| 0.5         | Domestic    | $5.00         | Minimum weight tier       |
| 2.0         | Domestic    | $8.00         | Standard weight           |
| 5.0         | Domestic    | $12.00        | Heavy tier                |
| 0.5         | Europe      | $15.00        | International minimum     |
| 5.0         | Europe      | $35.00        | International heavy       |
| 0.5         | Oceania     | $25.00        | Remote international      |
| 30.0        | Domestic    | REJECTED      | Exceeds max weight (25kg) |
| 0.0         | Domestic    | REJECTED      | Zero weight not allowed   |
```

### Decision Table Format

Use when behavior depends on combinations of conditions:

```
Rule: Loan approval depends on credit score and income

| Credit Score | Annual Income | Employment | Approved? | Max Amount |
|-------------|---------------|------------|-----------|------------|
| 750+        | > $50,000     | Employed   | Yes       | $500,000   |
| 750+        | > $50,000     | Unemployed | Yes       | $250,000   |
| 750+        | ≤ $50,000     | Employed   | Yes       | $200,000   |
| 650-749     | > $50,000     | Employed   | Yes       | $300,000   |
| 650-749     | ≤ $50,000     | Employed   | Yes       | $100,000   |
| 650-749     | Any           | Unemployed | No        | -          |
| < 650       | Any           | Any        | No        | -          |
```

### State Transition Examples

Use when behavior depends on the current state and the action taken:

```
Rule: Order lifecycle state transitions

| Current State | Action          | New State   | Side Effects              |
|---------------|-----------------|-------------|---------------------------|
| Draft         | Submit          | Pending     | Confirmation email sent   |
| Draft         | Cancel          | Cancelled   | No email                  |
| Pending       | Pay             | Paid        | Payment receipt sent      |
| Pending       | Cancel          | Cancelled   | Refund initiated if paid  |
| Paid          | Ship            | Shipped     | Tracking email sent       |
| Paid          | Cancel          | Cancelled   | Full refund initiated     |
| Shipped       | Deliver         | Delivered   | Delivery confirmation     |
| Shipped       | Cancel          | REJECTED    | Cannot cancel after ship  |
| Delivered     | Return          | Returned    | Return label sent         |
| Delivered     | Cancel          | REJECTED    | Cannot cancel delivered   |
| Cancelled     | Any action      | REJECTED    | Terminal state            |
```

## Discovering Examples Systematically

### Equivalence Partitioning

Group inputs into classes that should produce the same outcome. Write one example per class, not one per value:

```
Rule: Age-based ticket pricing

Equivalence classes:
  - Child: 0-12 → $5
  - Teen: 13-17 → $8
  - Adult: 18-64 → $12
  - Senior: 65+ → $7

| Age | Expected Price | Class    |
|-----|---------------|----------|
| 5   | $5            | Child    |
| 15  | $8            | Teen     |
| 30  | $12           | Adult    |
| 70  | $7            | Senior   |
```

### Boundary Value Analysis

Test at the edges of each equivalence class. Bugs cluster at boundaries:

```
Boundary examples for age-based pricing:

| Age | Expected Price | Why this boundary matters      |
|-----|---------------|-------------------------------|
| 0   | $5            | Minimum valid age              |
| 12  | $5            | Last child age                 |
| 13  | $8            | First teen age                 |
| 17  | $8            | Last teen age                  |
| 18  | $12           | First adult age                |
| 64  | $12           | Last adult age                 |
| 65  | $7            | First senior age               |
| -1  | REJECTED      | Invalid age                    |
```

### Pairwise Combinations

When multiple inputs interact, test combinations that matter rather than all permutations:

```
Rule: Search filters interact

Rather than testing all 3 × 4 × 2 = 24 combinations of
(category × price range × in-stock), identify the meaningful pairs:

| Category    | Price Range | In Stock | Expected Results           |
|-------------|-------------|----------|----------------------------|
| Electronics | $0-50       | Yes      | Budget electronics in stock |
| Electronics | $100+       | No       | High-end, incl. out of stock|
| Clothing    | $50-100     | Yes      | Mid-range clothing in stock |
| Books       | $0-50       | No       | Cheap books, all            |
| Electronics | $50-100     | No       | Mid-range electronics, all  |
```

### Edge Case Discovery Checklist

Systematically probe each input for edge cases:

- [ ] **Zero / empty** -- what if this input is zero, empty, null, or blank?
- [ ] **One** -- what if there's exactly one item, one character, one cent?
- [ ] **Many** -- what if there are thousands? Does behavior change at scale?
- [ ] **Boundary** -- what happens at the threshold? One above? One below?
- [ ] **Negative** -- what if the value is negative when it shouldn't be?
- [ ] **Duplicate** -- what if the same input is provided twice?
- [ ] **Order** -- does the order of inputs matter? What if reversed?
- [ ] **Timing** -- what if this happens at midnight, at DST transition, on a leap day?
- [ ] **Unicode** -- what if the input contains emoji, RTL text, or special characters?
- [ ] **Maximum** -- what if the input is at the maximum allowed size/length/value?

## From Rules to Examples: Worked Example

**Input:** "Customers earn loyalty points on purchases. Points can be redeemed for discounts."

### Step 1: Identify the Rules

1. Points are earned on purchases
2. Points have an earning rate
3. Points can be redeemed for discounts
4. Points have a redemption rate
5. Points expire (discovered by asking "do points last forever?")
6. Not all purchases may earn points (discovered by asking "any exceptions?")

### Step 2: Key Examples

```
Rule 1: Points are earned based on purchase amount

| Purchase Amount | Points Earned | Notes             |
|-----------------|--------------|-------------------|
| $100.00         | 100          | $1 = 1 point      |
| $49.99          | 49           | Rounded down       |
| $0.50           | 0            | Below 1 point      |

Rule 2: Points can be redeemed for discounts at checkout

| Points Available | Points Redeemed | Discount Applied | Points Remaining |
|-----------------|-----------------|-----------------|-----------------|
| 500             | 500             | $5.00           | 0               |
| 500             | 200             | $2.00           | 300             |
| 50              | 100             | REJECTED        | 50              |

Rule 3: Points expire after 12 months of inactivity

| Last Activity | Today        | Points Status | Notes                    |
|---------------|-------------|---------------|--------------------------|
| 2024-01-15    | 2024-07-15  | Active        | 6 months, within window  |
| 2024-01-15    | 2025-01-14  | Active        | 364 days, still valid    |
| 2024-01-15    | 2025-01-15  | Expired       | Exactly 12 months        |
| 2024-01-15    | 2025-03-01  | Expired       | Well past expiry         |

Rule 4: Gift cards do not earn points

| Payment Method | Purchase Amount | Points Earned |
|---------------|-----------------|--------------|
| Credit card   | $100            | 100          |
| Debit card    | $100            | 100          |
| Gift card     | $100            | 0            |
| Split: $60 CC + $40 GC | $100  | 60           |
```

### Step 3: Validate

- Does every rule have examples? Yes (4 rules, 4 example groups).
- Are boundaries covered? Rounding (49 cents → 0 points), exact expiry date, split payment.
- Could a developer implement this from examples alone? Yes -- earning rate, redemption rate, expiry window, and payment exclusions are all specified with concrete values.
- Missing anything? Consider: maximum redemption per transaction, points earned on discounted items, concurrent redemption from two sessions. Flag these for discussion.

## Output Format

When producing specifications, structure the output as follows:

```markdown
# [Feature/Behavior Name] -- Specification by Example

## Context

[1-3 sentences: what behavior is being specified and where the input came from]

## Rules and Examples

### Rule 1: [Rule name in business language]

[One sentence describing the rule]

| Input 1 | Input 2 | Expected Output | Notes |
| ------- | ------- | --------------- | ----- |
| ...     | ...     | ...             | ...   |

### Rule 2: [Rule name]

...

## Boundary Examples

[Examples specifically targeting thresholds and edge cases,
if not already covered in rule examples above]

## Open Questions

[Anything discovered during example writing that needs
stakeholder input before the specification is complete]
```

### Guidelines

- **One rule, one example group** -- don't mix rules in a single table
- **Concrete values, always** -- "$49.99" not "an amount less than $50"
- **Include the 'why' column** when boundary examples need explanation
- **Flag open questions** -- SBE is a discovery process; unanswered questions are a valuable output
- **Tables over prose** -- a table with 6 rows communicates faster than 6 Given-When-Then blocks for data-driven rules
- **Scenarios over tables** -- when state transitions and side effects matter, Given-When-Then is clearer than a flat table

## Choosing the Right Format

| Situation                                                 | Preferred format                              |
| --------------------------------------------------------- | --------------------------------------------- |
| Multiple inputs produce different outputs, same structure | **Example table**                             |
| Behavior depends on combinations of conditions            | **Decision table**                            |
| Behavior depends on current state and action              | **State transition table**                    |
| Behavior involves user interaction with side effects      | **Given-When-Then scenario**                  |
| Mix of the above                                          | **Combine formats** -- use each where it fits |

## Anti-Patterns

| Anti-pattern                                                   | Problem                                   | Fix                                                                   |
| -------------------------------------------------------------- | ----------------------------------------- | --------------------------------------------------------------------- |
| "It should handle edge cases"                                  | No concrete examples                      | Write specific examples for each edge case                            |
| Abstract rules without examples                                | Rules are ambiguous without data          | Add at least one example per rule                                     |
| Only happy path examples                                       | Missing half the behavior                 | Apply boundary analysis and failure discovery                         |
| Duplicate examples that test the same equivalence class        | Waste; doesn't add information            | Keep one example per equivalence class, add boundary examples instead |
| Examples that require code knowledge to understand             | Not readable by stakeholders              | Rewrite in business language with domain terms                        |
| 50+ examples for a single rule                                 | Likely testing combinations unnecessarily | Apply equivalence partitioning; reduce to meaningful representatives  |
| Examples with vague expected outcomes ("appropriate response") | Not testable                              | Specify exact expected values                                         |

## Integration with Other Skills

| Skill                              | Integration                                                                                                                                                                                            |
| ---------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **user-story-writing**             | Stories define the _what_ and _why_. SBE takes acceptance criteria and expands them into precise examples with concrete values. Use SBE after writing stories to make acceptance criteria unambiguous. |
| **test-driven-development**        | SBE examples become TDD test cases. Each example row or scenario maps to one test. The specification is written first (SBE), then tests are written from it (TDD).                                     |
| **sociable-unit-testing**          | SBE examples for domain rules become sociable unit test inputs. The example table columns map directly to test parameters.                                                                             |
| **narrow-integration-testing**     | SBE examples involving external system interactions (API responses, database states) inform integration test scenarios.                                                                                |
| **domain-driven-design**           | SBE examples use ubiquitous language. Writing examples often reveals missing domain concepts, aggregate boundaries, or business rules that DDD should model.                                           |
| **architecture**                   | When SBE examples reveal cross-cutting concerns (e.g., "this rule applies across three services"), flag for architectural analysis.                                                                    |
| **verification-before-completion** | After implementation, verify every SBE example passes. An example that doesn't pass means the specification is not met.                                                                                |

## Remember

- **Examples beat abstractions.** A table with 5 rows communicates more precisely than a paragraph of prose.
- **Discover, don't just document.** The act of writing examples _reveals_ missing rules and edge cases. That discovery is the point.
- **Concrete values, always.** "$49.99" not "less than $50". "2025-01-15" not "after 12 months".
- **One rule, one example group.** Don't mix unrelated behaviors in the same table.
- **Flag what you don't know.** Open questions are a first-class output. An honest "I don't know what should happen here" is more valuable than a guess.
- **Tables for data, scenarios for workflows.** Use the format that communicates most clearly for each rule.
- **Stop when a developer could build it.** The specification is done when someone could implement the behavior from examples alone, without asking any clarifying questions.
