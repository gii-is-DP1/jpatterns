# Template Method (Método plantilla)

**Español** · [English](../../en/patterns/template-method.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | De comportamiento |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@TemplateMethodPattern` |

## Intención

> Definir en una operación el esqueleto de un algoritmo, delegando algunos pasos en las subclases; permite que las subclases redefinan ciertos pasos sin cambiar la estructura del algoritmo.
>
> — GoF, pág. 325 (traducción libre)

## En pocas palabras

Un método de la superclase fija el esqueleto de un algoritmo y llama a pasos abstractos (o redefinibles); las subclases implementan esos pasos sin cambiar la estructura general.

## Cuándo usarlo

- Implementar una sola vez las partes invariantes de un algoritmo y dejar que las subclases implementen las que varían.
- Factorizar el comportamiento común de varias subclases para evitar duplicar código.
- Controlar los puntos de extensión de las subclases (*hooks*).

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@TemplateMethodPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums; métodos | – |
| `@TemplateMethodPattern.AbstractClass` | Define el método plantilla y declara las operaciones primitivas. | clases, interfaces y enums | – |
| `@TemplateMethodPattern.ConcreteClass` | Implementa las operaciones primitivas. | clases, interfaces y enums | – |
| `@TemplateMethodPattern.TemplateMethod` | Se coloca en un MÉTODO: el método con el esqueleto del algoritmo (idealmente `final`). | métodos | – |
| `@TemplateMethodPattern.PrimitiveOperation` | Se coloca en un MÉTODO: cada paso que las subclases implementan o pueden redefinir (operaciones abstractas y *hooks*). | métodos | – |
| `@TemplateMethodPattern.PrimitiveMethod` | **Obsoleta** (nombre incorrecto): usa `PrimitiveOperation`. | métodos | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@TemplateMethodPattern`

A diferencia de la mayoría de anotaciones de patrón, `@TemplateMethodPattern` también puede ponerse sobre un **método**.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class TurnBasedGame {
    <<@AbstractClass>>
    +play(players) String
    #setUp(players)*
    #playTurn(player)*
    #isOver()* boolean
    #winner() String
  }
  class CountToTen { <<@ConcreteClass>> }
  TurnBasedGame <|-- CountToTen
```

Diagrama de estructura original (notación del GoF):

![TemplateMethodStructure](../../../src/main/java/org/jpatterns/gof/doc-files/TemplateMethodStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`TemplateMethodExampleTest.java`](../../../src/test/java/org/jpatterns/examples/templatemethod/TemplateMethodExampleTest.java).

```java
package org.jpatterns.examples.templatemethod;

import org.jpatterns.gof.TemplateMethodPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

@TemplateMethodPattern.AbstractClass
abstract class TurnBasedGame {
  final List<String> log = new ArrayList<String>();

  @TemplateMethodPattern.TemplateMethod(comment = "Fixed skeleton; final so subclasses cannot change it")
  public final String play(String... players) {
    setUp(players);
    int turn = 0;
    while (!isOver()) {
      playTurn(players[turn % players.length]);
      turn++;
    }
    return winner();
  }

  @TemplateMethodPattern.PrimitiveOperation
  protected abstract void setUp(String[] players);

  @TemplateMethodPattern.PrimitiveOperation
  protected abstract void playTurn(String player);

  @TemplateMethodPattern.PrimitiveOperation
  protected abstract boolean isOver();

  @TemplateMethodPattern.PrimitiveOperation(comment = "Hook: has a default implementation")
  protected String winner() { return "draw"; }
}

@TemplateMethodPattern.ConcreteClass
class CountToTen extends TurnBasedGame {
  private int counter;
  private String last;

  @TemplateMethodPattern.PrimitiveOperation
  protected void setUp(String[] players) { counter = 0; }

  @TemplateMethodPattern.PrimitiveOperation
  protected void playTurn(String player) {
    counter++;
    last = player;
    log.add(player + " says " + counter);
  }

  @TemplateMethodPattern.PrimitiveOperation
  protected boolean isOver() { return counter == 10; }

  @TemplateMethodPattern.PrimitiveOperation
  protected String winner() { return last; }
}

public class TemplateMethodExampleTest {
  @Test
  public void theSkeletonCallsTheSubclassSteps() {
    CountToTen game = new CountToTen();
    assertEquals("luis", game.play("ana", "luis"));
    assertEquals(10, game.log.size());
  }
}
```

## En Java y en Spring

- `java.io.InputStream.read(byte[], int, int)` llama al `read()` abstracto; `java.util.AbstractList` implementa casi toda `List` sobre `get` y `size`.
- Spring: `OncePerRequestFilter.doFilter(...)` es final y llama a tu `doFilterInternal(...)` (habitual en los filtros de autenticación JWT).
- El ciclo de vida de JUnit 4 (`@Before`, test, `@After`) y el `JdbcTemplate` de Spring (variante con callbacks).

## Errores frecuentes

- No declarar `final` el método plantilla: una subclase podría cambiar el esqueleto.
- Usar la obsoleta `@TemplateMethodPattern.PrimitiveMethod`.
- Confundirlo con Strategy: Template Method varía pasos mediante herencia (en compilación); Strategy varía el algoritmo completo mediante composición (en ejecución).

## Patrones relacionados

- [Factory Method (Método fábrica)](factory-method.md) (`@FactoryMethodPattern`)
- [Strategy (Estrategia)](strategy.md) (`@StrategyPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`TemplateMethodPattern.java`](../../../src/main/java/org/jpatterns/gof/TemplateMethodPattern.java)
- Tests originales de JPatterns que usan este patrón: [`TemplateMethodTest.java`](../../../src/test/java/org/jpatterns/gof/TemplateMethodTest.java)
- [Referencia rápida](../referencia-rapida.md#templatemethodpattern)

---

← Anterior: [Strategy (Estrategia)](strategy.md) · Siguiente: [Visitor (Visitante)](visitor.md) →
