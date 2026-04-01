## <!-- Source: Custom — authored for this project, based on wshobson/agents -->

name: error-handling-patterns
description: Error handling patterns for TypeScript and Angular applications including custom error hierarchies, Result types, HttpErrorResponse handling, functional interceptors, signal-based error states, RxJS error operators, circuit breakers, and graceful degradation. Use when implementing error handling, designing APIs, or improving application reliability.
tags: [error-handling, resilience, patterns, typescript, angular, rxjs]
categories: [development]

---

# Error Handling Patterns

Build resilient applications with robust error handling strategies that gracefully handle failures and provide excellent debugging experiences.

## When to Use This Skill

- Implementing error handling in new features
- Designing error-resilient APIs
- Debugging production issues
- Improving application reliability
- Creating better error messages for users and developers
- Implementing retry and circuit breaker patterns
- Handling async/concurrent errors
- Handling Angular `HttpErrorResponse` and writing HTTP interceptors
- Managing error states in Angular signals and `resource()` / `httpResource()`
- Using RxJS error operators (`catchError`, `retry`) in Angular services

## Core Concepts

### 1. Error Handling Philosophies

**Exceptions vs Result Types:**

- **Exceptions**: Traditional try-catch, disrupts control flow
- **Result Types**: Explicit success/failure, functional approach
- **Error Codes**: C-style, requires discipline
- **Option/Maybe Types**: For nullable values

**When to Use Each:**

- Exceptions: Unexpected errors, exceptional conditions
- Result Types: Expected errors, validation failures
- Panics/Crashes: Unrecoverable errors, programming bugs

### 2. Error Categories

**Recoverable Errors:**

- Network timeouts
- Missing files
- Invalid user input
- API rate limits

**Unrecoverable Errors:**

- Out of memory
- Stack overflow
- Programming bugs (null pointer, etc.)

## TypeScript/JavaScript Patterns

### Core Error Handling

**Custom Error Classes:**

```typescript
// Custom error classes
class ApplicationError extends Error {
  constructor(message: string, public code: string, public statusCode: number = 500, public details?: Record<string, any>) {
    super(message);
    this.name = this.constructor.name;
    Error.captureStackTrace(this, this.constructor);
  }
}

class ValidationError extends ApplicationError {
  constructor(message: string, details?: Record<string, any>) {
    super(message, 'VALIDATION_ERROR', 400, details);
  }
}

class NotFoundError extends ApplicationError {
  constructor(resource: string, id: string) {
    super(`${resource} not found`, 'NOT_FOUND', 404, { resource, id });
  }
}

// Usage
function getUser(id: string): User {
  const user = users.find((u) => u.id === id);
  if (!user) {
    throw new NotFoundError('User', id);
  }
  return user;
}
```

**Result Type Pattern:**

```typescript
// Result type for explicit error handling
type Result<T, E = Error> = { ok: true; value: T } | { ok: false; error: E };

// Helper functions
function Ok<T>(value: T): Result<T, never> {
  return { ok: true, value };
}

function Err<E>(error: E): Result<never, E> {
  return { ok: false, error };
}

// Usage
function parseJSON<T>(json: string): Result<T, SyntaxError> {
  try {
    const value = JSON.parse(json) as T;
    return Ok(value);
  } catch (error) {
    return Err(error as SyntaxError);
  }
}

// Consuming Result
const result = parseJSON<User>(userJson);
if (result.ok) {
  console.log(result.value.name);
} else {
  console.error('Parse failed:', result.error.message);
}

// Chaining Results
function chain<T, U, E>(result: Result<T, E>, fn: (value: T) => Result<U, E>): Result<U, E> {
  return result.ok ? fn(result.value) : result;
}
```

**Async Error Handling:**

```typescript
// Async/await with proper error handling
async function fetchUserOrders(userId: string): Promise<Order[]> {
  try {
    const user = await getUser(userId);
    const orders = await getOrders(user.id);
    return orders;
  } catch (error) {
    if (error instanceof NotFoundError) {
      return []; // Return empty array for not found
    }
    if (error instanceof NetworkError) {
      // Retry logic
      return retryFetchOrders(userId);
    }
    // Re-throw unexpected errors
    throw error;
  }
}

// Promise error handling
function fetchData(url: string): Promise<Data> {
  return fetch(url)
    .then((response) => {
      if (!response.ok) {
        throw new NetworkError(`HTTP ${response.status}`);
      }
      return response.json();
    })
    .catch((error) => {
      console.error('Fetch failed:', error);
      throw error;
    });
}
```

### Angular-Specific Error Handling

**HttpErrorResponse Handling:**

```typescript
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

@Component({
  /* ... */
})
export class UserComponent {
  private http = inject(HttpClient);

  loadUser(id: string) {
    return this.http.get<User>(`/api/users/${id}`).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 404) {
          return throwError(() => new NotFoundError('User', id));
        }
        if (error.status === 0) {
          // Network error — server unreachable
          return throwError(() => new NetworkError('Server unreachable'));
        }
        return throwError(() => new ApplicationError(error.error?.message ?? 'Request failed', 'HTTP_ERROR', error.status, { url: error.url }));
      })
    );
  }
}
```

**Functional HTTP Error Interceptor (Angular 17+):**

```typescript
import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      switch (error.status) {
        case 401:
          router.navigate(['/login']);
          break;
        case 403:
          router.navigate(['/forbidden']);
          break;
        case 503:
          // Service unavailable — could trigger circuit breaker
          console.error('Service unavailable:', req.url);
          break;
      }
      return throwError(() => error);
    })
  );
};

// Register in app config
export const appConfig: ApplicationConfig = {
  providers: [provideHttpClient(withInterceptors([errorInterceptor]))],
};
```

**Signal-Based Error States with `resource()` and `httpResource()`:**

```typescript
import { Component, signal, computed } from '@angular/core';
import { httpResource } from '@angular/common/http';

@Component({
  template: `
    @if (users.isLoading()) {
    <app-spinner />
    } @if (users.error(); as error) {
    <app-error-banner [error]="error" (retry)="refresh()" />
    } @if (users.hasValue()) {
    <app-user-list [users]="users.value()!" />
    }
  `,
})
export class UsersComponent {
  private searchTerm = signal('');

  // httpResource handles loading/error/value states automatically
  users = httpResource<User[]>(() => ({
    url: '/api/users',
    params: { q: this.searchTerm() },
  }));

  refresh() {
    this.users.reload();
  }
}
```

**RxJS Error Operators:**

```typescript
import { catchError, retry, timer, throwError, EMPTY } from 'rxjs';

// Retry with exponential backoff
this.http.get<Data>('/api/data').pipe(
  retry({
    count: 3,
    delay: (error, retryCount) => {
      // Exponential backoff: 1s, 2s, 4s
      return timer(Math.pow(2, retryCount - 1) * 1000);
    },
    resetOnSuccess: true,
  }),
  catchError((error: HttpErrorResponse) => {
    if (error.status === 404) {
      return EMPTY; // Swallow — resource doesn't exist
    }
    return throwError(() => error); // Re-throw others
  })
);
```

**Retry with Exponential Backoff (Standalone):**

```typescript
async function withRetry<T>(fn: () => Promise<T>, maxAttempts = 3, backoffFactor = 2): Promise<T> {
  let lastError: unknown;
  for (let attempt = 0; attempt < maxAttempts; attempt++) {
    try {
      return await fn();
    } catch (error) {
      lastError = error;
      if (attempt < maxAttempts - 1) {
        await new Promise((r) => setTimeout(r, backoffFactor ** attempt * 1000));
      }
    }
  }
  throw lastError;
}

// Usage
const data = await withRetry(() => fetch('/api/data').then((r) => r.json()));
```

## Universal Patterns

### Pattern 1: Circuit Breaker

Prevent cascading failures in distributed systems.

```typescript
type CircuitState = 'closed' | 'open' | 'half_open';

class CircuitBreaker {
  private failureCount = 0;
  private successCount = 0;
  private state: CircuitState = 'closed';
  private lastFailureTime: number | null = null;

  constructor(private failureThreshold = 5, private timeoutMs = 60_000, private successThreshold = 2) {}

  async call<T>(fn: () => Promise<T>): Promise<T> {
    if (this.state === 'open') {
      if (Date.now() - (this.lastFailureTime ?? 0) > this.timeoutMs) {
        this.state = 'half_open';
        this.successCount = 0;
      } else {
        throw new Error('Circuit breaker is OPEN');
      }
    }

    try {
      const result = await fn();
      this.onSuccess();
      return result;
    } catch (error) {
      this.onFailure();
      throw error;
    }
  }

  private onSuccess(): void {
    this.failureCount = 0;
    if (this.state === 'half_open') {
      this.successCount++;
      if (this.successCount >= this.successThreshold) {
        this.state = 'closed';
        this.successCount = 0;
      }
    }
  }

  private onFailure(): void {
    this.failureCount++;
    this.lastFailureTime = Date.now();
    if (this.failureCount >= this.failureThreshold) {
      this.state = 'open';
    }
  }
}

// Usage
const breaker = new CircuitBreaker();
const data = await breaker.call(() => externalApi.getData());
```

### Pattern 2: Error Aggregation

Collect multiple errors instead of failing on first error.

```typescript
class ErrorCollector {
  private errors: Error[] = [];

  add(error: Error): void {
    this.errors.push(error);
  }

  hasErrors(): boolean {
    return this.errors.length > 0;
  }

  getErrors(): Error[] {
    return [...this.errors];
  }

  throw(): never {
    if (this.errors.length === 1) {
      throw this.errors[0];
    }
    throw new AggregateError(this.errors, `${this.errors.length} errors occurred`);
  }
}

// Usage: Validate multiple fields
function validateUser(data: any): User {
  const errors = new ErrorCollector();

  if (!data.email) {
    errors.add(new ValidationError('Email is required'));
  } else if (!isValidEmail(data.email)) {
    errors.add(new ValidationError('Email is invalid'));
  }

  if (!data.name || data.name.length < 2) {
    errors.add(new ValidationError('Name must be at least 2 characters'));
  }

  if (!data.age || data.age < 18) {
    errors.add(new ValidationError('Age must be 18 or older'));
  }

  if (errors.hasErrors()) {
    errors.throw();
  }

  return data as User;
}
```

### Pattern 3: Graceful Degradation

Provide fallback functionality when errors occur.

```typescript
async function withFallback<T>(primary: () => Promise<T>, fallback: () => Promise<T>, logError = true): Promise<T> {
  try {
    return await primary();
  } catch (error) {
    if (logError) {
      console.error('Primary function failed:', error);
    }
    return fallback();
  }
}

// Usage
const profile = await withFallback(
  () => fetchFromCache(userId),
  () => fetchFromDatabase(userId)
);

// Multiple fallbacks
async function tryFirst<T>(...fns: Array<() => Promise<T>>): Promise<T | undefined> {
  for (const fn of fns) {
    try {
      return await fn();
    } catch {
      continue;
    }
  }
  return undefined;
}

const rate =
  (await tryFirst(
    () => apiProvider1.getRate(currency),
    () => apiProvider2.getRate(currency),
    () => cache.getRate(currency)
  )) ?? DEFAULT_RATE;
```

## Project-Specific Patterns

### ToastService.showAndThrowError() Pipeable Operator

All API service methods use `ToastService.showAndThrowError()` as a pipeable RxJS operator for DRY error handling. This operator catches errors, displays a toast notification to the user, and re-throws the error so downstream subscribers can also react:

```typescript
@Injectable({ providedIn: 'root' })
export class TrainVariantApiService {
  private readonly http = inject(HttpClient);
  private readonly toastService = inject(ToastService);

  getAll(): Observable<TrainVariant[]> {
    return this.http.get<TrainVariantTO[]>(`${this.apiUrl}/train-variants`).pipe(
      map((variants) => variants.map(mapToTrainVariant)),
      this.toastService.showAndThrowError('trainVariant.loadAll.error')
    );
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/train-variants/${id}`).pipe(this.toastService.showAndThrowError('trainVariant.delete.error'));
  }
}
```

Key points:

- `showAndThrowError()` is a method on `ToastService` that returns a pipeable operator
- It is placed at the end of the pipe chain in every API service method
- It takes a Transloco i18n key as its argument
- The error is shown to the user via a toast and re-thrown for upstream handling

### Error Message i18n Key Convention

Error toast messages use Transloco keys following the pattern `'{scope}.{operation}.error'`, scoped per data library:

- `trainVariant.loadAll.error` -- error loading all train variants
- `trainVariant.delete.error` -- error deleting a train variant
- `operationalTrainVariant.search.error` -- error searching operational train variants

These keys are defined in the `i18n/` folder of the corresponding data library (e.g., `libs/data/train-planning/src/i18n/nl.json`).

---

## Best Practices

1. **Fail Fast**: Validate input early, fail quickly
2. **Preserve Context**: Include stack traces, metadata, timestamps
3. **Meaningful Messages**: Explain what happened and how to fix it
4. **Log Appropriately**: Error = log, expected failure = don't spam logs
5. **Handle at Right Level**: Catch where you can meaningfully handle
6. **Clean Up Resources**: Use try-finally, `using` declarations (TS 5.2+), or Angular `DestroyRef`
7. **Don't Swallow Errors**: Log or re-throw, don't silently ignore
8. **Type-Safe Errors**: Use typed errors when possible

```typescript
// Good error handling example
async function processOrder(orderId: string): Promise<Order> {
  // Validate input early
  if (!orderId) {
    throw new ValidationError('Order ID is required');
  }

  // Fetch order
  const order = await db.getOrder(orderId);
  if (!order) {
    throw new NotFoundError('Order', orderId);
  }

  // Process payment — wrap external service errors
  let paymentResult: PaymentResult;
  try {
    paymentResult = await paymentService.charge(order.total);
  } catch (error) {
    console.error(`Payment failed for order ${orderId}:`, error);
    throw new ExternalServiceError('Payment processing failed', 'payment_service', { orderId, amount: order.total });
  }

  // Update order
  order.status = 'completed';
  order.paymentId = paymentResult.id;
  await db.save(order);

  return order;
}
```

## Common Pitfalls

- **Catching Too Broadly**: `except Exception` hides bugs
- **Empty Catch Blocks**: Silently swallowing errors
- **Logging and Re-throwing**: Creates duplicate log entries
- **Not Cleaning Up**: Forgetting to close files, connections
- **Poor Error Messages**: "Error occurred" is not helpful
- **Returning Error Codes**: Use exceptions or Result types
- **Ignoring Async Errors**: Unhandled promise rejections

## Related Skills

| Skill                         | When to use together                                                                                                                                                      |
| ----------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **angular**                   | For Angular-specific patterns — `HttpErrorResponse`, interceptors, `httpResource()` error states are covered here; component/service architecture is in the angular skill |
| **typescript-advanced-types** | For type-safe error handling — Result types, discriminated unions, `using` declarations for resource cleanup                                                              |
| **systematic-debugging**      | When debugging reveals error handling gaps or incorrect error propagation                                                                                                 |
| **general-coding**            | For foundational clean architecture patterns that determine where errors should be caught and handled                                                                     |

## Sources & References

Originally based on:

- [wshobson/agents](https://github.com/wshobson/agents) (MIT License) — AI agent skills by Will Hobson

Substantially rewritten for this project: removed Python/Rust/Go sections, converted universal patterns to TypeScript, added Angular-specific error handling (HttpErrorResponse, functional interceptors, signal error states with `resource()`/`httpResource()`, RxJS error operators).
