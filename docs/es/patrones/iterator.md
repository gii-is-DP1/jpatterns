# Iterator (Iterador)

**Español** · [English](../../en/patterns/iterator.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | De comportamiento |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@IteratorPattern` |
| **También conocido como** | Cursor |

## Intención

> Proporcionar una forma de acceder secuencialmente a los elementos de un objeto agregado sin exponer su representación interna.
>
> — GoF, pág. 257 (traducción libre)

## En pocas palabras

Un objeto iterador sabe cómo recorrer una colección y lleva la cuenta de la posición actual, de modo que los clientes recorren los elementos sin saber cómo está implementada la colección.

## Cuándo usarlo

- Acceder al contenido de un agregado sin exponer su representación interna.
- Permitir varios recorridos simultáneos o distintos del mismo agregado.
- Ofrecer una interfaz uniforme para recorrer estructuras distintas (iteración polimórfica).

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@IteratorPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@IteratorPattern.Aggregate` | Interfaz que declara la operación para crear un iterador (en Java normalmente extiende `Iterable`). | clases, interfaces y enums | – |
| `@IteratorPattern.ConcreteAggregate` | Colección que devuelve el iterador concreto adecuado. | clases, interfaces y enums | – |
| `@IteratorPattern.Iterator` | Interfaz para recorrer los elementos (en Java, `java.util.Iterator`, que no puedes anotar: anota tu propia subinterfaz si la tienes). | clases, interfaces y enums | – |
| `@IteratorPattern.ConcreteIterator` | Implementa el recorrido y guarda la posición actual. | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@IteratorPattern`

`@IteratorPattern` puede marcar un cliente o una clase que guarda y recorre los datos a la vez cuando los roles no están separados.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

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

Diagrama de estructura original (notación del GoF):

![IteratorStructure](../../../src/main/java/org/jpatterns/gof/doc-files/IteratorStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`IteratorExampleTest.java`](../../../src/test/java/org/jpatterns/examples/iterator/IteratorExampleTest.java).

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

## En Java y en Spring

- `java.util.Iterator`/`Iterable` y el bucle for-each; `Spliterator` para los streams.
- Spring Data: `Page` y `Slice` son `Iterable`; el `ResultSet` de JDBC es un cursor.

## Errores frecuentes

- Anotar una clase que solo usa una `List` y su iterador estándar: el patrón no lo has aplicado tú, sino el JDK.
- Modificar la colección mientras se recorre (`ConcurrentModificationException`).

## Patrones relacionados

- [Composite (Compuesto)](composite.md) (`@CompositePattern`)
- [Factory Method (Método fábrica)](factory-method.md) (`@FactoryMethodPattern`)
- [Memento (Recuerdo)](memento.md) (`@MementoPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`IteratorPattern.java`](../../../src/main/java/org/jpatterns/gof/IteratorPattern.java)
- [Referencia rápida](../referencia-rapida.md#iteratorpattern)

---

← Anterior: [Interpreter (Intérprete)](interpreter.md) · Siguiente: [Mediator (Mediador)](mediator.md) →
