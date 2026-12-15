# Bridge (Puente)

**Español** · [English](../../en/patterns/bridge.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Estructural |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@BridgePattern` |
| **También conocido como** | Handle/Body |

## Intención

> Desacoplar una abstracción de su implementación de modo que ambas puedan variar de forma independiente.
>
> — GoF, pág. 151 (traducción libre)

## En pocas palabras

Dos jerarquías en lugar de una: la *abstracción* (qué se hace) guarda una referencia a un *implementador* (cómo se hace). Ambas pueden extenderse de forma independiente, evitando la explosión combinatoria de subclases.

## Cuándo usarlo

- Quieres evitar un enlace permanente entre una abstracción y su implementación (p. ej. elegirla en tiempo de ejecución).
- Tanto las abstracciones como sus implementaciones deben poder extenderse mediante herencia.
- De lo contrario acabarías con clases como EmailTurnNotification, AppTurnNotification, EmailAchievementNotification...

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@BridgePattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@BridgePattern.Abstraction` | Define la interfaz de alto nivel y mantiene la referencia (el puente) a un implementador. | clases, interfaces y enums | – |
| `@BridgePattern.RefinedAbstraction` | Extiende la abstracción. | clases, interfaces y enums | – |
| `@BridgePattern.Implementor` | Interfaz de las operaciones de implementación de bajo nivel. | clases, interfaces y enums | – |
| `@BridgePattern.ConcreteImplementor` | Una implementación concreta (plataforma, canal, driver...). | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@BridgePattern`

Es preferible usar las cuatro anotaciones de rol; `@BridgePattern` puede marcar al cliente que conecta abstracción e implementador.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class Notification {
    <<@Abstraction>>
    #channel MessageChannel
    +send(player)*
  }
  class YourTurnNotification { <<@RefinedAbstraction>> }
  class AchievementNotification { <<@RefinedAbstraction>> }
  class MessageChannel {
    <<@Implementor>>
    +deliver(to, text)
  }
  class EmailChannel { <<@ConcreteImplementor>> }
  class InAppChannel { <<@ConcreteImplementor>> }
  Notification <|-- YourTurnNotification
  Notification <|-- AchievementNotification
  Notification o--> MessageChannel : bridge
  MessageChannel <|.. EmailChannel
  MessageChannel <|.. InAppChannel
```

Diagrama de estructura original (notación del GoF):

![BridgeStructure](../../../src/main/java/org/jpatterns/gof/doc-files/BridgeStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`BridgeExampleTest.java`](../../../src/test/java/org/jpatterns/examples/bridge/BridgeExampleTest.java).

```java
package org.jpatterns.examples.bridge;

import org.jpatterns.gof.BridgePattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

@BridgePattern.Implementor(comment = "HOW a message is delivered")
interface MessageChannel {
  void deliver(String to, String text);
}

@BridgePattern.ConcreteImplementor
class EmailChannel implements MessageChannel {
  final List<String> sent = new ArrayList<String>();
  public void deliver(String to, String text) { sent.add("mail:" + to + ":" + text); }
}

@BridgePattern.ConcreteImplementor
class InAppChannel implements MessageChannel {
  final List<String> sent = new ArrayList<String>();
  public void deliver(String to, String text) { sent.add("app:" + to + ":" + text); }
}

@BridgePattern.Abstraction(
    participants = MessageChannel.class,
    comment = "WHAT is notified; holds the bridge to the implementor")
abstract class Notification {
  protected final MessageChannel channel; // the "bridge"

  protected Notification(MessageChannel channel) { this.channel = channel; }

  abstract void send(String player);
}

@BridgePattern.RefinedAbstraction
class YourTurnNotification extends Notification {
  YourTurnNotification(MessageChannel channel) { super(channel); }
  void send(String player) { channel.deliver(player, "It is your turn"); }
}

@BridgePattern.RefinedAbstraction
class AchievementNotification extends Notification {
  private final String achievement;

  AchievementNotification(MessageChannel channel, String achievement) {
    super(channel);
    this.achievement = achievement;
  }

  void send(String player) { channel.deliver(player, "Unlocked: " + achievement); }
}

public class BridgeExampleTest {
  @Test
  public void abstractionsAndImplementorsVaryIndependently() {
    EmailChannel email = new EmailChannel();
    InAppChannel app = new InAppChannel();
    new YourTurnNotification(app).send("ana");
    new AchievementNotification(email, "First win").send("luis");
    assertEquals("app:ana:It is your turn", app.sent.get(0));
    assertEquals("mail:luis:Unlocked: First win", email.sent.get(0));
  }
}
```

## En Java y en Spring

- JDBC: tu código usa la API `java.sql` (abstracción) y cada fabricante aporta un `Driver` (implementador).
- SLF4J: la API de logging es independiente del backend (Logback, Log4j...) que escribe realmente los logs.
- AWT: cada `Component` usa un *peer* dependiente de la plataforma.

## Errores frecuentes

- Confundirlo con Adapter: Bridge se diseña *de antemano* para que dos jerarquías evolucionen; Adapter se aplica *a posteriori* para que colaboren clases incompatibles.
- Confundirlo con Strategy: la estructura es parecida, pero en Bridge el implementador es una parte estructural de la abstracción, no un algoritmo intercambiable que elige el cliente.

## Patrones relacionados

- [Abstract Factory (Fábrica abstracta)](abstract-factory.md) (`@AbstractFactoryPattern`)
- [Adapter (Adaptador)](adapter.md) (`@AdapterPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`BridgePattern.java`](../../../src/main/java/org/jpatterns/gof/BridgePattern.java)
- Tests originales de JPatterns que usan este patrón: [`BridgeTest.java`](../../../src/test/java/org/jpatterns/gof/BridgeTest.java)
- [Referencia rápida](../referencia-rapida.md#bridgepattern)

---

← Anterior: [Adapter (Adaptador)](adapter.md) · Siguiente: [Composite (Compuesto)](composite.md) →
