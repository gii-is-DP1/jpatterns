# Iterator

**English** · [Español](../../es/patrones/iterator.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Behavioral |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@IteratorPattern` |
| **Also known as** | Cursor |

## Intent

> Provide a way to access the elements of an aggregate object sequentially without exposing its underlying representation.
>
> — GoF, pg 257

## In a nutshell

An iterator object knows how to traverse a collection and keeps track of the current position, so clients can go over the elements without knowing how the collection is implemented.

## When to use it

- Access the contents of an aggregate without exposing its internal representation.
- Support several simultaneous or different traversals of the same aggregate.
- Provide a uniform interface to traverse different structures (polymorphic iteration).

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@IteratorPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@IteratorPattern.Aggregate` | Interface that declares the operation to create an iterator (in Java, usually extends `Iterable`). | classes, interfaces and enums | – |
| `@IteratorPattern.ConcreteAggregate` | Collection that returns the appropriate concrete iterator. | classes, interfaces and enums | – |
| `@IteratorPattern.Iterator` | Interface to traverse the elements (in Java, `java.util.Iterator`, which you cannot annotate: annotate your own sub-interface if you have one). | classes, interfaces and enums | – |
| `@IteratorPattern.ConcreteIterator` | Implements the traversal and keeps the current position. | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@IteratorPattern` itself

`@IteratorPattern` can mark a client or a class that both stores and traverses data when roles are not separate.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class TurnOrder {
    <<@Aggregate>>
    +iterator() TurnIterator
  }
  class Table { <<@ConcreteAggregate>> }
  class TurnIterator {
    <<@Iterator>>
    +hasNext() boolean
    +next() String
    +lap() int
  }
  class ClockwiseIterator { <<@ConcreteIterator>> }
  TurnOrder <|.. Table
  TurnIterator <|.. ClockwiseIterator
  Table ..> ClockwiseIterator : creates
```

Original structure diagram (GoF notation):

![IteratorStructure](../../../src/main/java/org/jpatterns/gof/doc-files/IteratorStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`IteratorExampleTest.java`](../../../src/test/java/org/jpatterns/examples/iterator/IteratorExampleTest.java).

```java
package org.jpatterns.examples.iterator;

import org.jpatterns.gof.IteratorPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.Assert.assertEquals;

@IteratorPattern.Aggregate(comment = "Extends Iterable so it works with the for-each loop")
interface TurnOrder extends Iterable<String> {
  TurnIterator iterator();
}

@IteratorPattern.Iterator(comment = "Our own iterator type, compatible with java.util.Iterator")
interface TurnIterator extends Iterator<String> {
  int lap(); // extra operation not offered by java.util.Iterator
}

@IteratorPattern.ConcreteAggregate(participants = ClockwiseIterator.class)
class Table implements TurnOrder {
  private final String[] seats; // internal representation stays hidden

  Table(String... seats) { this.seats = seats; }

  public TurnIterator iterator() { return new ClockwiseIterator(seats, 2); }
}

@IteratorPattern.ConcreteIterator(comment = "Visits every seat clockwise, a fixed number of laps")
class ClockwiseIterator implements TurnIterator {
  private final String[] seats;
  private final int laps;
  private int position;

  ClockwiseIterator(String[] seats, int laps) {
    this.seats = seats;
    this.laps = laps;
  }

  public boolean hasNext() { return position < seats.length * laps; }

  public String next() {
    if (!hasNext()) {
      throw new NoSuchElementException();
    }
    return seats[position++ % seats.length];
  }

  public int lap() { return position / seats.length; }

  public void remove() { throw new UnsupportedOperationException(); }
}

public class IteratorExampleTest {
  @Test
  public void clientsTraverseWithoutKnowingTheRepresentation() {
    List<String> turns = new ArrayList<String>();
    for (String player : new Table("ana", "luis", "eva")) {
      turns.add(player);
    }
    assertEquals(Arrays.asList("ana", "luis", "eva", "ana", "luis", "eva"), turns);
  }
}
```

## In Java and Spring

- `java.util.Iterator`/`Iterable` and the for-each loop; `Spliterator` for streams.
- Spring Data: `Page` and `Slice` are `Iterable`; JDBC `ResultSet` is a cursor.

## Common mistakes

- Annotating a class that only uses a `List` and its standard iterator: you did not apply the pattern, the JDK did.
- Modifying the collection while iterating (`ConcurrentModificationException`).

## Related patterns

- [Composite](composite.md) (`@CompositePattern`)
- [Factory Method](factory-method.md) (`@FactoryMethodPattern`)
- [Memento](memento.md) (`@MementoPattern`)

## See also

- Source code and Javadoc of the annotations: [`IteratorPattern.java`](../../../src/main/java/org/jpatterns/gof/IteratorPattern.java)
- [Quick reference](../quick-reference.md#iteratorpattern)

---

← Previous: [Interpreter](interpreter.md) · Next: [Mediator](mediator.md) →
