# Chain of Responsibility (Cadena de responsabilidad)

**Español** · [English](../../en/patterns/chain-of-responsibility.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | De comportamiento |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@ChainOfResponsibilityPattern` |

## Intención

> Evitar acoplar el emisor de una petición con su receptor dando a más de un objeto la posibilidad de atenderla: se encadenan los receptores y la petición pasa de uno a otro hasta que alguno la trata.
>
> — GoF, pág. 223 (traducción libre)

## En pocas palabras

Los manejadores se enlazan formando una cadena; la petición la recorre hasta que uno de ellos la atiende (o cada uno tiene ocasión de actuar). El emisor no sabe qué manejador procesará la petición.

## Cuándo usarlo

- Más de un objeto puede atender una petición y el manejador no se conoce de antemano.
- Quieres enviar una petición a uno de varios objetos sin indicar explícitamente el receptor.
- El conjunto de manejadores (y su orden) debe ser configurable.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@ChainOfResponsibilityPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@ChainOfResponsibilityPattern.Handler` | Interfaz o clase abstracta que atiende peticiones y (opcionalmente) conoce a su sucesor. | clases, interfaces y enums | – |
| `@ChainOfResponsibilityPattern.ConcreteHandler` | Atiende las peticiones de las que es responsable y reenvía el resto. Pon `defaultHandler = true` en el manejador que cierra la cadena. | clases, interfaces y enums | `defaultHandler` (`boolean`) |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@ChainOfResponsibilityPattern`

`@ChainOfResponsibilityPattern` puede marcar al cliente que monta la cadena.

### Atributos específicos

- **`defaultHandler`** en `@ChainOfResponsibilityPattern.ConcreteHandler` — `boolean`, por defecto `false`. `true` para el manejador que se usa cuando ningún otro atiende la petición (normalmente el último de la cadena). Por defecto `false`.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class MoveValidator {
    <<@Handler>>
    -next MoveValidator
    +linkWith(next) MoveValidator
    +validate(move) String
  }
  class InsideBoardValidator { <<@ConcreteHandler>> }
  class TurnValidator { <<@ConcreteHandler>> }
  class AcceptAllValidator { <<@ConcreteHandler default>> }
  MoveValidator <|-- InsideBoardValidator
  MoveValidator <|-- TurnValidator
  MoveValidator <|-- AcceptAllValidator
  MoveValidator o--> MoveValidator : next
```

Diagrama de estructura original (notación del GoF):

![ChainOfResponsibilityStructure](../../../src/main/java/org/jpatterns/gof/doc-files/ChainOfResponsibilityStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`ChainOfResponsibilityExampleTest.java`](../../../src/test/java/org/jpatterns/examples/chainofresponsibility/ChainOfResponsibilityExampleTest.java).

```java
package org.jpatterns.examples.chainofresponsibility;

import org.jpatterns.gof.ChainOfResponsibilityPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

class Move {
  final String player;
  final int row;
  final int column;

  Move(String player, int row, int column) {
    this.player = player;
    this.row = row;
    this.column = column;
  }
}

@ChainOfResponsibilityPattern.Handler(comment = "Each validator either rejects the move or passes it on")
abstract class MoveValidator {
  private MoveValidator next;

  MoveValidator linkWith(MoveValidator next) {
    this.next = next;
    return next;
  }

  String validate(Move move) {
    return next == null ? "OK" : next.validate(move);
  }
}

@ChainOfResponsibilityPattern.ConcreteHandler
class InsideBoardValidator extends MoveValidator {
  String validate(Move m) {
    if (m.row < 0 || m.row > 7 || m.column < 0 || m.column > 7) {
      return "Outside the board";
    }
    return super.validate(m);
  }
}

@ChainOfResponsibilityPattern.ConcreteHandler
class TurnValidator extends MoveValidator {
  private final String playerInTurn;

  TurnValidator(String playerInTurn) { this.playerInTurn = playerInTurn; }

  String validate(Move m) {
    if (!m.player.equals(playerInTurn)) {
      return "Not your turn";
    }
    return super.validate(m);
  }
}

@ChainOfResponsibilityPattern.ConcreteHandler(
    defaultHandler = true,
    comment = "Last link: accepts whatever reached the end of the chain")
class AcceptAllValidator extends MoveValidator {
  String validate(Move m) { return "OK"; }
}

public class ChainOfResponsibilityExampleTest {
  @Test
  public void theRequestTravelsAlongTheChain() {
    MoveValidator chain = new InsideBoardValidator();
    chain.linkWith(new TurnValidator("ana")).linkWith(new AcceptAllValidator());
    assertEquals("Outside the board", chain.validate(new Move("ana", 9, 0)));
    assertEquals("Not your turn", chain.validate(new Move("luis", 1, 1)));
    assertEquals("OK", chain.validate(new Move("ana", 1, 1)));
  }
}
```

## En Java y en Spring

- Filtros de Servlets: cada `Filter` llama a `chain.doFilter(...)` para pasar la petición.
- Spring Security: la `SecurityFilterChain` (un filtro de autenticación JWT es uno de sus eslabones).
- Los `HandlerInterceptor` de Spring MVC y los resolutores de excepciones (`HandlerExceptionResolver`).

## Errores frecuentes

- Una cadena en la que nadie atiende la petición y esta se pierde sin avisar: plantéate un manejador por defecto.
- Llamar cadena a un simple bucle sobre una lista de validadores: es una variante válida, pero entonces los manejadores no deciden si se continúa; explícalo en `comment`.

## Patrones relacionados

- [Composite (Compuesto)](composite.md) (`@CompositePattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`ChainOfResponsibilityPattern.java`](../../../src/main/java/org/jpatterns/gof/ChainOfResponsibilityPattern.java)
- Tests originales de JPatterns que usan este patrón: [`ChainOfResponsibilityTest.java`](../../../src/test/java/org/jpatterns/gof/ChainOfResponsibilityTest.java)
- [Referencia rápida](../referencia-rapida.md#chainofresponsibilitypattern)

---

← Anterior: [Proxy (Apoderado)](proxy.md) · Siguiente: [Command (Orden)](command.md) →
