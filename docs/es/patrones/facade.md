# Facade (Fachada)

**Español** · [English](../../en/patterns/facade.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Estructural |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@FacadePattern` |

## Intención

> Proporcionar una interfaz unificada para un conjunto de interfaces de un subsistema; la fachada define una interfaz de más alto nivel que hace que el subsistema sea más fácil de usar.
>
> — GoF, pág. 185 (traducción libre)

## En pocas palabras

Una fachada ofrece un punto de entrada sencillo y de alto nivel a un subsistema formado por varias clases. Los clientes usan la fachada; las clases del subsistema no saben que existe.

## Cuándo usarlo

- Quieres ofrecer una interfaz sencilla a un subsistema complejo.
- Quieres reducir las dependencias entre los clientes y las clases de un subsistema.
- Quieres organizar el sistema en capas: a cada capa se accede a través de una fachada.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@FacadePattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@FacadePattern`

Facade **no tiene anotaciones de rol**: pon `@FacadePattern` sobre la clase fachada y enumera las clases del subsistema en `participants`. Las clases del subsistema no se anotan.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class MatchSetupFacade {
    <<@FacadePattern>>
    +startMatch(game, host, guest) String
  }
  class PlayerRegistry
  class BoardFactory
  class MatchRepository
  MatchSetupFacade --> PlayerRegistry
  MatchSetupFacade --> BoardFactory
  MatchSetupFacade --> MatchRepository
```

Diagrama de estructura original (notación del GoF):

![FacadeStructure](../../../src/main/java/org/jpatterns/gof/doc-files/FacadeStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`FacadeExampleTest.java`](../../../src/test/java/org/jpatterns/examples/facade/FacadeExampleTest.java).

```java
package org.jpatterns.examples.facade;

import org.jpatterns.gof.FacadePattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

// Subsystem classes: they do NOT know the facade and need no annotation.
class PlayerRegistry {
  boolean exists(String player) { return !player.isEmpty(); }
}

class BoardFactory {
  String newBoard(String game) { return game + "-board"; }
}

class MatchRepository {
  final List<String> saved = new ArrayList<String>();
  void save(String match) { saved.add(match); }
}

@FacadePattern(
    participants = {PlayerRegistry.class, BoardFactory.class, MatchRepository.class},
    comment = "Single entry point to start a match; hides the order of the calls")
class MatchSetupFacade {
  private final PlayerRegistry players;
  private final BoardFactory boards;
  private final MatchRepository matches;

  MatchSetupFacade(PlayerRegistry p, BoardFactory b, MatchRepository m) {
    this.players = p;
    this.boards = b;
    this.matches = m;
  }

  String startMatch(String game, String host, String guest) {
    if (!players.exists(host) || !players.exists(guest)) {
      throw new IllegalArgumentException("Unknown player");
    }
    String match = host + " vs " + guest + " @ " + boards.newBoard(game);
    matches.save(match);
    return match;
  }
}

public class FacadeExampleTest {
  @Test
  public void clientsUseOnlyTheFacade() {
    MatchRepository repo = new MatchRepository();
    MatchSetupFacade facade = new MatchSetupFacade(new PlayerRegistry(), new BoardFactory(), repo);
    assertEquals("ana vs luis @ chess-board", facade.startMatch("chess", "ana", "luis"));
    assertEquals(1, repo.saved.size());
  }
}
```

## En Java y en Spring

- SLF4J es literalmente la *Simple Logging Facade for Java*.
- `javax.faces.context.FacesContext` y `java.net.URL` ocultan varias clases que colaboran entre sí.
- Spring: un `@Service` que orquesta varios repositorios y servicios para implementar un caso de uso actúa como fachada para los controladores.

## Errores frecuentes

- Llamar Facade a una clase que solo reenvía llamadas a OTRA clase (eso puede ser un Proxy, un Adapter o simplemente innecesario).
- Una fachada que crece hasta contener la lógica de negocio de toda la aplicación (*god object*).
- Intentar usar `@FacadePattern.Algo`: no hay anotaciones de rol anidadas.

## Patrones relacionados

- [Abstract Factory (Fábrica abstracta)](abstract-factory.md) (`@AbstractFactoryPattern`)
- [Mediator (Mediador)](mediator.md) (`@MediatorPattern`)
- [Singleton (Instancia única)](singleton.md) (`@SingletonPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`FacadePattern.java`](../../../src/main/java/org/jpatterns/gof/FacadePattern.java)
- Tests originales de JPatterns que usan este patrón: [`FacadeTest.java`](../../../src/test/java/org/jpatterns/gof/FacadeTest.java)
- [Referencia rápida](../referencia-rapida.md#facadepattern)

---

← Anterior: [Decorator (Decorador)](decorator.md) · Siguiente: [Flyweight (Peso ligero)](flyweight.md) →
