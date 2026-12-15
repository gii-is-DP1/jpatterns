# Abstract Factory (Fábrica abstracta)

**Español** · [English](../../en/patterns/abstract-factory.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Creacional |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@AbstractFactoryPattern` |
| **También conocido como** | Kit |

## Intención

> Ofrecer una interfaz para crear familias de objetos relacionados o dependientes entre sí sin indicar cuáles son sus clases concretas.
>
> — GoF, pág. 87 (traducción libre)

## En pocas palabras

Un objeto fábrica crea una *familia* completa de objetos relacionados (por ejemplo, un tablero y sus piezas), de modo que el cliente nunca instancia clases concretas y no puede mezclar por error productos de familias distintas.

## Cuándo usarlo

- El sistema debe ser independiente de cómo se crean y representan sus productos.
- Se configura con una de varias familias de productos (temas, plataformas, proveedores...).
- Los productos de una familia están pensados para usarse juntos y quieres garantizarlo.
- Quieres ofrecer una biblioteca de productos mostrando solo sus interfaces.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@AbstractFactoryPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@AbstractFactoryPattern.AbstractFactory` | Interfaz (o clase abstracta) que declara un método de creación por cada tipo de producto. | clases, interfaces y enums | – |
| `@AbstractFactoryPattern.ConcreteFactory` | Implementa los métodos de creación para UNA familia de productos. | clases, interfaces y enums | – |
| `@AbstractFactoryPattern.AbstractProduct` | Interfaz de un tipo de producto (p. ej. Board, Piece). | clases, interfaces y enums | – |
| `@AbstractFactoryPattern.ConcreteProduct` | Producto creado por una fábrica concreta; pertenece a una familia. | clases, interfaces y enums | – |
| `@AbstractFactoryPattern.FactoryMethod` | Se coloca en un MÉTODO: cada método de creación de las fábricas. Es el único rol de este patrón que va en métodos. | métodos | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@AbstractFactoryPattern`

Usa `@AbstractFactoryPattern` sobre un tipo solo cuando una clase representa el patrón completo y las anotaciones de rol no aportarían nada; normalmente es preferible anotar los roles.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class GameSetFactory {
    <<@AbstractFactory>>
    +createBoard() Board
    +createPiece() Piece
  }
  class ClassicSetFactory { <<@ConcreteFactory>> }
  class TravelSetFactory { <<@ConcreteFactory>> }
  class Board { <<@AbstractProduct>> }
  class Piece { <<@AbstractProduct>> }
  class WoodenBoard { <<@ConcreteProduct>> }
  class WoodenPiece { <<@ConcreteProduct>> }
  class MagneticTravelBoard { <<@ConcreteProduct>> }
  class MagneticPiece { <<@ConcreteProduct>> }
  GameSetFactory <|.. ClassicSetFactory
  GameSetFactory <|.. TravelSetFactory
  Board <|.. WoodenBoard
  Board <|.. MagneticTravelBoard
  Piece <|.. WoodenPiece
  Piece <|.. MagneticPiece
  ClassicSetFactory ..> WoodenBoard : creates
  ClassicSetFactory ..> WoodenPiece : creates
  TravelSetFactory ..> MagneticTravelBoard : creates
  TravelSetFactory ..> MagneticPiece : creates
```

Diagrama de estructura original (notación del GoF):

![AbstractFactoryStructure](../../../src/main/java/org/jpatterns/gof/doc-files/AbstractFactoryStructure.gif)

![AbstractFactoryUserViewStructure](../../../src/main/java/org/jpatterns/gof/doc-files/AbstractFactoryUserViewStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`AbstractFactoryExampleTest.java`](../../../src/test/java/org/jpatterns/examples/abstractfactory/AbstractFactoryExampleTest.java).

```java
package org.jpatterns.examples.abstractfactory;

import org.jpatterns.gof.AbstractFactoryPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

@AbstractFactoryPattern.AbstractProduct
interface Board {
  int size();
}

@AbstractFactoryPattern.AbstractProduct
interface Piece {
  String material();
}

@AbstractFactoryPattern.ConcreteProduct
class WoodenBoard implements Board {
  public int size() { return 8; }
}

@AbstractFactoryPattern.ConcreteProduct
class WoodenPiece implements Piece {
  public String material() { return "wood"; }
}

@AbstractFactoryPattern.ConcreteProduct
class MagneticTravelBoard implements Board {
  public int size() { return 6; }
}

@AbstractFactoryPattern.ConcreteProduct
class MagneticPiece implements Piece {
  public String material() { return "magnet"; }
}

@AbstractFactoryPattern.AbstractFactory(
    participants = {Board.class, Piece.class},
    comment = "Every factory creates a consistent family: board + pieces")
interface GameSetFactory {
  @AbstractFactoryPattern.FactoryMethod
  Board createBoard();

  @AbstractFactoryPattern.FactoryMethod
  Piece createPiece();
}

@AbstractFactoryPattern.ConcreteFactory(participants = {WoodenBoard.class, WoodenPiece.class})
class ClassicSetFactory implements GameSetFactory {
  @AbstractFactoryPattern.FactoryMethod
  public Board createBoard() { return new WoodenBoard(); }

  @AbstractFactoryPattern.FactoryMethod
  public Piece createPiece() { return new WoodenPiece(); }
}

@AbstractFactoryPattern.ConcreteFactory(participants = {MagneticTravelBoard.class, MagneticPiece.class})
class TravelSetFactory implements GameSetFactory {
  @AbstractFactoryPattern.FactoryMethod
  public Board createBoard() { return new MagneticTravelBoard(); }

  @AbstractFactoryPattern.FactoryMethod
  public Piece createPiece() { return new MagneticPiece(); }
}

public class AbstractFactoryExampleTest {
  // The client only knows the abstract factory and the abstract products.
  private String describe(GameSetFactory factory) {
    return factory.createBoard().size() + "x" + factory.createPiece().material();
  }

  @Test
  public void eachFactoryCreatesAConsistentFamily() {
    assertEquals("8xwood", describe(new ClassicSetFactory()));
    assertEquals("6xmagnet", describe(new TravelSetFactory()));
  }
}
```

## En Java y en Spring

- JDK: `javax.xml.parsers.DocumentBuilderFactory` y `javax.xml.transform.TransformerFactory` devuelven implementaciones elegidas en tiempo de ejecución.
- JDBC: una `java.sql.Connection` crea objetos `Statement`, `PreparedStatement`... que pertenecen todos al mismo driver (familia).
- Spring: rara vez se escribe a mano; inyectar una `@Configuration` o un perfil distinto que aporta un conjunto coherente de beans consigue lo mismo.

## Errores frecuentes

- Confundirlo con Factory Method: Abstract Factory es un *objeto* que crea varios productos relacionados; Factory Method es *un método* que redefinen las subclases.
- Poner `@AbstractFactoryPattern.FactoryMethod` en una clase: solo compila sobre métodos.
- Añadir un nuevo tipo de producto obliga a cambiar la interfaz AbstractFactory y todas las ConcreteFactory: indícalo en `comment` si es una limitación asumida.

## Patrones relacionados

- [Factory Method (Método fábrica)](factory-method.md) (`@FactoryMethodPattern`)
- [Prototype (Prototipo)](prototype.md) (`@PrototypePattern`)
- [Singleton (Instancia única)](singleton.md) (`@SingletonPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`AbstractFactoryPattern.java`](../../../src/main/java/org/jpatterns/gof/AbstractFactoryPattern.java)
- Tests originales de JPatterns que usan este patrón: [`AbstractFactoryTest.java`](../../../src/test/java/org/jpatterns/gof/AbstractFactoryTest.java)
- [Referencia rápida](../referencia-rapida.md#abstractfactorypattern)

---

Siguiente: [Builder (Constructor)](builder.md) →
