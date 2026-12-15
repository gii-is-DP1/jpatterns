# State (Estado)

**Español** · [English](../../en/patterns/state.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | De comportamiento |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@StatePattern` |
| **También conocido como** | Objects for States |

## Intención

> Permitir que un objeto modifique su comportamiento cuando cambia su estado interno, de modo que parezca que el objeto cambia de clase.
>
> — GoF, pág. 305 (traducción libre)

## En pocas palabras

Cada estado de un objeto se convierte en una clase; el objeto (contexto) delega el comportamiento que depende del estado en su objeto estado actual y lo sustituye cuando cambia de estado, eliminando grandes bloques `switch`/`if`.

## Cuándo usarlo

- El comportamiento de un objeto depende de su estado y debe cambiar en tiempo de ejecución.
- Las operaciones tienen grandes sentencias condicionales que dependen del estado (p. ej. `switch (status)` en muchos métodos).

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@StatePattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@StatePattern.Context` | El objeto cuyo comportamiento cambia; guarda el estado actual y delega en él. | clases, interfaces y enums | – |
| `@StatePattern.State` | Interfaz del comportamiento dependiente del estado. | clases, interfaces y enums | – |
| `@StatePattern.ConcreteState` | Comportamiento de un estado; normalmente decide cuál es el siguiente estado. | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@StatePattern`

`@StatePattern` puede marcar un `enum` que implementa los estados con métodos específicos por constante, si no usas clases separadas.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class Match {
    <<@Context>>
    -state MatchState
    +join(player)
    +finish()
  }
  class MatchState {
    <<@State>>
    +join(match, player) MatchState
    +finish(match) MatchState
  }
  class WaitingForPlayers { <<@ConcreteState>> }
  class InProgress { <<@ConcreteState>> }
  class Finished { <<@ConcreteState>> }
  Match o--> MatchState : state
  MatchState <|.. WaitingForPlayers
  MatchState <|.. InProgress
  MatchState <|.. Finished
```

Diagrama de estructura original (notación del GoF):

![StateStructure](../../../src/main/java/org/jpatterns/gof/doc-files/StateStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`StateExampleTest.java`](../../../src/test/java/org/jpatterns/examples/state/StateExampleTest.java).

```java
package org.jpatterns.examples.state;

import org.jpatterns.gof.StatePattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

@StatePattern.State
interface MatchState {
  MatchState join(Match match, String player);
  MatchState finish(Match match);
  String name();
}

@StatePattern.Context(comment = "Delegates the state-dependent behaviour to its current state")
class Match {
  private MatchState state = new WaitingForPlayers();
  int players;

  void join(String player) { state = state.join(this, player); }
  void finish() { state = state.finish(this); }
  String status() { return state.name(); }
}

@StatePattern.ConcreteState
class WaitingForPlayers implements MatchState {
  public MatchState join(Match m, String player) {
    m.players++;
    return m.players == 2 ? new InProgress() : this;
  }
  public MatchState finish(Match m) { throw new IllegalStateException("Not started"); }
  public String name() { return "WAITING"; }
}

@StatePattern.ConcreteState
class InProgress implements MatchState {
  public MatchState join(Match m, String player) { throw new IllegalStateException("Match is full"); }
  public MatchState finish(Match m) { return new Finished(); }
  public String name() { return "IN_PROGRESS"; }
}

@StatePattern.ConcreteState
class Finished implements MatchState {
  public MatchState join(Match m, String player) { throw new IllegalStateException("Match is over"); }
  public MatchState finish(Match m) { return this; }
  public String name() { return "FINISHED"; }
}

public class StateExampleTest {
  @Test
  public void behaviourChangesWithTheState() {
    Match match = new Match();
    match.join("ana");
    assertEquals("WAITING", match.status());
    match.join("luis");
    assertEquals("IN_PROGRESS", match.status());
    match.finish();
    assertEquals("FINISHED", match.status());
  }

  @Test(expected = IllegalStateException.class)
  public void aFinishedMatchCannotBeJoined() {
    Match match = new Match();
    match.join("ana");
    match.join("luis");
    match.finish();
    match.join("eva");
  }
}
```

## En Java y en Spring

- El ciclo de vida de una partida, un pedido o un turno (esperando, en curso, terminada...).
- Un `enum` con métodos abstractos que implementa cada constante es una versión compacta en Java.
- Spring Statemachine para ciclos de vida complejos. Con JPA, persiste el estado como una columna enum y reconstruye el objeto estado a partir de ella.

## Errores frecuentes

- Confundirlo con Strategy: la estructura es la misma, pero en State los estados se conocen y cambian solos; en Strategy es el cliente quien elige el algoritmo.
- Tener un atributo enum `status` y un `switch` en cada método es el problema que resuelve este patrón, no el patrón.

## Patrones relacionados

- [Flyweight (Peso ligero)](flyweight.md) (`@FlyweightPattern`)
- [Singleton (Instancia única)](singleton.md) (`@SingletonPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`StatePattern.java`](../../../src/main/java/org/jpatterns/gof/StatePattern.java)
- [Referencia rápida](../referencia-rapida.md#statepattern)

---

← Anterior: [Observer (Observador)](observer.md) · Siguiente: [Strategy (Estrategia)](strategy.md) →
