# User guide

**English** · [Español](../es/guia-de-uso.md) · [Index](README.md) · [Installation](installation.md) · [Quick reference](quick-reference.md)

This guide explains how the JPatterns annotations work and how to use them correctly in your projects. For the
details of each pattern (roles, diagram, complete example), go to its page from the [index](README.md).

**Contents**

1. [Why annotate design patterns?](#why-annotate-design-patterns)
2. [Anatomy of the annotations](#anatomy-of-the-annotations)
3. [Where each annotation can be placed](#where-each-annotation-can-be-placed)
4. [Common attributes](#common-attributes)
5. [Specific attributes](#specific-attributes)
6. [Step by step: annotating a pattern](#step-by-step-annotating-a-pattern)
7. [Rules and best practices](#rules-and-best-practices)
8. [Using JPatterns in a Spring Boot project](#using-jpatterns-in-a-spring-boot-project)
9. [Common compilation errors](#common-compilation-errors)
10. [Reading the annotations with reflection](#reading-the-annotations-with-reflection)
11. [Deprecated annotations](#deprecated-annotations)
12. [Frequently asked questions](#frequently-asked-questions)

---

## Why annotate design patterns?

A design pattern lives in the head of whoever applied it. The class diagram alone is not enough to recognise it:
State and Strategy, Decorator and Proxy, or Bridge and Adapter have almost the same structure, and what
distinguishes them is the **intent**. If that intent is not written down, it is lost:

- your team-mates do not know that `ScoreBonus` must always wrap another `ScoreRule`;
- whoever reviews or grades the code cannot tell whether a class with a list of children is a Composite or just a
  class with a list;
- you yourself, three months later, refactor the class and break the pattern without noticing.

JPatterns makes the intent explicit with ordinary Java annotations:

```java
@CompositePattern.Composite(comment = "A tournament is made of rounds, and rounds are made of matches")
class Tournament implements Competition { ... }
```

The annotations **do not change the behaviour** of the program: there is no code generation and no runtime
processing. They are documentation that the compiler checks (an annotation in the wrong place does not compile),
that the IDE shows (hover over it to read the Javadoc) and that tools can read with reflection.

## Anatomy of the annotations

Each pattern is represented by **one top-level annotation**, the *pattern annotation*, which contains **one nested
annotation per role** of the pattern (the *participants* in GoF terminology):

```text
org.jpatterns.gof.CompositePattern            <- pattern annotation   @CompositePattern
org.jpatterns.gof.CompositePattern.Component  <- role annotation      @CompositePattern.Component
org.jpatterns.gof.CompositePattern.Leaf       <- role annotation      @CompositePattern.Leaf
org.jpatterns.gof.CompositePattern.Composite  <- role annotation      @CompositePattern.Composite
```

- **Role annotations** are the ones you will use most: each class (or method, or field) that plays a role in the
  pattern carries the annotation of that role.
- The **pattern annotation** is used when a class embodies the whole pattern, when the pattern has no roles
  (`@FacadePattern`), or to mark a class that takes part in the pattern without having a role of its own (the
  client that assembles a chain, a registry of prototypes...). Each pattern page explains when to use it.

The annotations are organised in packages according to their source:

| Package | Contents |
|---|---|
| `org.jpatterns.gof` | The 23 patterns of the *Gang of Four* (GoF) book |
| `org.jpatterns.jee` | Business Delegate, Data Access Object (Core J2EE Patterns) and Model-View-Controller |
| `org.jpatterns.plopd` | Null Object (*Pattern Languages of Program Design 3*) |
| `org.jpatterns.core` | The meta-annotation `@DesignPattern` and its enums (you do not use them directly) |
| `org.jpatterns.doc` | Deprecated annotations, kept for compatibility |

### Always use the qualified name `Pattern.Role`

Many role names exist in several patterns: `Component` (Composite and Decorator), `Context` (State, Strategy and
Interpreter), `Client` (Command, Proxy, Null Object), `Subject` (Observer and Proxy), `Product` (Builder and
Factory Method)... and some clash with JDK types (`Iterator`, `Observer`, `Proxy`). So import the **pattern
annotation** and write the role qualified with it:

```java
import org.jpatterns.gof.DecoratorPattern;          // recommended

@DecoratorPattern.Component
interface ScoreRule { ... }
```

```java
import org.jpatterns.gof.DecoratorPattern.Component; // avoid: "@Component" is ambiguous to the reader
                                                    // (and clashes with Spring's @Component!)
@Component
interface ScoreRule { ... }
```

## Where each annotation can be placed

Each annotation declares with `@Target` which kind of declarations it can be placed on; if you put it anywhere
else, **the code does not compile**. Most annotations go on **types** (classes, abstract classes, interfaces,
enums, records). These are the exceptions:

| Annotation | Can be placed on |
|---|---|
| `@AbstractFactoryPattern.FactoryMethod` | methods only |
| `@PrototypePattern.Operation` | methods only |
| `@SingletonPattern.SingletonMethod` | methods only |
| `@TemplateMethodPattern.TemplateMethod` | methods only |
| `@TemplateMethodPattern.PrimitiveOperation` | methods only |
| `@TemplateMethodPattern` | types and methods |
| `@StrategyPattern.StrategyField` | fields only |
| `@ProxyPattern`, `@ProxyPattern.Client` | types, fields and local variables |
| `@NullObjectPattern`, `@NullObjectPattern.Client` | types, fields and local variables |
| `@BusinessDelegatePattern.BusinessDelegate`, `.BusinessService` | types, fields, local variables and parameters |
| `@DataAccessObjectPattern.BusinessObject`, `.Dao`, `.DataSource`, `.ValueObject` | types, fields, local variables and parameters |

The [quick reference](quick-reference.md) lists the targets of every annotation.

Things that **cannot** be annotated: lambda expressions, method references and anonymous classes (Java does not
allow annotations on them), and classes that are not in your source code (JDK, Spring, libraries). In those cases,
annotate the interface they implement and mention them in `participants` or `comment`.

## Common attributes

Every pattern annotation and every role annotation has these two optional attributes:

| Attribute | Type | Default | Meaning |
|---|---|---|---|
| `participants` | `Class[]` | `{}` | Other classes that take part in the same instance of the pattern. |
| `comment` | `String` | `""` | Free text: how or why the pattern (or role) is applied here. |

```java
@CompositePattern.Component(
    participants = {SingleMatch.class, Tournament.class},
    comment = "Common interface so that the ranking treats matches and tournaments alike")
interface Competition { int pointsOf(String player); }
```

- `participants` is **documentation**: the compiler only checks that the classes exist, not that they play any role.
  Use it on the main role (the abstraction) to list the other participants, so that whoever reads that class can
  navigate to the rest of the pattern. There is no need to repeat the links in both directions.
- `comment` is the place for the **why**: which problem the pattern solves here, which variant you chose, which
  trade-off you accepted. A good comment is worth more than the annotation itself.

## Specific attributes

Some annotations have extra attributes to record the variant of the pattern:

| Annotation | Attribute | Values (**default**) |
|---|---|---|
| `@AdapterPattern.Adapter` | `value` | **`OBJECT`**, `CLASS`, `DYNAMIC` |
| `@ChainOfResponsibilityPattern.ConcreteHandler` | `defaultHandler` | `true`, **`false`** |
| `@CommandPattern.Command` | `undoable` | `true`, **`false`** |
| `@ProxyPattern` and `@ProxyPattern.Proxy` | `variation` | **`STATIC_MANUAL`**, `STATIC_GENERATED`, `DYNAMIC` |
| `@ProxyPattern.Proxy` | `type` | **`UNDEFINED`**, `VIRTUAL`, `REMOTE`, `PROTECTION` |
| `@SingletonPattern.Singleton` | `variation` | **`LAZY`**, `EAGER` |
| `@DataAccessObjectPattern.DataSource` | `dataSourceType` | `HIBERNATE`, `SPRING`, `ORACLE`, `DB2`, `MYSQL`, `SQLSERVER`, `SYBASE`, `BERKELEY`, **`UNDEFINED`** |

Since `value` is the attribute of `@AdapterPattern.Adapter`, you can omit its name:
`@AdapterPattern.Adapter(AdapterPattern.Variation.CLASS)`. The values are nested enums, so they are written
qualified: `SingletonPattern.Variation.EAGER`, `ProxyPattern.Type.PROTECTION`...

### The meta-annotation `@DesignPattern`

Each pattern annotation carries the meta-annotation `org.jpatterns.core.DesignPattern`, which describes it:

| Attribute | Meaning | Example (`@CommandPattern`) |
|---|---|---|
| `source` | Book or catalogue (`Source`) | `GoF` |
| `type` | Category (`Type`) | `BEHAVIORAL` |
| `urls` | Links with more information | Wikipedia, refactoring.guru |
| `refactorings` | Related refactorings (`Refactoring`) | `ExtractParameterObject`, `ExtractMethodObject` |
| `related` | Related patterns | `CompositePattern`, `MementoPattern`, `PrototypePattern` |

You never write `@DesignPattern` in your code; it is there so that tools (and you, with
[reflection](#reading-the-annotations-with-reflection)) can know the category of a pattern and its relationships.

## Step by step: annotating a pattern

1. **Identify the pattern and its roles.** Read the pattern page and match each role with your classes. If a role
   does not exist in your design, or one class plays two roles, that is fine; but if you cannot find the essential
   roles, you may not be applying that pattern.
2. **Add the dependency** to your project (see [installation](installation.md)).
3. **Annotate the main abstraction** (the interface or abstract class of the pattern) with its role, listing the
   other participants in `participants` and explaining the decision in `comment`.
4. **Annotate every class that plays a role, one by one.** The annotations are **not inherited**: if
   `ScoreBonus` is `@DecoratorPattern.Decorator`, its subclasses are not automatically `ConcreteDecorator`.
5. **Annotate methods and fields** that have their own role (factory methods, template methods, the strategy
   field...).
6. **Compile and run the tests.** If an annotation is in the wrong place, the compiler tells you.
7. **Review it as a reader**: could someone who does not know your code understand the design by reading the
   annotations and their comments?

Complete example (the **Decorator** pattern in a board game):

```java
import org.jpatterns.gof.DecoratorPattern;

@DecoratorPattern.Component
interface ScoreRule {
  int score(int capturedPieces);
}

@DecoratorPattern.ConcreteComponent
class BaseScore implements ScoreRule {
  public int score(int capturedPieces) { return capturedPieces * 10; }
}

@DecoratorPattern.Decorator(
    participants = ScoreRule.class,
    comment = "Is-a ScoreRule and has-a ScoreRule (the wrapped one)")
abstract class ScoreBonus implements ScoreRule {
  protected final ScoreRule wrapped;
  protected ScoreBonus(ScoreRule wrapped) { this.wrapped = wrapped; }
}

@DecoratorPattern.ConcreteDecorator
class DoubleWeekendBonus extends ScoreBonus {
  DoubleWeekendBonus(ScoreRule wrapped) { super(wrapped); }
  public int score(int captured) { return wrapped.score(captured) * 2; }
}
```

## Rules and best practices

1. **Annotate only patterns you have really applied.** An annotation is a statement about the design; a wrong
   annotation is worse than none, because it misleads.
2. **Annotate your own code**, not the patterns that a framework applies for you (Spring's proxies, JPA's lazy
   loading...). If your design relies on them, say so in a `comment`.
3. **Use the qualified form** `@Pattern.Role` (see [above](#always-use-the-qualified-name-patternrole)).
4. **Annotate every participant explicitly**: the annotations are not inherited.
5. **Several roles, but each annotation once.** A class can play roles in several patterns (it can carry
   `@CompositePattern.Composite` and `@ObserverPattern.ConcreteSubject` at the same time), but it cannot carry the
   same annotation twice (they are not repeatable). If a class is, for example, a `ConcreteDecorator` in two
   different decorator hierarchies, annotate it once and explain it in `comment`.
6. **Write the why in `comment`**, not the what: "Decorator" is already said by the annotation; "bonuses can be
   combined and their order matters" is what the reader needs.
7. **Use `participants` on the main role** so that the instance of the pattern can be navigated from one place.
8. **If your variant does not fit the roles exactly**, annotate the roles that do fit, use the pattern annotation
   for the rest, and explain the variant in `comment`.
9. **Keep the annotations up to date.** When you refactor and the pattern disappears, remove them.
10. Do not use the [deprecated annotations](#deprecated-annotations).

## Using JPatterns in a Spring Boot project

- The JPatterns annotations coexist with Spring's: a class can be `@Service` and `@FacadePattern` at the same time.
  They do not interfere with component scanning or dependency injection.
- **Name clash with `@Component`:** Spring has `org.springframework.stereotype.Component` and JPatterns has
  `CompositePattern.Component` and `DecoratorPattern.Component`. With the qualified form there is no problem.
- **Singleton:** Spring beans are singletons by default (one instance per application context). Do not write the
  GoF Singleton (`getInstance()`) in a Spring application, and do not annotate every bean as
  `@SingletonPattern.Singleton`: the class does not enforce uniqueness, the container does.
- **Strategy:** a very natural pattern in Spring: each `ConcreteStrategy` is a bean, and the context receives
  `List<Strategy>` or `Map<String, Strategy>` by injection.
- **DAO:** Spring Data repositories (`JpaRepository`) are DAOs, entities are the value objects and services are the
  business objects.
- **Spring proxies and reflection:** Spring wraps many beans in proxies (CGLIB subclasses). Because the JPatterns
  annotations are not inherited, `bean.getClass().getAnnotation(...)` on a proxied bean returns `null`. Use
  `AopUtils.getTargetClass(bean)` or Spring's `AnnotationUtils.findAnnotation(type, annotation)`.
- **Lombok:** classes generated by Lombok (`@Builder`) do not exist in your source code and cannot be annotated;
  annotate the product and explain it in `comment`.

## Common compilation errors

The messages below are the ones of the JDK in English; with a JDK in another language they are translated.

| Message | Cause | Solution |
|---|---|---|
| `annotation interface not applicable to this kind of declaration` | The annotation is in a place its `@Target` does not allow, e.g. `@StrategyPattern.StrategyField` on a class or `@SingletonPattern.Singleton` on a method. | Check where it can be placed in the [table](#where-each-annotation-can-be-placed) or in the pattern page. |
| `Leaf is not a repeatable annotation interface` | The same annotation appears twice on the same element. | Leave one and use `comment`. |
| `reference to Iterator is ambiguous` | You imported a role (`import ...IteratorPattern.*`) whose name clashes with a JDK class. | Import the pattern annotation and use `@IteratorPattern.Iterator`. |
| `package CompositePattern does not exist` / `cannot find symbol` | Missing import, or the dependency is not in the project. | Add `import org.jpatterns.gof.CompositePattern;` and check the [installation](installation.md). |
| `cannot find symbol ... variable VIRTUAL` | Using `org.jpatterns.core.Type` where `ProxyPattern.Type` is expected (or similar with `Variation`). | Qualify the nested enum: `ProxyPattern.Type.VIRTUAL`. |
| `[deprecation] ... has been deprecated` (warning) | Use of `@PatternComment`, `@PatternParticipants` or `@TemplateMethodPattern.PrimitiveMethod`. | See [deprecated annotations](#deprecated-annotations). |

## Reading the annotations with reflection

All the annotations have `RetentionPolicy.RUNTIME`, so they can be read while the program runs. This allows, for
example, generating a report of the patterns of your project, or writing a test that checks a design rule.

```java
Class<?> type = Tournament.class;

CompositePattern.Composite role = type.getAnnotation(CompositePattern.Composite.class);
if (role != null) {
  System.out.println(role.comment());        // "A tournament (or a round) is made of other competitions"
}

DesignPattern meta = CompositePattern.class.getAnnotation(DesignPattern.class);
System.out.println(meta.type());             // STRUCTURAL
System.out.println(meta.related().length);   // 5
```

To tell whether an arbitrary annotation belongs to JPatterns: a **pattern annotation** carries `@DesignPattern`,
and a **role annotation** is nested inside a pattern annotation (`annotationType().getEnclosingClass()`).

This repository includes [`PatternReport`](../../src/test/java/org/jpatterns/examples/report/PatternReport.java), a
small class (JDK only) that goes through a directory of compiled classes and lists every pattern annotation of
classes, fields and methods. Copy it into your project and run it on `target/classes`:

```text
org.jpatterns.examples.composite.Competition -> CompositePattern / Component
org.jpatterns.examples.composite.SingleMatch -> CompositePattern / Leaf
org.jpatterns.examples.composite.Tournament -> CompositePattern / Composite  // A tournament (or a round) is made of other competitions
org.jpatterns.examples.strategy.Bot -> StrategyPattern / Context
org.jpatterns.examples.strategy.Bot#strategy -> StrategyPattern / StrategyField  // Can be replaced at runtime
```

## Deprecated annotations

They are kept so that old code still compiles, but you should not use them:

| Deprecated | Use instead |
|---|---|
| `@org.jpatterns.doc.PatternComment("...")` | the `comment` attribute of the pattern or role annotation |
| `@org.jpatterns.doc.PatternParticipants({...})` | the `participants` attribute |
| `@TemplateMethodPattern.PrimitiveMethod` | `@TemplateMethodPattern.PrimitiveOperation` |

## Frequently asked questions

**Do the annotations change how my program works or slow it down?**
No. They are metadata: nothing in the library reads them unless you do it yourself with reflection.

**Does the library need to be present at runtime?**
It must be on the classpath to compile. At runtime the JVM ignores annotations whose classes are missing, but
the usual and simplest thing is to keep the default `compile` scope (it is a tiny jar with no dependencies).

**Can I annotate interfaces, abstract classes, enums and records?**
Yes: all of them are *types*. A record (Java 16+) or an enum can carry, for example, `@StrategyPattern.ConcreteStrategy`.

**Can a class play several roles?**
Yes. It can carry several role annotations, of different patterns or even of the same pattern (for example
`@ObserverPattern.Subject` and `@ObserverPattern.ConcreteSubject` when there is no separate abstract subject).
What it cannot do is carry the same annotation twice.

**The pattern I applied is not in the library (Repository, Dependency Injection, Service Locator, Specification...).**
JPatterns includes the GoF patterns, three enterprise patterns and Null Object. For other patterns, use the Javadoc
of your class. Do not force an annotation of a different pattern.

**How do I annotate a pattern that the JDK or Spring implements for me?**
You do not need to: you have *used* a pattern, not applied it. If your design depends on it, mention it in the
`comment` of your own class (for example, a `@Service` whose `@Transactional` methods rely on Spring's proxies).

**Where is the Javadoc?**
In the IDE: hover over an annotation to read it. The Javadoc of version 0.0.1 is short (mainly the intent of each
pattern); the complete documentation is on this site and in the source code of this repository.

---

JPatterns was created by Michael Hunger and Heinz Kabutz ([jexp/jpatterns](https://github.com/jexp/jpatterns)) and
is distributed under the Apache License 2.0. This fork, with the extended documentation and examples, is maintained
by the teaching staff of *Diseño y Pruebas 1* (Universidad de Sevilla).
