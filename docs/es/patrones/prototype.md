# Prototype (Prototipo)

**Español** · [English](../../en/patterns/prototype.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Creacional |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@PrototypePattern` |

## Intención

> Especificar los tipos de objetos que se van a crear mediante una instancia prototípica, y crear objetos nuevos copiando dicho prototipo.
>
> — GoF, pág. 117 (traducción libre)

## En pocas palabras

Los objetos nuevos se crean *copiando* una instancia ya configurada (el prototipo) en lugar de hacer `new` de una clase concreta. Un registro de prototipos permite añadir nuevos tipos de objetos en tiempo de ejecución.

## Cuándo usarlo

- Las clases a instanciar se deciden en tiempo de ejecución.
- Crear un objeto desde cero es caro o complejo, y copiar uno ya configurado es más sencillo.
- Las instancias de una clase solo pueden tener unas pocas combinaciones de estado: guarda un prototipo por combinación.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@PrototypePattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@PrototypePattern.Prototype` | Declara la operación con la que se copia a sí mismo. | clases, interfaces y enums | – |
| `@PrototypePattern.ConcretePrototype` | Implementa la copia (constructor de copia, `clone()`, serialización...). | clases, interfaces y enums | – |
| `@PrototypePattern.Operation` | Se coloca en un MÉTODO: la operación de copia (`copy()`, `clone()`...). | métodos | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@PrototypePattern`

Usa `@PrototypePattern` sobre el cliente o el registro de prototipos (prototype manager), que no tiene anotación de rol propia.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class Piece {
    <<@Prototype>>
    +copy()* Piece
  }
  class Pawn {
    <<@ConcretePrototype>>
    +copy() Piece
  }
  class Knight {
    <<@ConcretePrototype>>
    +copy() Piece
  }
  class PieceCatalog {
    -prototypes Map
    +create(key, row, col) Piece
  }
  Piece <|-- Pawn
  Piece <|-- Knight
  PieceCatalog o--> Piece : prototypes
```

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`PrototypeExampleTest.java`](../../../src/test/java/org/jpatterns/examples/prototype/PrototypeExampleTest.java).

```java
package org.jpatterns.examples.prototype;

import org.jpatterns.gof.PrototypePattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;

@PrototypePattern.Prototype(comment = "Pieces are created by copying a configured instance")
abstract class Piece {
  String color;
  int row;
  int column;

  @PrototypePattern.Operation(comment = "The cloning operation")
  abstract Piece copy();

  Piece placedAt(int row, int column) {
    Piece p = copy();
    p.row = row;
    p.column = column;
    return p;
  }
}

@PrototypePattern.ConcretePrototype
class Pawn extends Piece {
  Pawn(String color) { this.color = color; }

  private Pawn(Pawn other) { // copy constructor
    this.color = other.color;
    this.row = other.row;
    this.column = other.column;
  }

  @PrototypePattern.Operation
  Piece copy() { return new Pawn(this); }
}

@PrototypePattern.ConcretePrototype
class Knight extends Piece {
  Knight(String color) { this.color = color; }

  private Knight(Knight other) {
    this.color = other.color;
    this.row = other.row;
    this.column = other.column;
  }

  @PrototypePattern.Operation
  Piece copy() { return new Knight(this); }
}

// Client with a registry of prototypes ("prototype manager").
class PieceCatalog {
  private final Map<String, Piece> prototypes = new HashMap<String, Piece>();

  PieceCatalog() {
    prototypes.put("white-pawn", new Pawn("white"));
    prototypes.put("black-knight", new Knight("black"));
  }

  Piece create(String key, int row, int column) {
    return prototypes.get(key).placedAt(row, column);
  }
}

public class PrototypeExampleTest {
  @Test
  public void newPiecesAreCopiesOfThePrototype() {
    PieceCatalog catalog = new PieceCatalog();
    Piece a = catalog.create("white-pawn", 1, 0);
    Piece b = catalog.create("white-pawn", 1, 1);
    assertNotSame(a, b);
    assertEquals("white", b.color);
    assertEquals(1, b.column);
  }
}
```

## En Java y en Spring

- `Object.clone()` + `Cloneable` (con sus problemas conocidos: copias superficiales, excepción comprobada).
- Constructores de copia y factorías de copia (`new ArrayList<>(otra)`), normalmente preferibles a `clone()`.
- Ojo: el `@Scope("prototype")` de Spring solo significa *un bean nuevo cada vez*; no copia ninguna instancia, así que no es este patrón.

## Errores frecuentes

- Copias superficiales que comparten campos mutables (listas, arrays) entre el prototipo y sus copias.
- Poner `@PrototypePattern.Operation` en una clase: solo compila sobre métodos.
- Anotar como patrón Prototype los beans de Spring con ámbito prototype.

## Patrones relacionados

- [Abstract Factory (Fábrica abstracta)](abstract-factory.md) (`@AbstractFactoryPattern`)
- [Composite (Compuesto)](composite.md) (`@CompositePattern`)
- [Decorator (Decorador)](decorator.md) (`@DecoratorPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`PrototypePattern.java`](../../../src/main/java/org/jpatterns/gof/PrototypePattern.java)
- [Referencia rápida](../referencia-rapida.md#prototypepattern)

---

← Anterior: [Factory Method (Método fábrica)](factory-method.md) · Siguiente: [Singleton (Instancia única)](singleton.md) →
