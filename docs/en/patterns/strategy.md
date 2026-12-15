# Strategy

**English** · [Español](../../es/patrones/strategy.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Behavioral |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@StrategyPattern` |
| **Also known as** | Policy |

## Intent

> Define a family of algorithms, encapsulate each one, and make them interchangeable. Strategy lets the algorithm vary independently from clients that use it.
>
> — GoF, pg 315

## In a nutshell

A family of interchangeable algorithms behind one interface; the context holds a reference to one of them and can switch it at runtime, without `if/else` to choose the algorithm.

## When to use it

- Many related classes differ only in their behaviour.
- You need different variants of an algorithm (difficulty levels, scoring rules, sorting criteria).
- A class defines many behaviours as multiple conditional statements.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@StrategyPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@StrategyPattern.Context` | Uses a strategy through its interface. | classes, interfaces and enums | – |
| `@StrategyPattern.Strategy` | Common interface of the algorithms. | classes, interfaces and enums | – |
| `@StrategyPattern.ConcreteStrategy` | One algorithm. | classes, interfaces and enums | – |
| `@StrategyPattern.StrategyField` | Placed on a FIELD: the attribute of the context that holds the current strategy. It is the only role of this pattern that goes on fields. | fields | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@StrategyPattern` itself

`@StrategyPattern` can mark the class that selects or configures the strategies (for instance a Spring `@Configuration`).

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class Bot {
    <<@Context>>
    -strategy MoveStrategy
    +play(free) int
    +setStrategy(s)
  }
  class MoveStrategy {
    <<@Strategy>>
    +chooseColumn(free) int
  }
  class FirstFreeColumn { <<@ConcreteStrategy>> }
  class CentreFirst { <<@ConcreteStrategy>> }
  Bot o--> MoveStrategy : strategy (StrategyField)
  MoveStrategy <|.. FirstFreeColumn
  MoveStrategy <|.. CentreFirst
```

Original structure diagram (GoF notation):

![StrategyStructure](../../../src/main/java/org/jpatterns/gof/doc-files/StrategyStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`StrategyExampleTest.java`](../../../src/test/java/org/jpatterns/examples/strategy/StrategyExampleTest.java).

```java
package org.jpatterns.examples.strategy;

import org.jpatterns.gof.StrategyPattern;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

@StrategyPattern.Strategy
interface MoveStrategy {
  int chooseColumn(List<Integer> freeColumns);
}

@StrategyPattern.ConcreteStrategy(comment = "Easy bot")
class FirstFreeColumn implements MoveStrategy {
  public int chooseColumn(List<Integer> free) { return free.get(0); }
}

@StrategyPattern.ConcreteStrategy(comment = "Medium bot: prefers the centre of the board")
class CentreFirst implements MoveStrategy {
  public int chooseColumn(List<Integer> free) {
    return free.contains(3) ? 3 : Collections.max(free);
  }
}

@StrategyPattern.Context
class Bot {
  @StrategyPattern.StrategyField(comment = "Can be replaced at runtime")
  private MoveStrategy strategy;

  Bot(MoveStrategy strategy) { this.strategy = strategy; }

  void setStrategy(MoveStrategy strategy) { this.strategy = strategy; }

  int play(List<Integer> freeColumns) { return strategy.chooseColumn(freeColumns); }
}

public class StrategyExampleTest {
  @Test
  public void theContextDelegatesOnItsCurrentStrategy() {
    List<Integer> free = Arrays.asList(0, 3, 5);
    Bot bot = new Bot(new FirstFreeColumn());
    assertEquals(0, bot.play(free));
    bot.setStrategy(new CentreFirst());
    assertEquals(3, bot.play(free));
    // A lambda can also be a concrete strategy (but it cannot be annotated):
    bot.setStrategy(columns -> columns.get(columns.size() - 1));
    assertEquals(5, bot.play(free));
  }
}
```

## In Java and Spring

- `java.util.Comparator` passed to `List.sort(...)` or `Collections.sort(...)`.
- Spring Security `PasswordEncoder` (BCrypt, Argon2... are concrete strategies).
- Spring: inject `List<MoveStrategy>` or `Map<String, MoveStrategy>` to get every implementation registered as a bean.

## Common mistakes

- Lambdas can be concrete strategies but cannot be annotated; annotate the interface and the field.
- Putting `@StrategyPattern.StrategyField` on a class or on a parameter: it only compiles on fields.
- Confusing it with State (see State) or with Template Method (inheritance instead of composition).

## Related patterns

- [Flyweight](flyweight.md) (`@FlyweightPattern`)

## See also

- Source code and Javadoc of the annotations: [`StrategyPattern.java`](../../../src/main/java/org/jpatterns/gof/StrategyPattern.java)
- Original JPatterns tests using this pattern: [`StrategyTest.java`](../../../src/test/java/org/jpatterns/gof/StrategyTest.java)
- [Quick reference](../quick-reference.md#strategypattern)

---

← Previous: [State](state.md) · Next: [Template Method](template-method.md) →
