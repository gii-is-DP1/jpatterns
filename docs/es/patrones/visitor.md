# Visitor (Visitante)

**Español** · [English](../../en/patterns/visitor.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | De comportamiento |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@VisitorPattern` |

## Intención

> Representar una operación que se realiza sobre los elementos de una estructura de objetos; permite definir una nueva operación sin cambiar las clases de los elementos sobre los que opera.
>
> — GoF, pág. 331 (traducción libre)

## En pocas palabras

Las operaciones sobre una jerarquía de clases estable se trasladan a clases visitante separadas. Cada elemento *acepta* un visitante y llama al método de visita de su propio tipo (doble despacho), de modo que se pueden añadir operaciones nuevas sin tocar los elementos.

## Cuándo usarlo

- Una estructura de objetos contiene muchas clases con interfaces distintas y quieres realizar operaciones que dependen de sus clases concretas.
- Hay que realizar muchas operaciones no relacionadas y no quieres contaminar las clases de los elementos.
- Las clases de los elementos cambian poco, pero se añaden operaciones nuevas a menudo.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@VisitorPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@VisitorPattern.Visitor` | Declara una operación de visita por cada clase de elemento concreta. | clases, interfaces y enums | – |
| `@VisitorPattern.ConcreteVisitor` | Implementa una operación para todos los elementos (valor, dibujado, exportación...). | clases, interfaces y enums | – |
| `@VisitorPattern.Element` | Declara `accept(visitante)`. | clases, interfaces y enums | – |
| `@VisitorPattern.ConcreteElement` | Implementa `accept` llamando al método de visita de su propio tipo. | clases, interfaces y enums | – |
| `@VisitorPattern.ObjectStructure` | Contiene los elementos y permite que un visitante los recorra (colección, compuesto...). | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@VisitorPattern`

`@VisitorPattern` puede marcar al cliente que aplica los visitantes.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class ChessPiece {
    <<@Element>>
    +accept(visitor) R
  }
  class Queen { <<@ConcreteElement>> }
  class Rook { <<@ConcreteElement>> }
  class Pawn { <<@ConcreteElement>> }
  class PieceVisitor {
    <<@Visitor>>
    +visitQueen(q) R
    +visitRook(r) R
    +visitPawn(p) R
  }
  class MaterialValue { <<@ConcreteVisitor>> }
  class Notation { <<@ConcreteVisitor>> }
  class Army { <<@ObjectStructure>> }
  ChessPiece <|.. Queen
  ChessPiece <|.. Rook
  ChessPiece <|.. Pawn
  PieceVisitor <|.. MaterialValue
  PieceVisitor <|.. Notation
  Army o--> "*" ChessPiece
```

Diagrama de estructura original (notación del GoF):

![VisitorStructure](../../../src/main/java/org/jpatterns/gof/doc-files/VisitorStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`VisitorExampleTest.java`](../../../src/test/java/org/jpatterns/examples/visitor/VisitorExampleTest.java).

```java
package org.jpatterns.examples.visitor;

import org.jpatterns.gof.VisitorPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

@VisitorPattern.Element
interface ChessPiece {
  <R> R accept(PieceVisitor<R> visitor);
}

@VisitorPattern.ConcreteElement
class Queen implements ChessPiece {
  public <R> R accept(PieceVisitor<R> v) { return v.visitQueen(this); }
}

@VisitorPattern.ConcreteElement
class Rook implements ChessPiece {
  public <R> R accept(PieceVisitor<R> v) { return v.visitRook(this); }
}

@VisitorPattern.ConcreteElement
class Pawn implements ChessPiece {
  public <R> R accept(PieceVisitor<R> v) { return v.visitPawn(this); }
}

@VisitorPattern.Visitor(comment = "One visit method per concrete element (double dispatch)")
interface PieceVisitor<R> {
  R visitQueen(Queen q);
  R visitRook(Rook r);
  R visitPawn(Pawn p);
}

@VisitorPattern.ConcreteVisitor(comment = "New operation added without touching the pieces")
class MaterialValue implements PieceVisitor<Integer> {
  public Integer visitQueen(Queen q) { return 9; }
  public Integer visitRook(Rook r) { return 5; }
  public Integer visitPawn(Pawn p) { return 1; }
}

@VisitorPattern.ConcreteVisitor
class Notation implements PieceVisitor<String> {
  public String visitQueen(Queen q) { return "Q"; }
  public String visitRook(Rook r) { return "R"; }
  public String visitPawn(Pawn p) { return ""; }
}

@VisitorPattern.ObjectStructure(comment = "Lets a visitor go over all its elements")
class Army {
  private final List<ChessPiece> pieces = new ArrayList<ChessPiece>();

  Army add(ChessPiece p) {
    pieces.add(p);
    return this;
  }

  int totalValue() {
    int total = 0;
    MaterialValue value = new MaterialValue();
    for (ChessPiece p : pieces) {
      total += p.accept(value);
    }
    return total;
  }
}

public class VisitorExampleTest {
  @Test
  public void visitorsAddOperationsToAStableHierarchy() {
    Army army = new Army().add(new Queen()).add(new Rook()).add(new Pawn()).add(new Pawn());
    assertEquals(16, army.totalValue());
    assertEquals("R", new Rook().accept(new Notation()));
  }
}
```

## En Java y en Spring

- `java.nio.file.FileVisitor` con `Files.walkFileTree(...)`.
- `javax.lang.model.element.ElementVisitor` (procesadores de anotaciones) y los visitantes de compiladores y bibliotecas de AST.
- Desde Java 21, las interfaces `sealed` con `switch` con patrones son una alternativa a Visitor.

## Errores frecuentes

- Usar cadenas de `instanceof` dentro del visitante en lugar del doble despacho.
- Aplicarlo a una jerarquía que cambia a menudo: cada nueva clase de elemento obliga a cambiar todos los visitantes.

## Patrones relacionados

- [Composite (Compuesto)](composite.md) (`@CompositePattern`)
- [Interpreter (Intérprete)](interpreter.md) (`@InterpreterPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`VisitorPattern.java`](../../../src/main/java/org/jpatterns/gof/VisitorPattern.java)
- [Referencia rápida](../referencia-rapida.md#visitorpattern)

---

← Anterior: [Template Method (Método plantilla)](template-method.md) · Siguiente: [Business Delegate (Delegado de negocio)](business-delegate.md) →
