# Flyweight (Peso ligero)

**Español** · [English](../../en/patterns/flyweight.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Estructural |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@FlyweightPattern` |

## Intención

> Usar la compartición para dar soporte de forma eficiente a un gran número de objetos de grano fino.
>
> — GoF, pág. 195 (traducción libre)

## En pocas palabras

Cuando hay una enorme cantidad de objetos pequeños parecidos, compártelos: guarda el estado *intrínseco* (idéntico en muchos usos) en un objeto compartido e inmutable, y pasa el estado *extrínseco* (posición, propietario...) como parámetro.

## Cuándo usarlo

- La aplicación usa un gran número de objetos y el coste de almacenarlos es alto.
- La mayor parte del estado de los objetos puede hacerse extrínseco.
- La identidad de los objetos no importa a la aplicación (los objetos compartidos serán `==`).

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@FlyweightPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@FlyweightPattern.Flyweight` | Interfaz a través de la cual los flyweights reciben el estado extrínseco. | clases, interfaces y enums | – |
| `@FlyweightPattern.ConcreteFlyweight` | Objeto compartido; solo guarda estado intrínseco y debe ser inmutable. | clases, interfaces y enums | – |
| `@FlyweightPattern.UnsharedConcreteFlyweight` | Implementa la interfaz Flyweight pero no se comparte (puede guardar estado extrínseco o contener flyweights). | clases, interfaces y enums | – |
| `@FlyweightPattern.FlyweightFactory` | Crea y gestiona el conjunto (pool) de flyweights, devolviendo la instancia existente si ya la hay. | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@FlyweightPattern`

Usa las anotaciones de rol; `@FlyweightPattern` puede marcar al cliente que calcula el estado extrínseco.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class SpriteFactory {
    <<@FlyweightFactory>>
    -pool Map
    +get(kind, color) PieceSprite
  }
  class PieceSprite {
    <<@Flyweight>>
    +render(row, column) String
  }
  class SharedPieceSprite {
    <<@ConcreteFlyweight>>
    -kind String
    -color String
  }
  class PlacedPiece { <<@UnsharedConcreteFlyweight>> }
  SpriteFactory o--> "*" PieceSprite : pool
  PieceSprite <|.. SharedPieceSprite
  PieceSprite <|.. PlacedPiece
  PlacedPiece o--> PieceSprite
```

Diagrama de estructura original (notación del GoF):

![FlyweightStructure](../../../src/main/java/org/jpatterns/gof/doc-files/FlyweightStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`FlyweightExampleTest.java`](../../../src/test/java/org/jpatterns/examples/flyweight/FlyweightExampleTest.java).

```java
package org.jpatterns.examples.flyweight;

import org.jpatterns.gof.FlyweightPattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

@FlyweightPattern.Flyweight(comment = "Operations receive the extrinsic state as parameters")
interface PieceSprite {
  String render(int row, int column);
}

@FlyweightPattern.ConcreteFlyweight(comment = "Intrinsic (shared, immutable) state: kind and color")
final class SharedPieceSprite implements PieceSprite {
  private final String kind;
  private final String color;

  SharedPieceSprite(String kind, String color) {
    this.kind = kind;
    this.color = color;
  }

  public String render(int row, int column) {
    return color + " " + kind + " at " + row + "," + column;
  }
}

@FlyweightPattern.UnsharedConcreteFlyweight(comment = "Holds extrinsic state and is never shared")
class PlacedPiece implements PieceSprite {
  private final PieceSprite sprite;

  PlacedPiece(PieceSprite sprite) { this.sprite = sprite; }

  public String render(int row, int column) { return "[" + sprite.render(row, column) + "]"; }
}

@FlyweightPattern.FlyweightFactory(participants = SharedPieceSprite.class)
class SpriteFactory {
  private final Map<String, PieceSprite> pool = new HashMap<String, PieceSprite>();

  PieceSprite get(String kind, String color) {
    String key = kind + "/" + color;
    PieceSprite sprite = pool.get(key);
    if (sprite == null) {
      sprite = new SharedPieceSprite(kind, color);
      pool.put(key, sprite);
    }
    return sprite;
  }

  int poolSize() { return pool.size(); }
}

public class FlyweightExampleTest {
  @Test
  public void identicalPiecesShareOneObject() {
    SpriteFactory factory = new SpriteFactory();
    for (int column = 0; column < 8; column++) {
      factory.get("pawn", "white").render(1, column);
      factory.get("pawn", "black").render(6, column);
    }
    assertEquals(2, factory.poolSize()); // 16 pawns, only 2 objects
    assertSame(factory.get("pawn", "white"), factory.get("pawn", "white"));
    assertEquals("[white pawn at 1,3]", new PlacedPiece(factory.get("pawn", "white")).render(1, 3));
  }
}
```

## En Java y en Spring

- `Integer.valueOf(int)` devuelve instancias cacheadas para -128..127; también `Boolean.valueOf` y `Character.valueOf`.
- `String.intern()` y el pool de literales de cadena.
- En un juego: los sprites o tipos de pieza compartidos por todas las piezas del tablero.

## Errores frecuentes

- Flyweights mutables: cambiar un objeto compartido lo cambia para todos los que lo usan.
- Usar `==` o `equals` sin entender la compartición (la clásica sorpresa de `Integer` con 127/128).
- Aplicarlo sin un problema real de memoria: añade complejidad.

## Patrones relacionados

- [Composite (Compuesto)](composite.md) (`@CompositePattern`)
- [State (Estado)](state.md) (`@StatePattern`)
- [Strategy (Estrategia)](strategy.md) (`@StrategyPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`FlyweightPattern.java`](../../../src/main/java/org/jpatterns/gof/FlyweightPattern.java)
- Tests originales de JPatterns que usan este patrón: [`FlyweightTest.java`](../../../src/test/java/org/jpatterns/gof/FlyweightTest.java)
- [Referencia rápida](../referencia-rapida.md#flyweightpattern)

---

← Anterior: [Facade (Fachada)](facade.md) · Siguiente: [Proxy (Apoderado)](proxy.md) →
