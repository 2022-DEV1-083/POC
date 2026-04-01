## <!-- Source: Custom — authored for this project -->

name: project-structure
description: Use when creating new libraries, directories, or organizing code within the Nx monorepo. Enforces the standard directory structure for data libs, feature libs, and i18n files.
tags: [project-structure, nx, monorepo, organization]
categories: [architecture, development]

---

# Project Structure

## Core Principle

Every library in this Nx monorepo follows a predictable internal directory layout. When developers enter a data library, they know where to find API services, public interfaces, and constants. When they enter a feature library, they know where to find containers, components, and state services. This predictability eliminates guesswork and keeps the codebase navigable as it scales.

## When to Use

**Use this skill when:**

- Creating a new data library (`libs/data/{domain}/`)
- Creating a new feature library (`libs/feat/{domain}/`)
- Adding a new directory inside an existing library
- Setting up i18n translation files for a library
- Deciding where to place constants, utilities, or state services
- Reviewing pull requests that add new files or directories

## Data Library Structure

Data libraries live in `libs/data/{domain}/` and provide the data access layer for a bounded context. They contain API services, domain types, constants, and utilities.

### Required directories

```
libs/data/{domain}/src/lib/
  api-interfaces/      # Types representing raw backend shapes (TO suffix)
  api-services/        # HTTP service classes (@Injectable providedIn: 'root')
  public-interfaces/   # Domain-facing types derived from API types
  constants/           # Domain constants (.constant.ts files)
  utils/               # Utility functions (.utils.ts files)
```

### Optional directories

```
  mock-interfaces/     # Mock data for testing
  internal/            # Internal barrel re-exports (e.g., generated REST API types)
```

### Rules

- **`api-interfaces/`** holds types that mirror the backend contract. These types use the `ApiInterface` suffix and are not exported through the library barrel.
- **`api-services/`** holds HTTP service classes. Each service acts as a repository for one bounded context and uses `@Injectable({ providedIn: 'root' })`.
- **`public-interfaces/`** holds domain types derived from API types using the `Omit<XTO, ...> & { ... }` pattern. These types are exported through the library barrel.
- **`constants/`** holds domain constants in `.constant.ts` files. Place all domain-specific constant values here, not scattered across service files.
- **`utils/`** holds pure utility functions in `.utils.ts` files.
- **`internal/`** is for barrel re-exports of generated types. Files here are never exported through the library's public `src/index.ts`.

## Feature Library Structure

Feature libraries live in `libs/feat/{domain}/` and contain the UI layer for a bounded context. They own their containers, presentational components, and all supporting code.

### Directories (include as needed)

```
libs/feat/{domain}/src/lib/
  containers/          # Smart components with model services
  components/          # Presentational (dumb) components
  pipes/               # Custom pipes
  directives/          # Custom directives
  validators/          # Custom validators
  utils/               # Utility functions
  state/               # State services and state-providers.ts
  services/            # Feature-scoped services (not API services)
  interfaces/          # Feature-local interfaces
```

### Rules

- **`containers/`** holds container (smart) components that own a model service. Each container gets its own sub-directory with the component, its template, its model service (`*-model.service.ts`), and its spec file.
- **`components/`** holds presentational (dumb) components. They receive data via inputs and emit events via outputs.
- **`state/`** holds state services (`*-state.service.ts`) and the `state-providers.ts` array. See the State Services section below.
- Only create directories that are actually needed. An empty `pipes/` directory should not exist.

## State Services

State services manage reactive state for a feature area. They live in a dedicated `state/` directory.

### Directory layout

```
state/
  train-variant-state.service.ts
  train-variant-state.service.spec.ts
  paging-state.service.ts
  paging-state.service.spec.ts
  state-providers.ts
```

### `state-providers.ts`

Group related state services into a providers array so they share the same component-scoped lifetime when listed in a container's `providers: [...]`:

```typescript
import { TrainVariantStateService } from './train-variant-state.service';
import { PagingStateService } from './paging-state.service';

export const trainVariantStateProviders = [TrainVariantStateService, PagingStateService];
```

The container component then includes this array:

```typescript
@Component({
  providers: [TrainVariantModelService, ...trainVariantStateProviders],
})
export class TrainVariantContainerComponent { ... }
```

### Rules

- State service files always use the `*-state.service.ts` naming convention.
- Every `state/` directory must contain a `state-providers.ts` file that exports the providers array.
- State providers share the component-scoped lifetime of the container that provides them.

## i18n File Organization

Translation files are distributed per library, not centralized. Each library that needs translations has its own `i18n/` directory at the library root.

### Standard layout

```
libs/feat/{domain}/
  i18n/
    en.json
    fr.json
    nl.json
```

### Rules

- Every library that uses Transloco must have an `i18n/` directory at its library root (next to `src/`).
- The directory must contain exactly three files: `en.json`, `fr.json`, `nl.json` (the three supported languages).
- Translation scopes are registered via `provideTranslocoScope()` in the feature's route configuration or module.

### Sub-scopes for error messages

When a library needs separate translation scopes for error messages, create a sub-folder under `i18n/`:

```
libs/data/{domain}/
  i18n/
    en.json
    fr.json
    nl.json
    train-planning-errors/
      en.json
      fr.json
      nl.json
```

- Sub-scope folder names use **kebab-case**.
- Each sub-scope folder contains the same three language files.
- Use sub-scopes to isolate error message translations from the main feature translations, keeping translation files focused and manageable.

## Integration with Other Skills

| Skill                          | Relationship                                                                                                                                                    |
| ------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **architecture**               | Defines the monorepo layout (`apps/`, `libs/`), library scope tags, and barrel export rules; this skill details the internal structure within each library type |
| **angular-naming-conventions** | File suffixes (`.service.ts`, `.constant.ts`, etc.) determine which directory a file belongs to in this structure                                               |
| **angular-state-patterns**     | State management patterns are implemented inside the `state/` directory described here                                                                          |
| **angular**                    | Transloco i18n configuration and `provideTranslocoScope()` integrate with the `i18n/` directories described here                                                |
| **cypress**                    | Test files (`.spec.ts`, `.cy.ts`) are co-located with their source files inside the directories described here                                                  |

## Red Flags - Stop and Reconsider

- A data library is missing `api-interfaces/`, `api-services/`, or `public-interfaces/` directories
- Constants are defined inline in service files instead of in the `constants/` directory
- A `state/` directory exists but has no `state-providers.ts` file
- Translation files are placed in a centralized location instead of per-library `i18n/` directories
- A sub-scope folder under `i18n/` uses camelCase or PascalCase instead of kebab-case
- An empty directory exists with no files in it (remove it)
- A feature library has state services outside the `state/` directory

## Checklist

- [ ] Data library has `api-interfaces/`, `api-services/`, `public-interfaces/`, `constants/`, and `utils/` directories
- [ ] Feature library only has directories that contain files (no empty directories)
- [ ] State services live in `state/` directory with a `state-providers.ts` file
- [ ] Library has `i18n/` directory at root with `en.json`, `fr.json`, `nl.json` if it uses Transloco
- [ ] Error message sub-scopes use kebab-case folder names under `i18n/`
- [ ] Constants live in `constants/` directory, not scattered across service files
