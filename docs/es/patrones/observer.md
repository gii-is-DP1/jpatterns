# Observer (Observador)

**Español** · [English](../../en/patterns/observer.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | De comportamiento |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@ObserverPattern` |
| **También conocido como** | Dependents, Publish-Subscribe |

## Intención

> Definir una dependencia de uno a muchos entre objetos, de forma que cuando uno cambia de estado se notifica y actualiza automáticamente a todos los que dependen de él.
>
> — GoF, pág. 293 (traducción libre)

## En pocas palabras

Los observadores se suscriben a un sujeto; cuando el sujeto cambia, los notifica a todos automáticamente. El sujeto solo conoce a los observadores mediante una pequeña interfaz, por lo que se pueden añadir observadores nuevos sin cambiarlo.

## Cuándo usarlo

- Un cambio en un objeto obliga a cambiar otros, y no sabes cuántos.
- Un objeto debe notificar a otros sin suponer quiénes son.
- Diseños dirigidos por eventos: notificaciones, actualizaciones en tiempo real, logros, estadísticas.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@ObserverPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@ObserverPattern.Subject` | Conoce a sus observadores y ofrece las operaciones para suscribirlos, darlos de baja y notificarlos. | clases, interfaces y enums | – |
| `@ObserverPattern.ConcreteSubject` | Guarda el estado de interés y envía la notificación cuando cambia. | clases, interfaces y enums | – |
| `@ObserverPattern.Observer` | Interfaz con la operación de actualización/notificación. | clases, interfaces y enums | – |
| `@ObserverPattern.ConcreteObserver` | Reacciona a las notificaciones. | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@ObserverPattern`

`@ObserverPattern` puede marcar la clase que conecta sujetos y observadores, o una clase de evento.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class ObservableMatch {
    <<@Subject>>
    +subscribe(listener)
    +unsubscribe(listener)
    #notifyFinished(winner)
  }
  class ChessMatch { <<@ConcreteSubject>> }
  class MatchListener {
    <<@Observer>>
    +matchFinished(winner)
  }
  class Leaderboard { <<@ConcreteObserver>> }
  class AchievementTracker { <<@ConcreteObserver>> }
  ObservableMatch <|-- ChessMatch
  ObservableMatch o--> "*" MatchListener : observers
  MatchListener <|.. Leaderboard
  MatchListener <|.. AchievementTracker
```

Diagrama de estructura original (notación del GoF):

![ObserverStructure](../../../src/main/java/org/jpatterns/gof/doc-files/ObserverStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`ObserverExampleTest.java`](../../../src/test/java/org/jpatterns/examples/observer/ObserverExampleTest.java).

```java
package org.jpatterns.examples.observer;

import org.jpatterns.gof.ObserverPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

@ObserverPattern.Observer
interface MatchListener {
  void matchFinished(String winner);
}

@ObserverPattern.Subject(comment = "Keeps the list of observers and notifies them")
abstract class ObservableMatch {
  private final List<MatchListener> listeners = new ArrayList<MatchListener>();

  void subscribe(MatchListener l) { listeners.add(l); }
  void unsubscribe(MatchListener l) { listeners.remove(l); }

  protected void notifyFinished(String winner) {
    for (MatchListener l : listeners) {
      l.matchFinished(winner);
    }
  }
}

@ObserverPattern.ConcreteSubject
class ChessMatch extends ObservableMatch {
  void checkmateBy(String player) {
    // ... update the state of the match ...
    notifyFinished(player);
  }
}

@ObserverPattern.ConcreteObserver
class Leaderboard implements MatchListener {
  final List<String> winners = new ArrayList<String>();
  public void matchFinished(String winner) { winners.add(winner); }
}

@ObserverPattern.ConcreteObserver
class AchievementTracker implements MatchListener {
  int victories;
  public void matchFinished(String winner) { victories++; }
}

public class ObserverExampleTest {
  @Test
  public void allObserversAreNotified() {
    ChessMatch match = new ChessMatch();
    Leaderboard board = new Leaderboard();
    AchievementTracker tracker = new AchievementTracker();
    match.subscribe(board);
    match.subscribe(tracker);
    match.checkmateBy("ana");
    assertEquals("ana", board.winners.get(0));
    assertEquals(1, tracker.victories);
  }
}
```

## En Java y en Spring

- `java.beans.PropertyChangeListener`/`PropertyChangeSupport`, listeners de Swing/AWT.
- Spring: `ApplicationEventPublisher.publishEvent(...)` + métodos `@EventListener` (el publicador no conoce a los oyentes).
- Mensajes WebSocket/STOMP que envían actualizaciones al frontend cuando cambia una partida.
- `java.util.Observer`/`Observable` están obsoletos desde Java 9: no los uses.

## Errores frecuentes

- Olvidar darse de baja (fugas de memoria, notificaciones a objetos muertos).
- Observadores que modifican el sujeto dentro de la notificación, provocando cascadas o bucles infinitos.
- Con `@EventListener` el oyente es un método; anota su clase como `@ObserverPattern.ConcreteObserver` y la clase que publica como `@ObserverPattern.ConcreteSubject`.

## Patrones relacionados

- [Mediator (Mediador)](mediator.md) (`@MediatorPattern`)
- [Singleton (Instancia única)](singleton.md) (`@SingletonPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`ObserverPattern.java`](../../../src/main/java/org/jpatterns/gof/ObserverPattern.java)
- [Referencia rápida](../referencia-rapida.md#observerpattern)

---

← Anterior: [Memento (Recuerdo)](memento.md) · Siguiente: [State (Estado)](state.md) →
