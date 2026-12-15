# Strategy (Estrategia)

**Español** · [English](../../en/patterns/strategy.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | De comportamiento |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@StrategyPattern` |
| **También conocido como** | Policy |

## Intención

> Definir una familia de algoritmos, encapsular cada uno y hacerlos intercambiables; la estrategia permite que el algoritmo varíe con independencia de los clientes que lo usan.
>
> — GoF, pág. 315 (traducción libre)

## En pocas palabras

Una familia de algoritmos intercambiables tras una misma interfaz; el contexto guarda una referencia a uno de ellos y puede cambiarlo en tiempo de ejecución, sin `if/else` para elegir el algoritmo.

## Cuándo usarlo

- Muchas clases relacionadas se diferencian solo en su comportamiento.
- Necesitas distintas variantes de un algoritmo (niveles de dificultad, reglas de puntuación, criterios de ordenación).
- Una clase define muchos comportamientos mediante múltiples sentencias condicionales.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@StrategyPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@StrategyPattern.Context` | Usa una estrategia a través de su interfaz. | clases, interfaces y enums | – |
| `@StrategyPattern.Strategy` | Interfaz común de los algoritmos. | clases, interfaces y enums | – |
| `@StrategyPattern.ConcreteStrategy` | Un algoritmo. | clases, interfaces y enums | – |
| `@StrategyPattern.StrategyField` | Se coloca en un ATRIBUTO: el atributo del contexto que guarda la estrategia actual. Es el único rol de este patrón que va en atributos. | atributos | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@StrategyPattern`

`@StrategyPattern` puede marcar la clase que selecciona o configura las estrategias (por ejemplo una `@Configuration` de Spring).

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class Bot {
    <<@Context>>
    -strategy MoveStrategy
    +play(free) int
    +setStrategy(s)
  }
  class MoveStrategy {
    <<@Strategy>>
    +chooseColumn(free) int
  }
  class FirstFreeColumn { <<@ConcreteStrategy>> }
  class CentreFirst { <<@ConcreteStrategy>> }
  Bot o--> MoveStrategy : strategy (StrategyField)
  MoveStrategy <|.. FirstFreeColumn
  MoveStrategy <|.. CentreFirst
```

Diagrama de estructura original (notación del GoF):

![StrategyStructure](../../../src/main/java/org/jpatterns/gof/doc-files/StrategyStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`StrategyExampleTest.java`](../../../src/test/java/org/jpatterns/examples/strategy/StrategyExampleTest.java).

```java
package org.jpatterns.examples.strategy;

import org.jpatterns.gof.StrategyPattern;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

@StrategyPattern.Strategy
interface MoveStrategy {
  int chooseColumn(List<Integer> freeColumns);
}

@StrategyPattern.ConcreteStrategy(comment = "Easy bot")
class FirstFreeColumn implements MoveStrategy {
  public int chooseColumn(List<Integer> free) { return free.get(0); }
}

@StrategyPattern.ConcreteStrategy(comment = "Medium bot: prefers the centre of the board")
class CentreFirst implements MoveStrategy {
  public int chooseColumn(List<Integer> free) {
    return free.contains(3) ? 3 : Collections.max(free);
  }
}

@StrategyPattern.Context
class Bot {
  @StrategyPattern.StrategyField(comment = "Can be replaced at runtime")
  private MoveStrategy strategy;

  Bot(MoveStrategy strategy) { this.strategy = strategy; }

  void setStrategy(MoveStrategy strategy) { this.strategy = strategy; }

  int play(List<Integer> freeColumns) { return strategy.chooseColumn(freeColumns); }
}

public class StrategyExampleTest {
  @Test
  public void theContextDelegatesOnItsCurrentStrategy() {
    List<Integer> free = Arrays.asList(0, 3, 5);
    Bot bot = new Bot(new FirstFreeColumn());
    assertEquals(0, bot.play(free));
    bot.setStrategy(new CentreFirst());
    assertEquals(3, bot.play(free));
    // A lambda can also be a concrete strategy (but it cannot be annotated):
    bot.setStrategy(columns -> columns.get(columns.size() - 1));
    assertEquals(5, bot.play(free));
  }
}
```

## En Java y en Spring

- `java.util.Comparator` pasado a `List.sort(...)` o `Collections.sort(...)`.
- El `PasswordEncoder` de Spring Security (BCrypt, Argon2... son estrategias concretas).
- Spring: inyecta `List<MoveStrategy>` o `Map<String, MoveStrategy>` para obtener todas las implementaciones registradas como beans.

## Errores frecuentes

- Las lambdas pueden ser estrategias concretas pero no se pueden anotar; anota la interfaz y el atributo.
- Poner `@StrategyPattern.StrategyField` en una clase o en un parámetro: solo compila sobre atributos.
- Confundirlo con State (ver State) o con Template Method (herencia en lugar de composición).

## Patrones relacionados

- [Flyweight (Peso ligero)](flyweight.md) (`@FlyweightPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`StrategyPattern.java`](../../../src/main/java/org/jpatterns/gof/StrategyPattern.java)
- Tests originales de JPatterns que usan este patrón: [`StrategyTest.java`](../../../src/test/java/org/jpatterns/gof/StrategyTest.java)
- [Referencia rápida](../referencia-rapida.md#strategypattern)

---

← Anterior: [State (Estado)](state.md) · Siguiente: [Template Method (Método plantilla)](template-method.md) →
