# Factory Method (Método fábrica)

**Español** · [English](../../en/patterns/factory-method.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Creacional |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@FactoryMethodPattern` |
| **También conocido como** | Virtual Constructor |

## Intención

> Definir una interfaz para crear un objeto, pero dejar que sean las subclases quienes decidan qué clase instanciar; así una clase delega la instanciación en sus subclases.
>
> — GoF, pág. 107 (traducción libre)

## En pocas palabras

Una clase declara un método de creación y deja que sus *subclases* decidan qué clase concreta instanciar. El resto de la clase trabaja con el producto a través de su interfaz.

## Cuándo usarlo

- Una clase no puede prever la clase de los objetos que debe crear.
- Una clase quiere que sean sus subclases quienes especifiquen los objetos que crea.
- Quieres concentrar en un único sitio el conocimiento de qué subclase auxiliar se usa.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@FactoryMethodPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@FactoryMethodPattern.Creator` | Declara el método fábrica (normalmente abstracto o con implementación por defecto) y usa el producto que devuelve. | clases, interfaces y enums | – |
| `@FactoryMethodPattern.ConcreteCreator` | Redefine el método fábrica para devolver un producto concreto. | clases, interfaces y enums | – |
| `@FactoryMethodPattern.Product` | Interfaz de los objetos que crea el método fábrica. | clases, interfaces y enums | – |
| `@FactoryMethodPattern.ConcreteProduct` | Implementación que devuelve un creador concreto. | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@FactoryMethodPattern`

Todos los roles van en tipos; no hay anotación de método para el propio método fábrica, así que nómbralo en el `comment` de `@FactoryMethodPattern.Creator`.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class Game {
    <<@Creator>>
    #createBoard()* Board
    +start() String
  }
  class ChessGame { <<@ConcreteCreator>> }
  class CheckersGame { <<@ConcreteCreator>> }
  class Board { <<@Product>> }
  class ChessBoard { <<@ConcreteProduct>> }
  class CheckersBoard { <<@ConcreteProduct>> }
  Game <|-- ChessGame
  Game <|-- CheckersGame
  Board <|.. ChessBoard
  Board <|.. CheckersBoard
  Game ..> Board : uses
  ChessGame ..> ChessBoard : creates
  CheckersGame ..> CheckersBoard : creates
```

Diagrama de estructura original (notación del GoF):

![FactoryMethodStructure](../../../src/main/java/org/jpatterns/gof/doc-files/FactoryMethodStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`FactoryMethodExampleTest.java`](../../../src/test/java/org/jpatterns/examples/factorymethod/FactoryMethodExampleTest.java).

```java
package org.jpatterns.examples.factorymethod;

import org.jpatterns.gof.FactoryMethodPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

@FactoryMethodPattern.Product
interface Board {
  int squares();
}

@FactoryMethodPattern.ConcreteProduct
class ChessBoard implements Board {
  public int squares() { return 64; }
}

@FactoryMethodPattern.ConcreteProduct
class CheckersBoard implements Board {
  public int squares() { return 100; } // international draughts
}

@FactoryMethodPattern.Creator(
    participants = Board.class,
    comment = "createBoard() is the factory method; start() uses it")
abstract class Game {
  // The factory method: subclasses decide which Board to instantiate.
  protected abstract Board createBoard();

  public String start() {
    Board board = createBoard();
    return getClass().getSimpleName() + " on " + board.squares() + " squares";
  }
}

@FactoryMethodPattern.ConcreteCreator(participants = ChessBoard.class)
class ChessGame extends Game {
  protected Board createBoard() { return new ChessBoard(); }
}

@FactoryMethodPattern.ConcreteCreator(participants = CheckersBoard.class)
class CheckersGame extends Game {
  protected Board createBoard() { return new CheckersBoard(); }
}

public class FactoryMethodExampleTest {
  @Test
  public void subclassesDecideWhichProductIsCreated() {
    assertEquals("ChessGame on 64 squares", new ChessGame().start());
    assertEquals("CheckersGame on 100 squares", new CheckersGame().start());
  }
}
```

## En Java y en Spring

- `Iterable.iterator()`: cada colección decide qué `Iterator` crear (el GoF cita este caso).
- No hay que confundirlo con los *métodos factoría estáticos* como `List.of(...)`, `Integer.valueOf(...)` o `Calendar.getInstance()`: son útiles, pero no son este patrón GoF (ninguna subclase decide nada).

## Errores frecuentes

- Anotar como Factory Method un método de creación `static`: no hay polimorfismo, así que no es el patrón GoF.
- Usar `@AbstractFactoryPattern.FactoryMethod` para marcar el método: esa anotación pertenece a Abstract Factory.
- Un Creator cuya única responsabilidad es crear objetos probablemente sea una Abstract Factory o una factoría simple.

## Patrones relacionados

- [Abstract Factory (Fábrica abstracta)](abstract-factory.md) (`@AbstractFactoryPattern`)
- [Template Method (Método plantilla)](template-method.md) (`@TemplateMethodPattern`)
- [Prototype (Prototipo)](prototype.md) (`@PrototypePattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`FactoryMethodPattern.java`](../../../src/main/java/org/jpatterns/gof/FactoryMethodPattern.java)
- Tests originales de JPatterns que usan este patrón: [`FactoryMethodTest.java`](../../../src/test/java/org/jpatterns/gof/FactoryMethodTest.java)
- [Referencia rápida](../referencia-rapida.md#factorymethodpattern)

---

← Anterior: [Builder (Constructor)](builder.md) · Siguiente: [Prototype (Prototipo)](prototype.md) →
