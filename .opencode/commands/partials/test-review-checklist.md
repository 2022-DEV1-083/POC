# Test Review Checklist

This is a shared checklist used by all test-review commands. It contains reusable testing checks that can be applied across different review contexts (full review, commit review, staged changes review).

## Test Coverage

- **Use cases (Processors)**: Does each `CommandProcessor` class in `application/adapters/incoming/` have a corresponding `*ProcessorTest` extending `AbstractProcessorTest`? **Flag any Processor without a test as Critical.** The Processor is the mandatory entry point for sociable testing of use-case logic.
- **Adapters**: Does each adapter (in/web, out/persistence, etc.) have a corresponding narrow integration test?
- **ArchUnit**: Are ArchUnit fitness functions present for architecture rules (dependency direction, domain purity, naming conventions)?

## Test Quality

- **Assertions**: Are tests asserting on outcomes (not mock interactions like `verify()`)?
- **Boundary values**: Are boundary values tested (e.g., `age >= 18` tested with both 17 and 18)?
- **Both branches**: Are both branches of conditionals tested (happy path and error path)?
- **Side effects**: Are side effects verified via in-memory adapter state (e.g., checking repository state after operation)?
- **Test names**: Do test names describe behavior (not implementation)?
- **@DisplayName**: Are `@DisplayName` annotations used at class level (unit of work/use case) and method level (scenario + expectation)?

## TDD Adherence

- **Test-first**: Is there evidence that tests were written before production code?
- **Test accompaniment**: Does every production code change have a corresponding test change?
- **Red-Green-Refactor**: Is there evidence of the TDD cycle (test fails first, then passes)?

## Mutation Testing

- **Mutation coverage**: Has mutation testing been run? Check for Pitest reports or mutation test results.
- **Mutation score**: If mutation tests exist, what is the mutation score? (Target: 80%+)
- **Surviving mutants**: Are there surviving mutants that indicate weak tests?
- **Mutation-resistant tests**: Do tests kill common mutants (boundary values, return values, side effects)?
- **Test strength**: Are tests written in a way that would survive mutation testing?

## Test Structure & Organization

- **In-memory adapters**: Are output ports replaced with in-memory implementations (not mocks) in sociable tests?
- **Mock usage**: Are mocks only used at architectural boundaries (repositories, HTTP clients, message publishers)?
- **Test isolation**: Is there shared mutable test state? (Should be fresh setup in `@BeforeEach`)
- **Test fixtures**: Are builder patterns used for complex domain objects?
- **AAA pattern**: Do tests follow Arrange-Act-Assert structure?
- **Spring context**: Are sociable unit tests avoiding `@SpringBootTest` and using plain JUnit 5?

## Test File Organization

- **Naming**: Do test files follow naming conventions (`*Test.java` for unit tests, `*IntegrationTest.java` for integration tests)?
- **Location**: Are tests in `src/test/java/` matching `src/main/java/` structure?
