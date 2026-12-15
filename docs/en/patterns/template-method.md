# Template Method

**English** · [Español](../../es/patrones/template-method.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Behavioral |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@TemplateMethodPattern` |

## Intent

> Define the skeleton of an algorithm in an operation, deferring some steps to subclasses. Template Method lets subclasses redefine certain steps of an algorithm without changing the algorithm's structure.
>
> — GoF, pg 325

## In a nutshell

A superclass method fixes the skeleton of an algorithm and calls abstract (or overridable) steps; subclasses implement those steps without changing the overall structure.

## When to use it

- Implement the invariant parts of an algorithm once and let subclasses implement the parts that vary.
- Factor common behaviour of several subclasses to avoid code duplication.
- Control the extension points of subclasses (*hooks*).

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@TemplateMethodPattern` | The pattern as a whole (see below) | classes, interfaces and enums; methods | – |
| `@TemplateMethodPattern.AbstractClass` | Defines the template method and declares the primitive operations. | classes, interfaces and enums | – |
| `@TemplateMethodPattern.ConcreteClass` | Implements the primitive operations. | classes, interfaces and enums | – |
| `@TemplateMethodPattern.TemplateMethod` | Placed on a METHOD: the method with the skeleton of the algorithm (ideally `final`). | methods | – |
| `@TemplateMethodPattern.PrimitiveOperation` | Placed on a METHOD: each step that subclasses implement or may override (abstract operations and hooks). | methods | – |
| `@TemplateMethodPattern.PrimitiveMethod` | **Deprecated** (misnamed): use `PrimitiveOperation`. | methods | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@TemplateMethodPattern` itself

Unlike most pattern annotations, `@TemplateMethodPattern` can also be put on a **method**.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class TurnBasedGame {
    <<@AbstractClass>>
    +play(players) String
    #setUp(players)*
    #playTurn(player)*
    #isOver()* boolean
    #winner() String
  }
  class CountToTen { <<@ConcreteClass>> }
  TurnBasedGame <|-- CountToTen
```

Original structure diagram (GoF notation):

![TemplateMethodStructure](../../../src/main/java/org/jpatterns/gof/doc-files/TemplateMethodStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`TemplateMethodExampleTest.java`](../../../src/test/java/org/jpatterns/examples/templatemethod/TemplateMethodExampleTest.java).

```java
package org.jpatterns.examples.templatemethod;

import org.jpatterns.gof.TemplateMethodPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

@TemplateMethodPattern.AbstractClass
abstract class TurnBasedGame {
  final List<String> log = new ArrayList<String>();

  @TemplateMethodPattern.TemplateMethod(comment = "Fixed skeleton; final so subclasses cannot change it")
  public final String play(String... players) {
    setUp(players);
    int turn = 0;
    while (!isOver()) {
      playTurn(players[turn % players.length]);
      turn++;
    }
    return winner();
  }

  @TemplateMethodPattern.PrimitiveOperation
  protected abstract void setUp(String[] players);

  @TemplateMethodPattern.PrimitiveOperation
  protected abstract void playTurn(String player);

  @TemplateMethodPattern.PrimitiveOperation
  protected abstract boolean isOver();

  @TemplateMethodPattern.PrimitiveOperation(comment = "Hook: has a default implementation")
  protected String winner() { return "draw"; }
}

@TemplateMethodPattern.ConcreteClass
class CountToTen extends TurnBasedGame {
  private int counter;
  private String last;

  @TemplateMethodPattern.PrimitiveOperation
  protected void setUp(String[] players) { counter = 0; }

  @TemplateMethodPattern.PrimitiveOperation
  protected void playTurn(String player) {
    counter++;
    last = player;
    log.add(player + " says " + counter);
  }

  @TemplateMethodPattern.PrimitiveOperation
  protected boolean isOver() { return counter == 10; }

  @TemplateMethodPattern.PrimitiveOperation
  protected String winner() { return last; }
}

public class TemplateMethodExampleTest {
  @Test
  public void theSkeletonCallsTheSubclassSteps() {
    CountToTen game = new CountToTen();
    assertEquals("luis", game.play("ana", "luis"));
    assertEquals(10, game.log.size());
  }
}
```

## In Java and Spring

- `java.io.InputStream.read(byte[], int, int)` calls the abstract `read()`; `java.util.AbstractList` implements most of `List` on top of `get` and `size`.
- Spring: `OncePerRequestFilter.doFilter(...)` is final and calls your `doFilterInternal(...)` (typical in JWT authentication filters).
- JUnit 4 lifecycle (`@Before`, test, `@After`) and Spring's `JdbcTemplate` (callback variant).

## Common mistakes

- Not declaring the template method `final`: a subclass could change the skeleton.
- Using the deprecated `@TemplateMethodPattern.PrimitiveMethod`.
- Confusing it with Strategy: Template Method varies steps through inheritance (compile time); Strategy varies the whole algorithm through composition (runtime).

## Related patterns

- [Factory Method](factory-method.md) (`@FactoryMethodPattern`)
- [Strategy](strategy.md) (`@StrategyPattern`)

## See also

- Source code and Javadoc of the annotations: [`TemplateMethodPattern.java`](../../../src/main/java/org/jpatterns/gof/TemplateMethodPattern.java)
- Original JPatterns tests using this pattern: [`TemplateMethodTest.java`](../../../src/test/java/org/jpatterns/gof/TemplateMethodTest.java)
- [Quick reference](../quick-reference.md#templatemethodpattern)

---

← Previous: [Strategy](strategy.md) · Next: [Visitor](visitor.md) →
