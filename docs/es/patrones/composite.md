# Composite (Compuesto)

**Español** · [English](../../en/patterns/composite.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Estructural |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@CompositePattern` |

## Intención

> Componer objetos en estructuras de árbol para representar jerarquías parte-todo, permitiendo a los clientes tratar de manera uniforme los objetos individuales y las composiciones.
>
> — GoF, pág. 163 (traducción libre)

## En pocas palabras

Los objetos se organizan en un árbol en el que un grupo (compuesto) y un elemento individual (hoja) comparten la misma interfaz, de modo que los clientes los tratan exactamente igual, de forma recursiva.

## Cuándo usarlo

- Quieres representar jerarquías parte-todo (torneos formados por rondas formadas por partidas, menús, sistemas de ficheros...).
- Quieres que los clientes ignoren la diferencia entre composiciones y objetos individuales.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@CompositePattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@CompositePattern.Component` | Interfaz (o clase abstracta) común a hojas y compuestos. | clases, interfaces y enums | – |
| `@CompositePattern.Leaf` | Elemento sin hijos; implementa las operaciones directamente. | clases, interfaces y enums | – |
| `@CompositePattern.Composite` | Elemento con hijos (otros Component); implementa las operaciones delegando en sus hijos. | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@CompositePattern`

Usa las tres anotaciones de rol; `@CompositePattern` puede marcar al cliente que construye o recorre el árbol.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class Competition {
    <<@Component>>
    +pointsOf(player) int
  }
  class SingleMatch { <<@Leaf>> }
  class Tournament {
    <<@Composite>>
    -children List~Competition~
    +add(c) Tournament
  }
  Competition <|.. SingleMatch
  Competition <|.. Tournament
  Tournament o--> "*" Competition : children
```

Diagrama de estructura original (notación del GoF):

![CompositeStructure](../../../src/main/java/org/jpatterns/gof/doc-files/CompositeStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`CompositeExampleTest.java`](../../../src/test/java/org/jpatterns/examples/composite/CompositeExampleTest.java).

```java
package org.jpatterns.examples.composite;

import org.jpatterns.gof.CompositePattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

@CompositePattern.Component(participants = {SingleMatch.class, Tournament.class})
interface Competition {
  int pointsOf(String player);
}

@CompositePattern.Leaf
class SingleMatch implements Competition {
  private final String winner;

  SingleMatch(String winner) { this.winner = winner; }

  public int pointsOf(String player) { return winner.equals(player) ? 3 : 0; }
}

@CompositePattern.Composite(comment = "A tournament (or a round) is made of other competitions")
class Tournament implements Competition {
  private final List<Competition> children = new ArrayList<Competition>();

  Tournament add(Competition c) {
    children.add(c);
    return this;
  }

  public int pointsOf(String player) {
    int total = 0;
    for (Competition c : children) {
      total += c.pointsOf(player); // uniform treatment of leaves and composites
    }
    return total;
  }
}

public class CompositeExampleTest {
  @Test
  public void clientsTreatLeavesAndCompositesUniformly() {
    Competition round1 = new Tournament().add(new SingleMatch("ana")).add(new SingleMatch("luis"));
    Competition round2 = new Tournament().add(new SingleMatch("ana"));
    Competition league = new Tournament().add(round1).add(round2);
    assertEquals(6, league.pointsOf("ana"));
    assertEquals(3, league.pointsOf("luis"));
  }
}
```

## En Java y en Spring

- AWT/Swing: `java.awt.Container` es un `Component` que contiene otros `Component`.
- El árbol DOM de una página HTML, y el árbol de componentes React del frontend de DP1, siguen la misma idea.
- JPA: una entidad con una relación `@OneToMany` hacia su propio tipo (p. ej. una categoría con subcategorías).

## Errores frecuentes

- Una clase que simplemente tiene una lista de objetos no es un Composite: el contenedor debe compartir la interfaz de sus elementos.
- Poner los métodos de gestión de hijos (`add`, `remove`) en el Component obliga a las hojas a implementarlos; el GoF discute este compromiso entre transparencia y seguridad. Explica tu elección en `comment`.

## Patrones relacionados

- [Chain of Responsibility (Cadena de responsabilidad)](chain-of-responsibility.md) (`@ChainOfResponsibilityPattern`)
- [Decorator (Decorador)](decorator.md) (`@DecoratorPattern`)
- [Flyweight (Peso ligero)](flyweight.md) (`@FlyweightPattern`)
- [Iterator (Iterador)](iterator.md) (`@IteratorPattern`)
- [Visitor (Visitante)](visitor.md) (`@VisitorPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`CompositePattern.java`](../../../src/main/java/org/jpatterns/gof/CompositePattern.java)
- Tests originales de JPatterns que usan este patrón: [`CompositeTest.java`](../../../src/test/java/org/jpatterns/gof/CompositeTest.java)
- [Referencia rápida](../referencia-rapida.md#compositepattern)

---

← Anterior: [Bridge (Puente)](bridge.md) · Siguiente: [Decorator (Decorador)](decorator.md) →
