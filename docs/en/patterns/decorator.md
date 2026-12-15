# Decorator

**English** · [Español](../../es/patrones/decorator.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Structural |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@DecoratorPattern` |
| **Also known as** | Wrapper |

## Intent

> Attach additional responsibilities to an object dynamically. Decorators provide a flexible alternative to subclassing for extending functionality.
>
> — GoF, pg 175

## In a nutshell

A decorator wraps an object that has the same interface and adds behaviour before or after delegating to it. Decorators can be stacked at runtime, avoiding one subclass per combination of features.

## When to use it

- You want to add responsibilities to individual objects dynamically and transparently.
- Responsibilities can be withdrawn or combined in different orders.
- Extension by subclassing is impractical (too many combinations).

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@DecoratorPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@DecoratorPattern.Component` | Interface shared by the decorated objects and the decorators. | classes, interfaces and enums | – |
| `@DecoratorPattern.ConcreteComponent` | The original object to which responsibilities are added. | classes, interfaces and enums | – |
| `@DecoratorPattern.Decorator` | Implements Component and holds a reference to the wrapped Component (usually abstract). | classes, interfaces and enums | – |
| `@DecoratorPattern.ConcreteDecorator` | Adds a specific responsibility. | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@DecoratorPattern` itself

Use the four role annotations; `@DecoratorPattern` can mark the client that composes the chain of decorators.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class ScoreRule {
    <<@Component>>
    +score(captured) int
  }
  class BaseScore { <<@ConcreteComponent>> }
  class ScoreBonus {
    <<@Decorator>>
    #wrapped ScoreRule
  }
  class DoubleWeekendBonus { <<@ConcreteDecorator>> }
  class FirstGameBonus { <<@ConcreteDecorator>> }
  ScoreRule <|.. BaseScore
  ScoreRule <|.. ScoreBonus
  ScoreBonus o--> ScoreRule : wrapped
  ScoreBonus <|-- DoubleWeekendBonus
  ScoreBonus <|-- FirstGameBonus
```

Original structure diagram (GoF notation):

![DecoratorStructure](../../../src/main/java/org/jpatterns/gof/doc-files/DecoratorStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`DecoratorExampleTest.java`](../../../src/test/java/org/jpatterns/examples/decorator/DecoratorExampleTest.java).

```java
package org.jpatterns.examples.decorator;

import org.jpatterns.gof.DecoratorPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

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

@DecoratorPattern.ConcreteDecorator
class FirstGameBonus extends ScoreBonus {
  FirstGameBonus(ScoreRule wrapped) { super(wrapped); }
  public int score(int captured) { return wrapped.score(captured) + 50; }
}

public class DecoratorExampleTest {
  @Test
  public void decoratorsAddResponsibilitiesAtRuntime() {
    ScoreRule rule = new FirstGameBonus(new DoubleWeekendBonus(new BaseScore()));
    assertEquals(3 * 10 * 2 + 50, rule.score(3));
    // The order of the decorators matters:
    ScoreRule other = new DoubleWeekendBonus(new FirstGameBonus(new BaseScore()));
    assertEquals((3 * 10 + 50) * 2, other.score(3));
  }
}
```

## In Java and Spring

- `java.io`: `new BufferedReader(new InputStreamReader(new FileInputStream(f)))` stacks decorators (the buffered one adds buffering).
- `Collections.unmodifiableList(list)` and `Collections.synchronizedList(list)` decorate a list.
- Servlet API / Spring: `HttpServletRequestWrapper` and `ContentCachingRequestWrapper` decorate the request.

## Common mistakes

- A decorator that does not implement the Component interface (the client could not use it in place of the original).
- Confusing it with Proxy: a proxy controls access to the subject (and usually creates or locates it); a decorator adds behaviour and is composed by the client.
- Confusing it with Composite: a decorator has exactly one wrapped component, a composite has many children.

## Related patterns

- [Adapter](adapter.md) (`@AdapterPattern`)
- [Composite](composite.md) (`@CompositePattern`)
- [Strategy](strategy.md) (`@StrategyPattern`)

## See also

- Source code and Javadoc of the annotations: [`DecoratorPattern.java`](../../../src/main/java/org/jpatterns/gof/DecoratorPattern.java)
- Original JPatterns tests using this pattern: [`DecoratorTest.java`](../../../src/test/java/org/jpatterns/gof/DecoratorTest.java)
- [Quick reference](../quick-reference.md#decoratorpattern)

---

← Previous: [Composite](composite.md) · Next: [Facade](facade.md) →
