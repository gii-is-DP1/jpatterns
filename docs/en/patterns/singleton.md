# Singleton

**English** · [Español](../../es/patrones/singleton.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Creational |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@SingletonPattern` |

## Intent

> Ensure a class only has one instance, and provide a global point of access to it.
>
> — GoF, pg 127

## In a nutshell

The class itself guarantees that only one instance exists (private constructor) and offers a global access point to it (a static method or field).

## When to use it

- There must be exactly one instance of a class and it must be accessible from a well-known access point.
- The single instance should be extensible by subclassing without changing the clients (rare in practice).

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@SingletonPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@SingletonPattern.Singleton` | The class with a single instance. Attribute `variation` tells whether the instance is created eagerly or lazily. | classes, interfaces and enums | `variation` (`SingletonPattern.Variation`) |
| `@SingletonPattern.SingletonMethod` | Placed on a METHOD: the static access method (`getInstance()`). | methods | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@SingletonPattern` itself

Prefer `@SingletonPattern.Singleton`, which records the variation; `@SingletonPattern` adds nothing here.

### Specific attributes

- **`variation`** in `@SingletonPattern.Singleton` — `SingletonPattern.Variation`, default `SingletonPattern.Variation.LAZY`. `EAGER`: the instance is created when the class is initialised (static final field). `LAZY` (default): it is created on the first call to the access method.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  class GameIdGenerator {
    <<@Singleton EAGER>>
    -INSTANCE$ GameIdGenerator
    -GameIdGenerator()
    +getInstance()$ GameIdGenerator
    +nextId() long
  }
  class RulesCatalog {
    <<@Singleton LAZY>>
    -RulesCatalog()
    +getInstance()$ RulesCatalog
  }
```

Original structure diagram (GoF notation):

![SingletonStructure](../../../src/main/java/org/jpatterns/gof/doc-files/SingletonStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`SingletonExampleTest.java`](../../../src/test/java/org/jpatterns/examples/singleton/SingletonExampleTest.java).

```java
package org.jpatterns.examples.singleton;

import org.jpatterns.gof.SingletonPattern;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@SingletonPattern.Singleton(variation = SingletonPattern.Variation.EAGER)
final class GameIdGenerator {
  private static final GameIdGenerator INSTANCE = new GameIdGenerator();
  private final AtomicLong next = new AtomicLong(1);

  private GameIdGenerator() { }

  @SingletonPattern.SingletonMethod
  static GameIdGenerator getInstance() { return INSTANCE; }

  long nextId() { return next.getAndIncrement(); }
}

@SingletonPattern.Singleton(
    variation = SingletonPattern.Variation.LAZY,
    comment = "Initialization-on-demand holder idiom: lazy and thread-safe")
final class RulesCatalog {
  private RulesCatalog() { }

  private static class Holder {
    static final RulesCatalog INSTANCE = new RulesCatalog();
  }

  @SingletonPattern.SingletonMethod
  static RulesCatalog getInstance() { return Holder.INSTANCE; }
}

public class SingletonExampleTest {
  @Test
  public void thereIsOnlyOneInstance() {
    assertSame(GameIdGenerator.getInstance(), GameIdGenerator.getInstance());
    assertSame(RulesCatalog.getInstance(), RulesCatalog.getInstance());
    long first = GameIdGenerator.getInstance().nextId();
    assertTrue(GameIdGenerator.getInstance().nextId() > first);
  }
}
```

## In Java and Spring

- JDK: `Runtime.getRuntime()`, `Desktop.getDesktop()`.
- An `enum` with a single constant is the simplest thread-safe singleton (Effective Java, item 3).
- Spring: beans are *singleton-scoped by default* (one instance per application context). Do NOT write `getInstance()` in a Spring application: let the container manage the single instance and inject it.

## Common mistakes

- Lazy initialisation without synchronisation (`if (instance == null) instance = new ...`) is not thread-safe; use the holder idiom or an enum.
- Marking every Spring `@Service` as `@SingletonPattern.Singleton`: the class does not enforce uniqueness, the container does. If you want to record it, use `comment`.
- Singletons are global state: they make testing harder.

## Related patterns

- [Abstract Factory](abstract-factory.md) (`@AbstractFactoryPattern`)
- [Builder](builder.md) (`@BuilderPattern`)
- [Prototype](prototype.md) (`@PrototypePattern`)

## See also

- Source code and Javadoc of the annotations: [`SingletonPattern.java`](../../../src/main/java/org/jpatterns/gof/SingletonPattern.java)
- Original JPatterns tests using this pattern: [`SingletonTest.java`](../../../src/test/java/org/jpatterns/gof/SingletonTest.java), [`SingletonEagerTest.java`](../../../src/test/java/org/jpatterns/gof/SingletonEagerTest.java), [`SingletonLazyTest.java`](../../../src/test/java/org/jpatterns/gof/SingletonLazyTest.java)
- [Quick reference](../quick-reference.md#singletonpattern)

---

← Previous: [Prototype](prototype.md) · Next: [Adapter](adapter.md) →
