## <!-- Source: Custom — authored for this project -->

name: angular-naming-conventions
description: Use when creating or renaming Angular files, classes, or members. Enforces file naming suffixes, selector naming, observable naming, and access modifier conventions for this codebase.
tags: [angular, naming, conventions, typescript]
categories: [development, frontend]

---

# Angular Naming Conventions

## Core Principle

Consistent naming is the lowest-cost way to make a large codebase navigable. Every file, class, member, and observable in this project follows strict naming patterns so that developers can locate code by convention, tooling can enforce boundaries, and code reviews stay focused on logic rather than style.

## When to Use

**Use this skill when:**

- Creating a new Angular file (component, service, pipe, directive, interface, constant, util, validator)
- Renaming or moving an existing file
- Declaring observables, subjects, or other reactive members
- Choosing access modifiers for component class members
- Reviewing code for naming consistency

## File Naming

All Angular files use **kebab-case** with an Angular type suffix that identifies the file's purpose at a glance.

### Standard suffixes

| File type     | Suffix               | Example                           |
| ------------- | -------------------- | --------------------------------- |
| Component     | `.component.ts`      | `train-variant-list.component.ts` |
| Service       | `.service.ts`        | `train-planning-api.service.ts`   |
| Pipe          | `.pipe.ts`           | `format-date.pipe.ts`             |
| Directive     | `.directive.ts`      | `auto-focus.directive.ts`         |
| Interface     | `.interface.ts`      | `train-variant.interface.ts`      |
| Constant      | `.constant.ts`       | `api-endpoints.constant.ts`       |
| State service | `*-state.service.ts` | `train-variant-state.service.ts`  |
| Utility       | `.utils.ts`          | `date-mapping.utils.ts`           |
| Validator     | `.validators.ts`     | `date-range.validators.ts`        |

### Rules

- Use kebab-case for all segments: `my-feature.component.ts`, never `myFeature.component.ts`.
- Interface files always end with `.interface.ts`. Do not use `.model.ts` or `.type.ts`.
- Constant files always end with `.constant.ts`. Do not use `.const.ts` or `.constants.ts`.
- State services always include the `-state` segment before `.service.ts` to distinguish them from API services and model services.
- Utility files end with `.utils.ts` (plural). Do not use `.util.ts` or `.helpers.ts`.
- Validator files end with `.validators.ts` (plural). Do not use `.validator.ts`.

## Class and Selector Naming

### Angular class suffixes

Every Angular class name ends with its type suffix in PascalCase:

| Type      | Class suffix | Example                     |
| --------- | ------------ | --------------------------- |
| Component | `*Component` | `TrainVariantListComponent` |
| Service   | `*Service`   | `TrainPlanningApiService`   |
| Pipe      | `*Pipe`      | `FormatDatePipe`            |
| Directive | `*Directive` | `AutoFocusDirective`        |

### Pipe `name` property

The `name` property in a pipe's `@Pipe()` decorator must be **camelCase**:

```typescript
@Pipe({ name: 'formatDate' })
export class FormatDatePipe implements PipeTransform { ... }
```

Do not use kebab-case or PascalCase for the pipe `name`.

## Observable and Subject Naming

### Public observables end with `$`

Every public observable property must end with a dollar sign:

```typescript
public trainVariants$: Observable<TrainVariant[]>;
public isLoading$: Observable<boolean>;
```

### BehaviorSubject and ReplaySubject fields end with `Subject$`

Private or protected subject backing fields use the `Subject$` suffix to distinguish them from the public observable they expose:

```typescript
private loadingSubject$ = new BehaviorSubject<boolean>(false);
public loading$ = this.loadingSubject$.asObservable();

private refreshSubject$ = new Subject<void>();
```

This naming makes the relationship between a subject and its public observable immediately clear.

## Access Modifier Conventions

### Explicit access modifiers on all members

Every class member (property, method) must have an explicit access modifier (`public`, `protected`, or `private`). This is enforced by ESLint rule `@typescript-eslint/explicit-member-accessibility`.

### Protected for template-only members

Use `protected` for members that are accessed only from the component's template but are not part of the component's public API:

```typescript
@Component({ ... })
export class TrainVariantListComponent {
  // Public: part of the component's external API (inputs, outputs, or programmatic access)
  public trainVariants = input.required<TrainVariant[]>();
  public selected = output<TrainVariant>();

  // Protected: used in this component's template only
  protected isExpanded = signal(false);
  protected toggleExpanded(): void { ... }

  // Private: internal implementation detail
  private subscription: Subscription;
}
```

Use `public` only for inputs, outputs, and members that form the component's programmatic API (i.e., members other components or services call directly).

## Integration with Other Skills

| Skill                      | Relationship                                                                                                                |
| -------------------------- | --------------------------------------------------------------------------------------------------------------------------- |
| **angular**                | Covers component/service architecture, signals, and DI patterns; this skill extends it with project-specific naming rules   |
| **architecture**           | Defines the monorepo layout and library conventions; file naming here must align with the directory structure defined there |
| **project-structure**      | Specifies which directories exist in data and feature libs; file suffixes here determine which directory a file belongs to  |
| **angular-state-patterns** | Uses the observable and subject naming conventions defined here when implementing state management                          |
| **general-coding**         | Enforces kebab-case directory naming; file naming here is the file-level counterpart                                        |

## Red Flags - Stop and Reconsider

- A file has no type suffix (e.g., `train-variant.ts` with no `.component.ts`, `.service.ts`, etc.)
- An observable property is missing the `$` suffix
- A BehaviorSubject/ReplaySubject field does not end with `Subject$`
- A template-bound member is marked `public` instead of `protected`
- A pipe's `name` property uses kebab-case or PascalCase instead of camelCase
- A state service file does not include `-state` before `.service.ts`
- A constant file uses `.const.ts` or `.constants.ts` instead of `.constant.ts`

## Checklist

- [ ] File name is kebab-case with the correct Angular type suffix
- [ ] Class name uses PascalCase with the matching type suffix
- [ ] Pipe `name` property is camelCase
- [ ] All public observables end with `$`
- [ ] All BehaviorSubject/ReplaySubject backing fields end with `Subject$`
- [ ] All class members have explicit access modifiers
- [ ] Template-only members are `protected`, not `public`
- [ ] State service files use `*-state.service.ts` naming
- [ ] Constant files use `.constant.ts`, utility files use `.utils.ts`, validator files use `.validators.ts`
