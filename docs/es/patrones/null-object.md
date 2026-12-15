# Null Object (Objeto nulo)

**Español** · [English](../../en/patterns/null-object.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | De comportamiento |
| **Fuente** | Martin, Riehle y Buschmann (eds.), *Pattern Languages of Program Design 3* (1997) |
| **Paquete** | `org.jpatterns.plopd` |
| **Anotación del patrón** | `@NullObjectPattern` |

## Intención

> Un Null Object es un sustituto de otro objeto que comparte su interfaz pero no hace nada; así encapsula la decisión de cómo "no hacer nada" y oculta esos detalles a sus colaboradores.
>
> — PLoPD3, pág. 5 (traducción libre)

## En pocas palabras

En lugar de usar `null` para representar "nada", usa un objeto con la misma interfaz cuyos métodos no hacen nada (o devuelven valores neutros). Los clientes ya no necesitan comprobaciones `if (x != null)`.

## Cuándo usarlo

- Un objeto necesita un colaborador que puede no existir, y "no existir" significa "no hacer nada".
- Quieres eliminar comprobaciones de null repetidas en los clientes.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@NullObjectPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums; atributos; variables locales | – |
| `@NullObjectPattern.AbstractObject` | Interfaz (o clase abstracta) común al objeto real y al objeto nulo. | clases, interfaces y enums | – |
| `@NullObjectPattern.RealObject` | Implementación que realmente hace algo. | clases, interfaces y enums | – |
| `@NullObjectPattern.NullObject` | Implementación que no hace nada (comportamiento neutro). A menudo es un singleton, porque no tiene estado. | clases, interfaces y enums | – |
| `@NullObjectPattern.Client` | Usa el AbstractObject sin comprobar null. Puede ponerse en un tipo, un atributo o una variable local. | clases, interfaces y enums; atributos; variables locales | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@NullObjectPattern`

`@NullObjectPattern` también puede ponerse sobre un atributo o variable local que guarda el objeto nulo. Fuente: *Pattern Languages of Program Design 3* (PLoPD3).

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class TurnTimer {
    <<@AbstractObject>>
    +start(player)
    +remainingSeconds() int
  }
  class CountdownTimer { <<@RealObject>> }
  class NoTimer { <<@NullObject>> }
  class MatchClock { <<@Client>> }
  TurnTimer <|.. CountdownTimer
  TurnTimer <|.. NoTimer
  MatchClock o--> TurnTimer : timer
```

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`NullObjectExampleTest.java`](../../../src/test/java/org/jpatterns/examples/nullobject/NullObjectExampleTest.java).

```java
package org.jpatterns.examples.nullobject;

import org.jpatterns.plopd.NullObjectPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

@NullObjectPattern.AbstractObject
interface TurnTimer {
  void start(String player);
  int remainingSeconds();
}

@NullObjectPattern.RealObject
class CountdownTimer implements TurnTimer {
  private final int seconds;
  private int remaining;

  CountdownTimer(int seconds) { this.seconds = seconds; }

  public void start(String player) { remaining = seconds; }
  public int remainingSeconds() { return remaining; }
}

@NullObjectPattern.NullObject(comment = "Casual matches have no timer: it does nothing, safely")
final class NoTimer implements TurnTimer {
  static final NoTimer INSTANCE = new NoTimer(); // stateless, so it can be shared

  private NoTimer() { }

  public void start(String player) { }
  public int remainingSeconds() { return Integer.MAX_VALUE; }
}

@NullObjectPattern.Client
class MatchClock {
  @NullObjectPattern.Client(comment = "Never null: no 'if (timer != null)' checks needed")
  private final TurnTimer timer;

  MatchClock(TurnTimer timer) { this.timer = timer; }

  String nextTurn(String player) {
    timer.start(player);
    return player + " has " + timer.remainingSeconds() + "s";
  }
}

public class NullObjectExampleTest {
  @Test
  public void theClientDoesNotNeedNullChecks() {
    assertEquals("ana has 30s", new MatchClock(new CountdownTimer(30)).nextTurn("ana"));
    assertEquals("ana has " + Integer.MAX_VALUE + "s",
        new MatchClock(NoTimer.INSTANCE).nextTurn("ana"));
  }
}
```

## En Java y en Spring

- `Collections.emptyList()`, `OutputStream.nullOutputStream()` (Java 11), el `NOPLogger` de SLF4J.
- `Optional` resuelve un problema relacionado (hacer explícita la ausencia) pero no es un Null Object: el cliente sigue teniendo que decidir qué hacer.

## Errores frecuentes

- Un objeto nulo que oculta errores reales ("no hacer nada" debe ser un comportamiento válido, no una forma de tragarse los fallos).
- Devolver un objeto nulo cuando quien llama necesita saber que no hay valor.

## Patrones relacionados

- [Flyweight (Peso ligero)](flyweight.md) (`@FlyweightPattern`)
- [Strategy (Estrategia)](strategy.md) (`@StrategyPattern`)
- [Singleton (Instancia única)](singleton.md) (`@SingletonPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`NullObjectPattern.java`](../../../src/main/java/org/jpatterns/plopd/NullObjectPattern.java)
- Tests originales de JPatterns que usan este patrón: [`NullObjectTest.java`](../../../src/test/java/org/jpatterns/plopd/NullObjectTest.java)
- [Referencia rápida](../referencia-rapida.md#nullobjectpattern)

---

← Anterior: [Modelo-Vista-Controlador (MVC)](model-view-controller.md)
