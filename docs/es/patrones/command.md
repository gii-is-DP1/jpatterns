# Command (Orden)

**Español** · [English](../../en/patterns/command.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | De comportamiento |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@CommandPattern` |
| **También conocido como** | Action, Transaction |

## Intención

> Encapsular una petición en un objeto, permitiendo parametrizar a los clientes con distintas peticiones, encolarlas o registrarlas, y dar soporte a operaciones que se pueden deshacer.
>
> — GoF, pág. 233 (traducción libre)

## En pocas palabras

Una petición se convierte en un objeto con un método `execute()`. Al ser un objeto, se puede guardar, encolar, registrar, enviar a otro sitio y, si sabe cómo, deshacer.

## Cuándo usarlo

- Parametrizar objetos con la acción a realizar (botones, opciones de menú, tareas programadas).
- Especificar, encolar y ejecutar peticiones en momentos distintos.
- Dar soporte a deshacer/rehacer, o registrar los cambios para poder reaplicarlos.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@CommandPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@CommandPattern.Command` | Interfaz con la operación de ejecución. Pon `undoable = true` cuando las órdenes se pueden deshacer. | clases, interfaces y enums | `undoable` (`boolean`) |
| `@CommandPattern.ConcreteCommand` | Une un receptor con una acción; guarda lo necesario para deshacerla. | clases, interfaces y enums | – |
| `@CommandPattern.Invoker` | Pide a la orden que ejecute la petición (botón, planificador, gestor del historial). | clases, interfaces y enums | – |
| `@CommandPattern.Receiver` | Sabe cómo realizar realmente el trabajo. | clases, interfaces y enums | – |
| `@CommandPattern.Client` | Crea las órdenes concretas y les asigna sus receptores. | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@CommandPattern`

Usa las anotaciones de rol; la anotación del patrón incluye metadatos sobre refactorizaciones relacionadas (*Extract Method Object*, *Extract Parameter Object*).

### Atributos específicos

- **`undoable`** en `@CommandPattern.Command` — `boolean`, por defecto `false`. `true` si las órdenes de esta jerarquía se pueden deshacer. Por defecto `false`.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class GameCommand {
    <<@Command undoable>>
    +execute()
    +undo()
  }
  class MovePieceCommand { <<@ConcreteCommand>> }
  class Board { <<@Receiver>> }
  class TurnManager {
    <<@Invoker>>
    -history Deque~GameCommand~
    +play(command)
    +undoLast()
  }
  class MatchSession { <<@Client>> }
  GameCommand <|.. MovePieceCommand
  MovePieceCommand --> Board : receiver
  TurnManager o--> GameCommand
  MatchSession ..> MovePieceCommand : creates
```

Diagrama de estructura original (notación del GoF):

![CommandStructure](../../../src/main/java/org/jpatterns/gof/doc-files/CommandStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`CommandExampleTest.java`](../../../src/test/java/org/jpatterns/examples/command/CommandExampleTest.java).

```java
package org.jpatterns.examples.command;

import org.jpatterns.gof.CommandPattern;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.Assert.assertEquals;

@CommandPattern.Command(undoable = true)
interface GameCommand {
  void execute();
  void undo();
}

@CommandPattern.Receiver(comment = "Knows how to actually perform the operations")
class Board {
  private final String[][] cells = new String[8][8];

  void put(String piece, int r, int c) { cells[r][c] = piece; }
  String remove(int r, int c) { String p = cells[r][c]; cells[r][c] = null; return p; }
  String at(int r, int c) { return cells[r][c]; }
}

@CommandPattern.ConcreteCommand(participants = Board.class)
class MovePieceCommand implements GameCommand {
  private final Board board;
  private final int fromR, fromC, toR, toC;
  private String captured;

  MovePieceCommand(Board board, int fromR, int fromC, int toR, int toC) {
    this.board = board;
    this.fromR = fromR;
    this.fromC = fromC;
    this.toR = toR;
    this.toC = toC;
  }

  public void execute() {
    captured = board.remove(toR, toC);
    board.put(board.remove(fromR, fromC), toR, toC);
  }

  public void undo() {
    board.put(board.remove(toR, toC), fromR, fromC);
    if (captured != null) {
      board.put(captured, toR, toC);
    }
  }
}

@CommandPattern.Invoker(comment = "Executes commands and keeps the history for undo")
class TurnManager {
  private final Deque<GameCommand> history = new ArrayDeque<GameCommand>();

  void play(GameCommand command) {
    command.execute();
    history.push(command);
  }

  void undoLast() {
    if (!history.isEmpty()) {
      history.pop().undo();
    }
  }
}

@CommandPattern.Client(comment = "Creates the concrete commands and configures their receiver")
class MatchSession {
  final Board board = new Board();
  final TurnManager turns = new TurnManager();

  void move(int fromR, int fromC, int toR, int toC) {
    turns.play(new MovePieceCommand(board, fromR, fromC, toR, toC));
  }
}

public class CommandExampleTest {
  @Test
  public void commandsCanBeExecutedAndUndone() {
    MatchSession session = new MatchSession();
    session.board.put("white-pawn", 1, 0);
    session.move(1, 0, 3, 0);
    assertEquals("white-pawn", session.board.at(3, 0));
    session.turns.undoLast();
    assertEquals("white-pawn", session.board.at(1, 0));
  }
}
```

## En Java y en Spring

- `Runnable` y `Callable` son interfaces de orden; un `ExecutorService` es un invocador.
- Los objetos `Action` de Swing que comparten botones y menús (ver `CommandGUIActionTest` en este repositorio).
- Deshacer/rehacer movimientos en un juego de tablero.

## Errores frecuentes

- Órdenes que contienen toda la lógica de negocio en lugar de delegar en un receptor.
- Las lambdas pueden ser órdenes concretas, pero una lambda no se puede anotar: anota la interfaz funcional como `@CommandPattern.Command`.

## Patrones relacionados

- [Composite (Compuesto)](composite.md) (`@CompositePattern`)
- [Memento (Recuerdo)](memento.md) (`@MementoPattern`)
- [Prototype (Prototipo)](prototype.md) (`@PrototypePattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`CommandPattern.java`](../../../src/main/java/org/jpatterns/gof/CommandPattern.java)
- Tests originales de JPatterns que usan este patrón: [`CommandTest.java`](../../../src/test/java/org/jpatterns/gof/CommandTest.java), [`CommandGUIActionTest.java`](../../../src/test/java/org/jpatterns/gof/CommandGUIActionTest.java)
- [Referencia rápida](../referencia-rapida.md#commandpattern)

---

← Anterior: [Chain of Responsibility (Cadena de responsabilidad)](chain-of-responsibility.md) · Siguiente: [Interpreter (Intérprete)](interpreter.md) →
