# Code Review Checklist (Shared)

This checklist is shared by all code-review commands. Do not duplicate -- reference this file.

## Angular Best Practices (from angular skill)

- **Standalone components**: Do new/changed components use standalone (default in v20+)? No `NgModule` usage for new code?
- **Signals over observables**: Do changes use `signal()`, `computed()`, `linkedSignal()` for state? Is RxJS reserved for streams/async flows only?
- **OnPush**: Is `changeDetection: ChangeDetectionStrategy.OnPush` set on new/changed components?
- **inject() over constructors**: Do changes use `inject()` instead of constructor injection?
- **Function-based APIs**: Do changes use `input()`, `output()`, `model()` instead of decorators (`@Input`, `@Output`)?
- **Native control flow**: Do changes use `@if`, `@for`, `@switch` instead of `*ngIf`, `*ngFor`, `*ngSwitch`?
- **httpResource/resource**: Do changes use `httpResource()` or `resource()` instead of manual `subscribe()` calls?

## Architecture (from architecture skill)

- **Dependency direction**: Do changes introduce wrong-direction dependencies? (Domain should not import from adapters or framework.)
- **Domain purity**: Do changes add Angular framework imports (`@angular/core`, `@angular/common/http`) to domain/model classes?
- **Adapter isolation**: Do changes make data-access services depend on each other?
- **Smart vs presentational components**: Are new/changed container (smart) components kept thin, delegating logic to services?

## Nx Module Boundaries (from nx-workspace skill)

- **Project tags**: Are `type:` and `scope:` tags set in `project.json` for new/changed projects?
- **Import rules**: Do changes respect `@nx/enforce-module-boundaries` ESLint rules?
- **Public API**: Do changes import from library internals (`libs/my-lib/src/lib/...`) instead of through the barrel export (`@my-org/my-lib`)?

## Code Quality

- **File size**: Do changes increase file size beyond 300 lines (components) or 500 lines (services)?
- **Function/method size**: Are new functions/methods small and single-purpose?
- **Naming**: Do new class/function/method names reveal intent?
- **DRY**: Is there duplicated logic?
- **TypeScript strictness**: Is `any` used where a proper type should exist? Are `satisfies`, generics, and discriminated unions used where appropriate?
- **No Map/Set**: Are `new Map()` or `new Set()` used in production code? Use `Record<K, V>` or plain objects instead of `Map`, and arrays with deduplication instead of `Set`. Maps and Sets break Angular change detection, are not JSON-serializable, and conflict with immutable state patterns.

## Error Handling (from error-handling-patterns skill)

- **HttpErrorResponse**: Are new HTTP calls handling errors via interceptors or per-call `catchError`?
- **Signal error states**: Do new `resource()`/`httpResource()` error states have proper UI handling?
- **RxJS error operators**: Are `catchError`, `retry` used appropriately in new/changed services?
- **Custom error classes**: Are meaningful error types used instead of raw `Error`?

## API Design (for services and interceptors)

- **Service thinness**: Is there domain logic leaking into Angular services (services should orchestrate, not contain business rules)?
- **DTOs/interfaces**: Are API response types separated from domain models?
- **Validation**: Are reactive forms using typed validators? Is `Validators` combined with custom validators where needed?

## Security

- Are there secrets, tokens, or credentials in the diff or production code?
- Are `environment.*.ts` files with API keys being committed or present?
- Are `.env` files or `proxy.conf.json` with passwords being committed or present?
