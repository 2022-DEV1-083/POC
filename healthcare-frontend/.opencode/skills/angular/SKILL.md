## <!-- Sources: angular.dev official documentation (CC BY 4.0), angular.dev/assets/context/best-practices.md -->

name: angular
description: Use when building Angular applications. Covers modern Angular (v21+) with signals, standalone components, typed reactive forms, dependency injection with inject(), functional routing, native control flow, and zoneless change detection. Incorporates Angular team's official LLM best practices.
tags: [angular, signals, components, forms, routing, di, standalone, zoneless]
categories: [development, frontend]

---

# Angular

> Based on Angular v21+. Components are standalone by default. Zoneless change detection is the default.

Angular is a web framework for building fast, reliable applications. This skill covers modern Angular patterns and best practices.

## When to Use

- Building or modifying Angular components, services, directives, or pipes
- Working with signals, state management, or reactive patterns
- Implementing routing, forms, or HTTP communication
- Making decisions about component architecture or data flow
- Reviewing Angular code for best practices

## Core Principles

- **Standalone by default** — do not set `standalone: true`, it is the default since v20
- **Signals over observables** — use signals for state; reserve RxJS for streams and complex async flows
- **OnPush everywhere** — set `changeDetection: ChangeDetectionStrategy.OnPush`
- **inject() over constructors** — use the `inject()` function for dependency injection
- **Function-based APIs** — prefer `input()`, `output()`, `computed()`, `effect()` over decorators
- **Native control flow** — use `@if`, `@for`, `@switch` instead of structural directives

---

## Components

Keep components small and focused on a single responsibility.

### Basic Structure

```typescript
@Component({
  selector: 'app-user-card',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="user-card">
      <h3>{{ name() }}</h3>
      <p>{{ email() }}</p>
    </div>
  `,
  styles: `
    .user-card { padding: 1rem; border: 1px solid #ccc; }
  `,
})
export class UserCardComponent {
  name = input.required<string>();
  email = input.required<string>();
}
```

### Component Guidelines

- Prefer inline templates for small components (under ~20 lines of HTML)
- Use external templates with paths relative to the component file for larger components
- Use `imports` array to declare dependencies — no NgModules needed
- Set `changeDetection: ChangeDetectionStrategy.OnPush` in every component

### Inputs and Outputs

Use the function-based API, not decorators:

```typescript
// Inputs
name = input<string>(); // optional input
name = input.required<string>(); // required input
name = input('default'); // input with default value
items = input<Item[]>([]); // typed with default

// Outputs
saved = output<Item>(); // emits Item
closed = output<void>(); // emits nothing

// In the component
this.saved.emit(item);
this.closed.emit();
```

### Host Bindings

Use the `host` property in the decorator, not `@HostBinding` or `@HostListener`:

```typescript
@Component({
  selector: 'app-button',
  host: {
    role: 'button',
    '[class.active]': 'isActive()',
    '(click)': 'onClick($event)',
  },
  template: `<ng-content />`,
})
export class ButtonComponent {
  isActive = input(false);

  onClick(event: MouseEvent) {
    // handle click
  }
}
```

### Content Projection

```typescript
@Component({
  selector: 'app-card',
  template: `
    <header>
      <ng-content select="[card-header]" />
    </header>
    <div class="body">
      <ng-content />
    </div>
  `,
})
export class CardComponent {}
```

Usage:

```html
<app-card>
  <h2 card-header>Title</h2>
  <p>Body content here.</p>
</app-card>
```

---

## Signals

Signals are Angular's fine-grained reactivity primitive. Use them for all component and service state.

### Writable Signals

```typescript
const count = signal(0);

// Read
console.log(count());

// Write
count.set(5);
count.update((v) => v + 1);
```

### Computed Signals

Derived state that recalculates only when dependencies change:

```typescript
const firstName = signal('Jane');
const lastName = signal('Doe');
const fullName = computed(() => `${firstName()} ${lastName()}`);
```

- Lazily evaluated and memoized
- Read-only — cannot be set or updated directly
- Dependencies are tracked dynamically

### Linked Signals

Writable signals that depend on other signals. Useful for resettable derived state:

```typescript
const options = signal(['a', 'b', 'c']);
const selected = linkedSignal(() => options()[0]); // resets when options change

// But you can still write to it
selected.set('b');
```

With access to the previous value:

```typescript
const storyParts = linkedSignal<string[], string[]>({
  source: () => storyResource.value().parts,
  computation: (newParts, previous) => {
    const existing = previous?.value ?? [];
    return [...existing, ...newParts];
  },
});
```

### Effects

Side effects that run when signal dependencies change. Use sparingly — prefer `computed()` for derived state:

```typescript
effect(() => {
  console.log(`Count changed to: ${count()}`);
});
```

When to use effects:

- Logging or analytics
- Syncing with `localStorage`
- Interacting with non-Angular APIs (DOM, third-party libraries)
- Custom rendering logic with canvas or WebGL

Do not use effects for state propagation — use `computed()` or `linkedSignal()` instead.

### Resources

Async data fetching integrated with signals:

```typescript
private userId = signal<string | undefined>(undefined);

userResource = resource({
  params: () => ({ id: this.userId() }),
  loader: async ({ params }) => {
    const response = await fetch(`/api/users/${params.id}`);
    return response.json() as Promise<User>;
  },
});

// In the template
// userResource.value()    — the data
// userResource.isLoading() — loading state
// userResource.error()    — error state
// userResource.reload()   — retry
```

### RxJS Interop

When you need to bridge between signals and observables:

```typescript
import { toSignal, toObservable } from '@angular/core/rxjs-interop';

// Observable to signal
const data = toSignal(this.http.get<Data>('/api/data'), { initialValue: null });

// Signal to observable
const count$ = toObservable(this.count);
```

### Readonly Signals

Expose writable signals as read-only to consumers:

```typescript
private readonly _count = signal(0);
readonly count = this._count.asReadonly();
```

---

## Dependency Injection

### inject() Function

Use the `inject()` function instead of constructor injection:

```typescript
@Component({
  /* ... */
})
export class UserListComponent {
  private userService = inject(UserService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
}
```

### Services

Design services around a single responsibility. Use `providedIn: 'root'` for singletons:

```typescript
@Injectable({ providedIn: 'root' })
export class AuthService {
  private currentUser = signal<User | null>(null);

  readonly user = this.currentUser.asReadonly();
  readonly isLoggedIn = computed(() => this.currentUser() !== null);

  login(credentials: Credentials): Observable<User> {
    return this.http.post<User>('/api/login', credentials).pipe(tap((user) => this.currentUser.set(user)));
  }
}
```

### Injection Tokens

For non-class dependencies:

```typescript
export const API_BASE_URL = new InjectionToken<string>('API_BASE_URL');

// Provide
providers: [
  { provide: API_BASE_URL, useValue: 'https://api.example.com' },
]

// Inject
private apiUrl = inject(API_BASE_URL);
```

---

## Templates

### Native Control Flow

Always use native control flow syntax, not `*ngIf`, `*ngFor`, or `*ngSwitch`:

```html
@if (user(); as user) {
<app-user-card [name]="user.name" [email]="user.email" />
} @else {
<p>No user found.</p>
} @for (item of items(); track item.id) {
<app-item-row [item]="item" />
} @empty {
<p>No items available.</p>
} @switch (status()) { @case ('loading') { <app-spinner /> } @case ('error') {
<p>Something went wrong.</p>
} @case ('success') { <app-results [data]="data()" /> } }
```

### Deferred Loading

Lazy-load parts of the template:

```html
@defer (on viewport) {
<app-heavy-chart [data]="chartData()" />
} @loading (minimum 200ms) {
<app-spinner />
} @placeholder {
<div class="chart-placeholder"></div>
} @error {
<p>Failed to load chart.</p>
}
```

Trigger options: `on viewport`, `on idle`, `on interaction`, `on hover`, `on timer(5s)`, `when condition()`.

### Binding Rules

- Use `class` bindings, not `ngClass`: `[class.active]="isActive()"`
- Use `style` bindings, not `ngStyle`: `[style.width.px]="width()"`
- Use the `async` pipe for observables in templates: `{{ data$ | async }}`
- Do not write arrow functions in templates — they are not supported
- Do not reference globals like `new Date()` — they are not available in templates

### Images

Use `NgOptimizedImage` for all static images:

```typescript
import { NgOptimizedImage } from '@angular/common';

@Component({
  imports: [NgOptimizedImage],
  template: `<img ngSrc="/assets/hero.jpg" width="800" height="400" priority />`,
})
```

Note: `NgOptimizedImage` does not work with inline base64 images.

---

## Routing

### Route Configuration

Use lazy loading for feature routes:

```typescript
export const routes: Routes = [
  { path: '', component: HomeComponent },
  {
    path: 'users',
    loadComponent: () => import('./users/user-list.component').then((m) => m.UserListComponent),
  },
  {
    path: 'admin',
    loadChildren: () => import('./admin/admin.routes').then((m) => m.adminRoutes),
    canActivate: [authGuard],
  },
];
```

### Functional Guards and Resolvers

Use functions, not class-based guards:

```typescript
export const authGuard: CanActivateFn = (route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (auth.isLoggedIn()) {
    return true;
  }
  return router.createUrlTree(['/login'], {
    queryParams: { returnUrl: state.url },
  });
};
```

### Route Input Binding

Bind route parameters directly to component inputs with `withComponentInputBinding()`:

```typescript
// In app config
provideRouter(routes, withComponentInputBinding());

// In the component
@Component({
  /* ... */
})
export class UserDetailComponent {
  id = input.required<string>(); // bound from :id route param
}
```

---

## Forms

**Do not use two-way binding (`[()]` "banana in a box") or `ngModel`.** Use only one-way bindings:

- `[property]` for property binding (parent → template)
- `(event)` for event binding (template → parent)

## HTTP Client

### Basic Usage

```typescript
@Injectable({ providedIn: 'root' })
export class UserService {
  private http = inject(HttpClient);

  getUsers(): Observable<User[]> {
    return this.http.get<User[]>('/api/users');
  }

  createUser(user: CreateUserDto): Observable<User> {
    return this.http.post<User>('/api/users', user);
  }
}
```

### httpResource (Signal-based)

For declarative, signal-driven HTTP requests:

```typescript
usersResource = httpResource<User[]>({
  url: '/api/users',
  params: () => ({ page: this.page().toString() }),
});

// usersResource.value()     — User[] | undefined
// usersResource.isLoading() — boolean
// usersResource.error()     — HttpErrorResponse | undefined
```

---

## State Management

### Local Component State

Use signals:

```typescript
count = signal(0);
items = signal<Item[]>([]);
selectedId = signal<string | null>(null);
```

### Derived State

Use `computed()`:

```typescript
selectedItem = computed(() => {
  const id = this.selectedId();
  return this.items().find((item) => item.id === id) ?? null;
});

totalPrice = computed(() => this.items().reduce((sum, item) => sum + item.price, 0));
```

### Service-level State

Encapsulate state in services with readonly public signals:

```typescript
@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly _items = signal<CartItem[]>([]);
  readonly items = this._items.asReadonly();
  readonly total = computed(() => this._items().reduce((sum, i) => sum + i.price * i.quantity, 0));

  add(item: CartItem) {
    this._items.update((items) => [...items, item]);
  }

  remove(id: string) {
    this._items.update((items) => items.filter((i) => i.id !== id));
  }
}
```

### Rules

- **No static variable assignments on component or service classes** — every piece of state must be a signal. Use `signal()` for writable state, `computed()` for derived state, and `input()` / `output()` / `model()` for component API.

  ```typescript
  // ❌ BAD — static variable
  myVar = 'foo';
  isOpen = false;
  items: Item[] = [];

  // ✅ GOOD — signals
  myVar = signal('foo');
  isOpen = signal(false);
  items = signal<Item[]>([]);
  ```

- Use `set()` or `update()` to modify signals — never `mutate()`
- Keep state transformations pure and predictable
- Avoid nested writable signals — flatten state when possible

---

## Zoneless Angular

Angular v21 defaults to zoneless change detection. This means `zone.js` is no longer required.

### What Changes

- Change detection is driven entirely by signals and framework-tracked events
- Manual `ChangeDetectorRef.detectChanges()` calls are rarely needed
- OnPush components with signals "just work" — no zones overhead

### Setup (when not the default)

```typescript
bootstrapApplication(AppComponent, {
  providers: [provideZonelessChangeDetection()],
});
```

### Migration Notes

- Third-party libraries that depend on `zone.js` may need patches
- Code relying on `NgZone.run()` or `NgZone.runOutsideAngular()` needs refactoring
- Test harnesses may need the `cypress/angular-zoneless` import (see Cypress skill)

---

## Accessibility

- All applications must pass AXE checks
- Follow WCAG AA minimums: focus management, color contrast, ARIA attributes
- Use semantic HTML elements
- Ensure keyboard navigation works for all interactive elements
- Provide meaningful `alt` text for images (or empty `alt=""` for decorative images)
- Use `NgOptimizedImage` which enforces `alt` attributes

---

## TypeScript Practices

- Use strict type checking (`strict: true` in tsconfig)
- Prefer type inference when the type is obvious
- Avoid the `any` type — use `unknown` when the type is uncertain
- Leverage Angular's typed APIs (typed forms, typed HTTP responses, signal generics)

---

## Project Conventions

### Access Modifiers

All class members require explicit access modifiers (`public`, `protected`, `private`), enforced by ESLint rule `@typescript-eslint/explicit-member-accessibility`. Never rely on TypeScript's implicit `public`.

```typescript
// Bad — implicit public
export class MyComponent {
  userService = inject(UserService);
  name = input.required<string>();
}

// Good — explicit modifiers
export class MyComponent {
  private readonly userService = inject(UserService);
  public name = input.required<string>();
}
```

### Injected Dependencies

Injected dependencies must be stored as `private readonly` fields:

```typescript
export class TrainVariantApiService {
  private readonly http = inject(HttpClient);
  private readonly toastService = inject(ToastService);
  private readonly apiConfig = inject(API_CONFIG);
}
```

### linkedSignal() for Mutable Derived State

Use `linkedSignal()` to create writable signals initialized from Observable-derived signals that can be locally mutated. This is useful for form fields or selections that reset when upstream data changes but can be overridden by the user:

```typescript
private readonly options = toSignal(this.options$, { initialValue: [] });
protected readonly selectedOption = linkedSignal(() => this.options()[0]);

// User can override the selection
onSelect(option: Option) {
  this.selectedOption.set(option);
}
// When options$ emits new values, selectedOption resets to the first option
```

### shareReplay for Shared Observables

All shared observables must use `shareReplay({ bufferSize: 1, refCount: true })`. Always include both options -- `bufferSize: 1` to replay the last value, and `refCount: true` to unsubscribe from the source when all subscribers unsubscribe:

```typescript
readonly trainVariants$ = this.loadTrainVariants$.pipe(
  switchMap(() => this.apiService.getAll()),
  shareReplay({ bufferSize: 1, refCount: true })
);
```

### Transloco i18n Configuration

The application uses Transloco for internationalization with the following configuration:

- **3 languages**: `nl` (Dutch, default), `fr` (French), `en` (English)
- **Default language**: `nl`
- **Scoped translations**: Use `provideTranslocoScope()` per feature library to isolate translation keys
- **Test helper**: Use `getTranslocoTestModule()` in tests to provide a working Transloco context

```typescript
// In a feature library's providers
provideTranslocoScope('trainVariant');

// In tests
TestBed.configureTestingModule({
  imports: [getTranslocoTestModule()],
});
```

### Transloco i18n Template Patterns

Use the `| transloco` pipe for translations in templates. Each library has its own `i18n/` folder with `en.json`, `fr.json`, and `nl.json` files. Translations are scoped per library via `provideTranslocoScope()`:

```html
<span>{{ 'trainVariant.name.label' | transloco }}</span>
```

### HTTP Caching

There is no explicit HTTP caching layer. `shareReplay` on derived observables prevents redundant recomputation but does not cache HTTP responses. Each new subscription chain that reaches an HTTP call will make a fresh request.

### Service Worker Caching Strategy

The application uses a Service Worker with the following caching strategy:

- **`freshness`** (network-first) for navigation requests
- **Prefetch** (cache-first) for static assets (JS, CSS, images, fonts)

### Directive Conventions

Custom directives follow these conventions:

- **Standalone** (default since Angular v20)
- **`inject()` for DI** — no constructor injection
- **Selector**: `upmCamelCase` format (e.g., `upmHighlight`, `upmAutoFocus`)
- **Location**: placed in `directives/` folders within their feature or shared library

```typescript
@Directive({
  selector: '[upmAutoFocus]',
})
export class AutoFocusDirective {
  private readonly elementRef = inject(ElementRef);
}
```

### Pipe Conventions

Custom pipes follow these conventions:

- **Standalone** (default since Angular v20)
- **Pure** by default (stateless, no side effects)
- **Own folder**: each pipe has its own folder containing `*.pipe.ts` and `*.pipe.spec.ts`

```typescript
@Pipe({
  name: 'formatTrainNumber',
  pure: true,
})
export class FormatTrainNumberPipe implements PipeTransform {
  transform(value: string): string {
    // ...
  }
}
```

### API Service DI Scope

API services in `data/*/api-services/` use `@Injectable({ providedIn: 'root' })` for application-wide singletons. They are never provided at component level:

```typescript
@Injectable({ providedIn: 'root' })
export class TrainVariantApiService {
  private readonly http = inject(HttpClient);
  // ...
}
```

### Angular Suffix Convention

All Angular building blocks must use the standard suffix convention:

- **Components**: `*Component` (e.g., `TrainVariantListComponent`)
- **Services**: `*Service` (e.g., `TrainVariantApiService`, `TrainVariantModelService`)
- **Pipes**: `*Pipe` (e.g., `FormatTrainNumberPipe`)
- **Directives**: `*Directive` (e.g., `AutoFocusDirective`)

---

## Anti-patterns

| Do not                                  | Do instead                                      |
| --------------------------------------- | ----------------------------------------------- |
| Set `standalone: true` in decorators    | Omit it — standalone is the default since v20   |
| Use `@Input()` / `@Output()` decorators | Use `input()` / `output()` functions            |
| Use constructor injection               | Use `inject()` function                         |
| Use `*ngIf`, `*ngFor`, `*ngSwitch`      | Use `@if`, `@for`, `@switch`                    |
| Use `@HostBinding` / `@HostListener`    | Use the `host` property in the decorator        |
| Use `ngClass` / `ngStyle`               | Use `class` / `style` bindings                  |
| Use `mutate()` on signals               | Use `set()` or `update()`                       |
| Write arrow functions in templates      | Move logic to `computed()` or component methods |
| Use `NgModules` for new code            | Use standalone components with `imports`        |
| Skip `ChangeDetectionStrategy.OnPush`   | Always set it in `@Component`                   |
| Use static variables (`myVar = 'foo'`)  | Use `signal('foo')` — all state must be signals |

---

## Related Skills

| Skill                          | When to use together                                                                                                                              |
| ------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------- |
| **typescript-advanced-types**  | For advanced type patterns (generics, conditional types, `satisfies`, `using`) used in Angular services and models                                |
| **error-handling-patterns**    | For `HttpErrorResponse` handling, functional interceptors, signal-based error states with `resource()`/`httpResource()`, and RxJS error operators |
| **nx-workspace**               | For workspace structure, module boundaries, and understanding project configuration in an Nx monorepo                                             |
| **nx-run-tasks**               | For running build, test, lint, serve, and other Nx tasks for Angular apps/libs                                                                    |
| **cypress**                    | For E2E testing and component testing of Angular components (signals, zoneless, `cy.mount()`)                                                     |
| **vite**                       | For understanding how `@angular/build` wraps Vite internally and which Vite features apply                                                        |
| **general-coding**             | For foundational TDD, clean architecture, and design pattern guidance that applies to all Angular code                                            |
| **test-driven-development**    | For the Red-Green-Refactor cycle when building Angular features                                                                                   |
| **sociable-unit-testing**      | For testing Angular services and domain logic with real collaborators instead of mocks                                                            |
| **angular-naming-conventions** | For file naming (kebab-case with type suffix), class suffixes, observable `$` naming, pipe name conventions, and access modifier rules            |
| **angular-state-patterns**     | For BehaviorSubject loading/paging state, Subject-per-action pattern, and subscription lifecycle management in container services                 |
| **project-structure**          | For data/feature library directory layouts, i18n file organization, and state service folder conventions                                          |

## Sources & References

This skill was authored using the following official documentation:

- [Angular Official LLM Best Practices](https://angular.dev/assets/context/best-practices.md) — Angular team's curated prompt for AI code generation
- [Angular Signals Guide](https://angular.dev/guide/signals) — Signals, computed, effect, linkedSignal, resource
- [Angular Components Guide](https://angular.dev/guide/components) — Component authoring, inputs, outputs, lifecycle
- [Angular Dependency Injection Guide](https://angular.dev/guide/di) — inject(), providedIn, injection tokens
- [Angular Routing Guide](https://angular.dev/guide/routing) — Lazy loading, functional guards, route config
- [Angular Forms Guide](https://angular.dev/guide/forms) — Typed reactive forms, validation
- [Angular Templates Guide](https://angular.dev/guide/templates) — Control flow, bindings, pipes
- [Angular Style Guide](https://angular.dev/style-guide) — Naming, structure, conventions
- [Angular AI / LLM Setup](https://angular.dev/ai/develop-with-ai) — Rules files, llms.txt, Angular CLI MCP server
- [Angular AI Design Patterns](https://angular.dev/ai/design-patterns) — resource(), linkedSignal(), streaming patterns

Documentation licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).
Angular version at time of writing: v21.
