---
name: archunit-enforcement
description: Use when writing or reviewing ArchUnit tests to enforce architectural rules as executable fitness functions. Triggers on ArchUnit, architectural tests, dependency rules, layer enforcement, package dependency checks, naming convention enforcement, annotation checks, cycle detection, and any discussion about automated architecture validation in Java projects.
tags: [architecture, testing, enforcement]
categories: [architecture, testing]
---

# ArchUnit Enforcement

## Core Principle

Architecture rules that exist only in documentation get violated. ArchUnit makes them executable tests that run in CI. If the rule compiles and passes, the architecture holds.

## What is ArchUnit?

ArchUnit is a Java library for checking the architecture of Java code using unit tests. It verifies package dependencies, class relationships, naming conventions, annotation usage, and more -- all as regular JUnit tests.

```java
// This IS your architecture documentation -- and it's executable
@AnalyzeClasses(packages = "com.company.product")
class ArchitectureTest {

    @ArchTest
    static final ArchRule domain_must_not_depend_on_spring =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("org.springframework..");
}
```

## Setup

### Maven

```xml
<dependency>
    <groupId>com.tngtech.archunit</groupId>
    <artifactId>archunit-junit5</artifactId>
    <version>${archunit.version}</version>
    <scope>test</scope>
</dependency>
```

### Gradle

```groovy
testImplementation "com.tngtech.archunit:archunit-junit5:${archunitVersion}"
```

## Core Rule Patterns

### 1. Hexagonal Architecture Layer Dependencies

```java
@AnalyzeClasses(packages = "com.company.product")
class HexagonalArchitectureTest {

    // Domain depends on nothing
    @ArchTest
    static final ArchRule domain_must_not_depend_on_application =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("..application..");

    @ArchTest
    static final ArchRule domain_must_not_depend_on_adapter =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("..adapter..");

    // Application depends on domain only (not on adapters)
    @ArchTest
    static final ArchRule application_must_not_depend_on_adapters =
        noClasses().that().resideInAPackage("..application..")
            .should().dependOnClassesThat()
            .resideInAPackage("..adapter..");

    // Adapters must not depend on each other
    @ArchTest
    static final ArchRule web_adapter_must_not_depend_on_persistence =
        noClasses().that().resideInAPackage("..adapter.in..")
            .should().dependOnClassesThat()
            .resideInAPackage("..adapter.out..");

    @ArchTest
    static final ArchRule persistence_adapter_must_not_depend_on_web =
        noClasses().that().resideInAPackage("..adapter.out..")
            .should().dependOnClassesThat()
            .resideInAPackage("..adapter.in..");
}
```

### 2. No Framework Annotations in Domain

```java
@AnalyzeClasses(packages = "com.company.product")
class DomainPurityTest {

    @ArchTest
    static final ArchRule domain_must_not_use_spring_annotations =
        noClasses().that().resideInAPackage("..domain..")
            .should().beAnnotatedWith(
                resideInAPackage("org.springframework.."))
            .orShould().beMetaAnnotatedWith(
                resideInAPackage("org.springframework.."));

    @ArchTest
    static final ArchRule domain_must_not_use_jpa_annotations =
        noClasses().that().resideInAPackage("..domain..")
            .should().beAnnotatedWith(
                resideInAPackage("jakarta.persistence.."));

    @ArchTest
    static final ArchRule domain_must_not_use_jackson_annotations =
        noClasses().that().resideInAPackage("..domain..")
            .should().beAnnotatedWith(
                resideInAPackage("com.fasterxml.jackson.."));

    @ArchTest
    static final ArchRule domain_must_not_depend_on_spring =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("org.springframework..");

    @ArchTest
    static final ArchRule domain_must_not_depend_on_jpa =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("jakarta.persistence..");
}
```

### 3. Naming Conventions

```java
@AnalyzeClasses(packages = "com.company.product")
class NamingConventionTest {

    @ArchTest
    static final ArchRule controllers_should_be_suffixed =
        classes().that().resideInAPackage("..adapter.in.web..")
            .and().areAnnotatedWith(RestController.class)
            .should().haveSimpleNameEndingWith("Controller");

    @ArchTest
    static final ArchRule use_case_implementations_should_be_suffixed =
        classes().that().resideInAPackage("..application.service..")
            .should().haveSimpleNameEndingWith("Processor");

    @ArchTest
    static final ArchRule jpa_entities_should_be_suffixed =
        classes().that().resideInAPackage("..adapter.out.persistence..")
            .and().areAnnotatedWith(Entity.class)
            .should().haveSimpleNameEndingWith("JpaEntity");

    @ArchTest
    static final ArchRule output_ports_should_follow_naming =
        classes().that().resideInAPackage("..application.port.out..")
            .should().haveSimpleNameEndingWith("Repository")
            .orShould().haveSimpleNameEndingWith("Port")
            .orShould().haveSimpleNameEndingWith("Gateway");
}
```

**Project rule:** In this project, REST controllers use `ApiController` suffix (e.g., `DraftMacroTimetableApiController`), not just `Controller`.

### 4. Cycle Detection

```java
@AnalyzeClasses(packages = "com.company.product")
class NoCyclesTest {

    @ArchTest
    static final ArchRule no_package_cycles =
        slices().matching("com.company.product.(*)..")
            .should().beFreeOfCycles();

    @ArchTest
    static final ArchRule no_feature_cycles =
        slices().matching("com.company.product.(*)..")
            .should().notDependOnEachOther();
}
```

### 5. Interface Rules for Ports

```java
@AnalyzeClasses(packages = "com.company.product")
class PortInterfaceTest {

    @ArchTest
    static final ArchRule input_ports_should_be_interfaces =
        classes().that().resideInAPackage("..application.port.in..")
            .should().beInterfaces();

    @ArchTest
    static final ArchRule output_ports_should_be_interfaces =
        classes().that().resideInAPackage("..application.port.out..")
            .should().beInterfaces();
}
```

### 6. Use Case Implementation Rules

```java
@AnalyzeClasses(packages = "com.company.product")
class UseCaseImplementationTest {

    @ArchTest
    static final ArchRule use_cases_should_not_be_spring_components =
        noClasses().that().resideInAPackage("..application.service..")
            .should().beAnnotatedWith(Service.class)
            .orShould().beAnnotatedWith(Component.class);

    @ArchTest
    static final ArchRule use_cases_should_implement_input_port =
        classes().that().resideInAPackage("..application.service..")
            .should().implement(
                resideInAPackage("..application.port.in.."));
}
```

## Test Organization

Keep ArchUnit tests in a dedicated package or test class:

```
src/test/java/
├── com/company/product/
│   ├── architecture/
│   │   ├── HexagonalArchitectureTest.java
│   │   ├── DomainPurityTest.java
│   │   ├── NamingConventionTest.java
│   │   └── NoCyclesTest.java
│   ├── order/
│   │   └── application/
│   │       └── PlaceOrderProcessorTest.java
```

## @AnalyzeClasses Configuration

```java
// Analyze entire application
@AnalyzeClasses(packages = "com.company.product")

// Analyze with specific import options (exclude tests, JARs)
@AnalyzeClasses(
    packages = "com.company.product",
    importOptions = {
        ImportOption.DoNotIncludeTests.class,
        ImportOption.DoNotIncludeJars.class
    }
)
```

## Handling Violations During Migration

When adopting ArchUnit on existing code, use `because()` to document exceptions:

```java
@ArchTest
static final ArchRule domain_must_not_depend_on_spring =
    noClasses().that().resideInAPackage("..domain..")
        .should().dependOnClassesThat()
        .resideInAPackage("org.springframework..")
        .because("Domain must be framework-independent. "
            + "See ADR-001 for migration plan.");
```

For temporary exceptions during migration, use a `FreezingArchRule`:

```java
@ArchTest
static final ArchRule domain_purity =
    FreezingArchRule.freeze(
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("org.springframework.."));
```

This records current violations and only fails on NEW violations. Existing violations are frozen and tracked for later cleanup.

## Custom Rules

For project-specific constraints, write custom predicates:

```java
@ArchTest
static final ArchRule aggregate_roots_must_have_id =
    classes().that().resideInAPackage("..domain..")
        .and().haveSimpleNameNotEndingWith("Id")
        .and().haveSimpleNameNotEndingWith("Status")
        .and().areNotEnums()
        .and().areNotRecords()
        .should(haveFieldOfType("..Id"));

private static ArchCondition<JavaClass> haveFieldOfType(String typePackage) {
    return new ArchCondition<>("have an ID field") {
        @Override
        public void check(JavaClass item, ConditionEvents events) {
            boolean hasId = item.getFields().stream()
                .anyMatch(f -> f.getRawType().getName().endsWith("Id"));
            if (!hasId) {
                events.add(SimpleConditionEvent.violated(item,
                    item.getName() + " has no Id field"));
            }
        }
    };
}
```

## Relationship to Other Skills

- **java-hexagonal-architecture**: This skill enforces the rules defined there. Every architectural constraint (domain purity, dependency direction, adapter isolation) should have a corresponding ArchUnit test.
- **spring-boot-api-design**: The naming convention rules (controllers suffixed with `Controller`, JPA entities with `JpaEntity`) align with the API design skill's conventions.

## Rules Checklist

| Rule | Purpose | Priority |
|------|---------|----------|
| Domain not depend on Spring | Domain purity | Critical |
| Domain not depend on JPA | Domain purity | Critical |
| Domain not depend on adapters | Dependency direction | Critical |
| Application not depend on adapters | Dependency direction | Critical |
| Adapters not depend on each other | Adapter isolation | High |
| No package cycles | Clean dependencies | High |
| Ports are interfaces | Contract clarity | Medium |
| Naming conventions | Consistency | Medium |
| No @Service on use cases | Explicit wiring | Medium |
