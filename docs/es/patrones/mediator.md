# Mediator (Mediador)

**Español** · [English](../../en/patterns/mediator.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | De comportamiento |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@MediatorPattern` |

## Intención

> Definir un objeto que encapsula cómo interactúa un conjunto de objetos; el mediador favorece el bajo acoplamiento al evitar que los objetos se refieran unos a otros explícitamente, y permite variar su interacción de forma independiente.
>
> — GoF, pág. 273 (traducción libre)

## En pocas palabras

En lugar de que los objetos se comuniquen directamente entre sí (muchos a muchos), hablan con un mediador que encapsula las reglas de interacción (uno a muchos). Los colegas solo conocen al mediador.

## Cuándo usarlo

- Un conjunto de objetos se comunica de formas bien definidas pero complejas, y las dependencias son difíciles de entender.
- Reutilizar un objeto es difícil porque se refiere a muchos otros.
- Un comportamiento repartido entre varias clases debe poder personalizarse sin crear muchas subclases.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@MediatorPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@MediatorPattern.Mediator` | Interfaz para comunicarse con los colegas. | clases, interfaces y enums | – |
| `@MediatorPattern.ConcreteMediator` | Implementa el comportamiento cooperativo; conoce y coordina a los colegas. | clases, interfaces y enums | – |
| `@MediatorPattern.Colleague` | Tipo abstracto de los objetos que se comunican a través del mediador. | clases, interfaces y enums | – |
| `@MediatorPattern.ConcreteColleague` | Cada objeto que se comunica a través del mediador en lugar de con los otros colegas. | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@MediatorPattern`

`@MediatorPattern` puede marcar al cliente que crea el mediador y registra a los colegas.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class Lobby {
    <<@Mediator>>
    +join(member)
    +broadcast(from, message)
  }
  class GameLobby { <<@ConcreteMediator>> }
  class LobbyMember {
    <<@Colleague>>
    #lobby Lobby
    +say(message)
  }
  class Player { <<@ConcreteColleague>> }
  class Spectator { <<@ConcreteColleague>> }
  Lobby <|.. GameLobby
  LobbyMember <|-- Player
  LobbyMember <|-- Spectator
  LobbyMember --> Lobby
  GameLobby o--> "*" LobbyMember
```

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`MediatorExampleTest.java`](../../../src/test/java/org/jpatterns/examples/mediator/MediatorExampleTest.java).

```java
package org.jpatterns.examples.mediator;

import org.jpatterns.gof.MediatorPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@MediatorPattern.Mediator
interface Lobby {
  void join(LobbyMember member);
  void broadcast(LobbyMember from, String message);
}

@MediatorPattern.Colleague(comment = "Members only know the lobby, never each other")
abstract class LobbyMember {
  protected final Lobby lobby;
  final String name;
  final List<String> inbox = new ArrayList<String>();

  LobbyMember(Lobby lobby, String name) {
    this.lobby = lobby;
    this.name = name;
    lobby.join(this);
  }

  void say(String message) { lobby.broadcast(this, message); }

  abstract void receive(String from, String message);
}

@MediatorPattern.ConcreteColleague
class Player extends LobbyMember {
  Player(Lobby lobby, String name) { super(lobby, name); }
  void receive(String from, String message) { inbox.add(from + ": " + message); }
}

@MediatorPattern.ConcreteColleague
class Spectator extends LobbyMember {
  Spectator(Lobby lobby, String name) { super(lobby, name); }
  void receive(String from, String message) { inbox.add("(watching) " + from + ": " + message); }
}

@MediatorPattern.ConcreteMediator(
    participants = {Player.class, Spectator.class},
    comment = "Encapsulates the interaction rules: spectators cannot talk to players")
class GameLobby implements Lobby {
  private final List<LobbyMember> members = new ArrayList<LobbyMember>();

  public void join(LobbyMember member) { members.add(member); }

  public void broadcast(LobbyMember from, String message) {
    for (LobbyMember m : members) {
      boolean allowed = !(from instanceof Spectator) || m instanceof Spectator;
      if (m != from && allowed) {
        m.receive(from.name, message);
      }
    }
  }
}

public class MediatorExampleTest {
  @Test
  public void theMediatorDecidesWhoReceivesEachMessage() {
    Lobby lobby = new GameLobby();
    Player ana = new Player(lobby, "ana");
    Player luis = new Player(lobby, "luis");
    Spectator eva = new Spectator(lobby, "eva");
    ana.say("ready?");
    eva.say("go ana!");
    assertEquals("ana: ready?", luis.inbox.get(0));
    assertEquals(1, luis.inbox.size());
    assertTrue(eva.inbox.contains("(watching) ana: ready?"));
  }
}
```

## En Java y en Spring

- Una sala de chat, el lobby de un juego o un formulario cuyos campos se habilitan o deshabilitan entre sí.
- El `ApplicationEventPublisher` de Spring permite que los beans se comuniquen sin referenciarse (más cercano a Observer, pero con el mismo objetivo de desacoplar).
- El `DispatcherServlet` de Spring MVC coordina los handler mappings, los adaptadores y los resolutores de vistas.

## Errores frecuentes

- Un mediador que lo sabe todo y lo hace todo (*god object*).
- Confundirlo con Facade: una fachada simplifica el acceso a un subsistema y la comunicación va en un solo sentido; con un mediador los colegas se comunican *a través* de él en ambos sentidos.

## Patrones relacionados

- [Facade (Fachada)](facade.md) (`@FacadePattern`)
- [Observer (Observador)](observer.md) (`@ObserverPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`MediatorPattern.java`](../../../src/main/java/org/jpatterns/gof/MediatorPattern.java)
- [Referencia rápida](../referencia-rapida.md#mediatorpattern)

---

← Anterior: [Iterator (Iterador)](iterator.md) · Siguiente: [Memento (Recuerdo)](memento.md) →
