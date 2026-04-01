## <!-- Source: Custom — authored for this project -->

name: angular-state-patterns
description: Use when implementing reactive state management in Angular containers. Covers BehaviorSubject for loading/paging, Subject-per-action pattern, and subscription lifecycle management.
tags: [angular, state-management, rxjs, patterns]
categories: [development, frontend]

---

# Angular State Patterns

## Core Principle

State management in this project uses explicit RxJS subjects to represent each piece of mutable state and each user action. Loading indicators use `BehaviorSubject` with a known initial value, user actions use `Subject`-per-action, and a central `getState()` method merges all streams into a single derived observable. All subscriptions are tracked and cleaned up in `ngOnDestroy()`.

## When to Use

**Use this skill when:**

- Creating a new state service or model service that manages reactive state
- Adding a loading indicator, paging state, or other boolean flags to a service
- Implementing a new user action that triggers state changes
- Wiring up subscriptions in a container component or service
- Reviewing code for subscription leaks or improper state management

## BehaviorSubject for Loading and Paging State

Use `BehaviorSubject<T>` for any state that has a meaningful initial value and must be available synchronously to late subscribers.

### Pattern

```typescript
@Injectable()
export class TrainVariantStateService {
  // Private BehaviorSubject with initial value
  private loadingSubject$ = new BehaviorSubject<boolean>(false);
  private currentPageSubject$ = new BehaviorSubject<number>(0);
  private pageSizeSubject$ = new BehaviorSubject<number>(20);

  // Public read-only observables exposed via asObservable()
  public loading$ = this.loadingSubject$.asObservable();
  public currentPage$ = this.currentPageSubject$.asObservable();
  public pageSize$ = this.pageSizeSubject$.asObservable();

  public setLoading(value: boolean): void {
    this.loadingSubject$.next(value);
  }

  public setPage(page: number): void {
    this.currentPageSubject$.next(page);
  }
}
```

### Rules

- Always provide an initial value that represents the "not yet loaded" or "default" state (e.g., `false` for loading, `0` for page index).
- Always expose the public observable via `.asObservable()`. Never expose the `BehaviorSubject` itself, because consumers must not call `.next()` directly.
- Name the backing field with the `Subject$` suffix (see the `angular-naming-conventions` skill).
- Name the public observable with the `$` suffix.

## Subject-per-Action Pattern

Each user action (search, filter, sort, refresh, delete, etc.) is represented by its own `Subject<T>`. Public methods push values into the subject via `.next()`. A private `getState()` method merges all subject streams into a single derived state observable.

### Pattern

```typescript
@Injectable()
export class TrainVariantModelService implements OnDestroy {
  private readonly apiService = inject(TrainVariantApiService);
  private readonly stateService = inject(TrainVariantStateService);

  // One Subject per user action
  private searchSubject$ = new Subject<string>();
  private refreshSubject$ = new Subject<void>();
  private pageChangeSubject$ = new Subject<number>();

  // Public observable that merges all action streams into derived state
  public trainVariants$: Observable<Paginated<TrainVariant>>;

  private subscriptions: Subscription[] = [];

  constructor() {
    this.trainVariants$ = this.getState();
  }

  // Public methods push into subjects
  public search(text: string): void {
    this.searchSubject$.next(text);
  }

  public refresh(): void {
    this.refreshSubject$.next();
  }

  public changePage(page: number): void {
    this.pageChangeSubject$.next(page);
  }

  // Private method merges all subject streams
  private getState(): Observable<Paginated<TrainVariant>> {
    return merge(
      this.searchSubject$.pipe(
        debounceTime(300),
        distinctUntilChanged(),
        tap(() => this.stateService.setPage(0))
      ),
      this.refreshSubject$,
      this.pageChangeSubject$.pipe(tap((page) => this.stateService.setPage(page)))
    ).pipe(
      startWith(null),
      switchMap(() => combineLatest([this.stateService.currentPage$, this.stateService.pageSize$])),
      switchMap(([page, size]) => {
        this.stateService.setLoading(true);
        return this.apiService.getTrainVariants({ page, size }).pipe(finalize(() => this.stateService.setLoading(false)));
      }),
      shareReplay({ bufferSize: 1, refCount: true })
    );
  }

  public ngOnDestroy(): void {
    this.subscriptions.forEach((s) => s.unsubscribe());
  }
}
```

### Rules

- Each distinct user action gets its own `Subject<T>`. Do not reuse a single subject for multiple unrelated actions.
- Public methods are the only way to trigger actions. They call `.next()` on the appropriate subject.
- The `getState()` method is private. It is the single place where all action streams are merged and the derived state observable is composed.
- Use `startWith(null)` on the merged stream to trigger an initial load without waiting for a user action.
- Apply `shareReplay({ bufferSize: 1, refCount: true })` at the end so that multiple template subscriptions share the same execution.
- Use `switchMap` for search/navigation (cancel previous request), `exhaustMap` for submit actions (ignore while in flight).

## Manual Subscription Management with OnDestroy

This project uses manual subscription tracking via a `Subscription[]` array and cleanup in `ngOnDestroy()`.

### Pattern

```typescript
@Component({
  providers: [TrainVariantModelService, ...trainVariantStateProviders],
})
export class TrainVariantContainerComponent implements OnDestroy {
  private readonly modelService = inject(TrainVariantModelService);
  private subscriptions: Subscription[] = [];

  constructor() {
    // Track subscriptions that have side effects
    this.subscriptions.push(this.modelService.trainVariants$.subscribe());
  }

  public ngOnDestroy(): void {
    this.subscriptions.forEach((s) => s.unsubscribe());
  }
}
```

### Rules

- Declare a `private subscriptions: Subscription[]` array on any component or service that creates subscriptions.
- Push every subscription into the array at the point of creation.
- Implement `OnDestroy` and unsubscribe from all subscriptions in `ngOnDestroy()`.
- Observables consumed directly in templates via the `async` pipe do not need manual tracking (the pipe handles unsubscription).
- For services that implement `OnDestroy`, the same pattern applies. Component-scoped services (bare `@Injectable()`) are destroyed when the component is destroyed.

## Integration with Other Skills

| Skill                          | Relationship                                                                                                                                                                      |
| ------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **angular**                    | Provides the broader Angular patterns (signals, DI, `inject()`, `shareReplay`); this skill focuses specifically on the RxJS-based state patterns used in model and state services |
| **angular-naming-conventions** | Defines the `$` and `Subject$` naming conventions used throughout this skill's patterns                                                                                           |
| **architecture**               | Defines the container-model service pattern and state-providers array; this skill details the internal implementation of those patterns                                           |
| **project-structure**          | Specifies that state services live in `state/` directories with `state-providers.ts`; this skill covers what goes inside those files                                              |
| **error-handling-patterns**    | Covers `toastService.showAndThrowError()` used in API calls within `getState()` pipelines                                                                                         |

## Red Flags - Stop and Reconsider

- A `BehaviorSubject` is exposed publicly without `.asObservable()` -- consumers should never call `.next()` directly
- A single subject is reused for multiple unrelated actions -- create separate subjects
- Subscriptions are created but never added to the `subscriptions` array -- subscription leak
- `ngOnDestroy` is missing on a component or service that holds subscriptions
- `getState()` is public -- it should be private; only the derived observable it produces should be public
- `shareReplay` is missing `refCount: true` -- this can cause memory leaks
- Loading state is toggled without `finalize()` -- loading will remain `true` if the request errors

## Checklist

- [ ] Loading/paging state uses `BehaviorSubject<T>` with an appropriate initial value
- [ ] Public observables are exposed via `.asObservable()`, never the raw subject
- [ ] Each user action has its own `Subject<T>`
- [ ] Public methods push into subjects via `.next()`; no other code calls `.next()` on action subjects
- [ ] A private `getState()` method merges all action streams into a single derived observable
- [ ] `startWith(null)` triggers the initial load
- [ ] `shareReplay({ bufferSize: 1, refCount: true })` is applied to shared observables
- [ ] All subscriptions are tracked in a `Subscription[]` array
- [ ] `ngOnDestroy()` unsubscribes from all tracked subscriptions
- [ ] `finalize()` is used to reset loading state on both success and error
