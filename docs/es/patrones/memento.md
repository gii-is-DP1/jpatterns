# Memento (Recuerdo)

**Español** · [English](../../en/patterns/memento.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | De comportamiento |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@MementoPattern` |
| **También conocido como** | Token |

## Intención

> Sin violar la encapsulación, capturar y externalizar el estado interno de un objeto para que más tarde pueda devolverse a dicho estado.
>
> — GoF, pág. 283 (traducción libre)

## En pocas palabras

Un objeto (originador) produce una instantánea de su propio estado (memento) que otro objeto (cuidador) guarda sin poder ver su contenido. Más tarde el originador puede restaurarse a partir de la instantánea.

## Cuándo usarlo

- Hay que guardar una instantánea de (parte de) el estado de un objeto para poder restaurarlo después (deshacer, puntos de control, guardar partida).
- Una interfaz directa para obtener el estado expondría detalles de implementación y rompería la encapsulación.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@MementoPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@MementoPattern.Originator` | Crea mementos de su estado actual y los usa para restaurarse. | clases, interfaces y enums | – |
| `@MementoPattern.Memento` | La interfaz *estrecha* de la instantánea que ve el cuidador (no expone nada, o casi nada). | clases, interfaces y enums | – |
| `@MementoPattern.MementoImpl` **(no existe en 0.0.1)** | La implementación del memento que guarda el estado; solo el originador puede acceder a ella (normalmente una clase anidada privada). **No existe en JPatterns 0.0.1** (la versión de Maven Central): en ella, anota también la implementación con `@MementoPattern.Memento` y explícalo en `comment`, como hace el ejemplo. | clases, interfaces y enums | – |
| `@MementoPattern.Caretaker` | Guarda los mementos (p. ej. una pila de deshacer) pero nunca opera con su contenido ni lo examina. | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@MementoPattern`

`@MementoPattern` puede marcar un cliente que coordina originador y cuidador.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class TicTacToeBoard {
    <<@Originator>>
    +save() BoardSnapshot
    +restore(snapshot)
  }
  class BoardSnapshot { <<@Memento>> }
  class Snapshot {
    <<@Memento>>
    -savedCells char[]
  }
  class UndoStack {
    <<@Caretaker>>
    +push(snapshot)
    +pop() BoardSnapshot
  }
  BoardSnapshot <|.. Snapshot
  TicTacToeBoard ..> Snapshot : creates
  UndoStack o--> "*" BoardSnapshot
```

Diagrama de estructura original (notación del GoF):

![MementoStructure](../../../src/main/java/org/jpatterns/gof/doc-files/MementoStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`MementoExampleTest.java`](../../../src/test/java/org/jpatterns/examples/memento/MementoExampleTest.java).

```java
package org.jpatterns.examples.memento;

import org.jpatterns.gof.MementoPattern;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

import static org.junit.Assert.assertEquals;

@MementoPattern.Memento(comment = "Narrow interface: the caretaker cannot read or change the state")
interface BoardSnapshot {
}

@MementoPattern.Originator
class TicTacToeBoard {
  private char[] cells = "         ".toCharArray();

  void mark(int cell, char symbol) { cells[cell] = symbol; }

  String asText() { return new String(cells); }

  BoardSnapshot save() { return new Snapshot(cells); }

  void restore(BoardSnapshot snapshot) { cells = ((Snapshot) snapshot).copyOfCells(); }

  @MementoPattern.Memento(comment = "Implementation with the wide interface, only accessible to the originator")
  private static final class Snapshot implements BoardSnapshot {
    private final char[] savedCells;

    Snapshot(char[] cells) { savedCells = Arrays.copyOf(cells, cells.length); }

    char[] copyOfCells() { return Arrays.copyOf(savedCells, savedCells.length); }
  }
}

@MementoPattern.Caretaker(comment = "Stores snapshots without looking inside them")
class UndoStack {
  private final Deque<BoardSnapshot> snapshots = new ArrayDeque<BoardSnapshot>();

  void push(BoardSnapshot s) { snapshots.push(s); }
  BoardSnapshot pop() { return snapshots.pop(); }
}

public class MementoExampleTest {
  @Test
  public void theOriginatorCanBeRestoredToAPreviousState() {
    TicTacToeBoard board = new TicTacToeBoard();
    UndoStack undo = new UndoStack();
    board.mark(4, 'X');
    undo.push(board.save());
    board.mark(0, 'O');
    board.restore(undo.pop());
    assertEquals("    X    ", board.asText());
  }
}
```

## En Java y en Spring

- Guardar/cargar partida, deshacer en un editor, puntos de control de un cálculo largo.
- A menudo se usa la serialización (`Serializable`) para producir la instantánea, pero entonces la encapsulación depende de quién pueda deserializarla.

## Errores frecuentes

- Mementos con getters y setters públicos: el cuidador podría modificar el estado y se rompe la encapsulación.
- Guardar referencias a objetos mutables en lugar de copias: la instantánea cambia cuando cambia el originador.

## Patrones relacionados

- [Command (Orden)](command.md) (`@CommandPattern`)
- [Iterator (Iterador)](iterator.md) (`@IteratorPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`MementoPattern.java`](../../../src/main/java/org/jpatterns/gof/MementoPattern.java)
- [Referencia rápida](../referencia-rapida.md#mementopattern)

---

← Anterior: [Mediator (Mediador)](mediator.md) · Siguiente: [Observer (Observador)](observer.md) →
