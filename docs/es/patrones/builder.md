# Builder (Constructor)

**Español** · [English](../../en/patterns/builder.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Creacional |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@BuilderPattern` |

## Intención

> Separar la construcción de un objeto complejo de su representación, para que un mismo proceso de construcción pueda crear representaciones diferentes.
>
> — GoF, pág. 97 (traducción libre)

## En pocas palabras

Un builder ensambla un objeto complejo paso a paso; un director conoce el *orden* de los pasos, de forma que el mismo proceso de construcción produce representaciones o configuraciones distintas.

## Cuándo usarlo

- El algoritmo de creación debe ser independiente de las partes del objeto y de cómo se ensamblan.
- La construcción debe permitir representaciones distintas del objeto.
- Un constructor necesitaría muchos parámetros (opcionales) o el objeto debe validarse antes de usarse.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@BuilderPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@BuilderPattern.Director` | Construye el producto llamando a los pasos del builder en un orden determinado (p. ej. quickMatch(), rankedMatch()). | clases, interfaces y enums | – |
| `@BuilderPattern.Builder` | Interfaz (o clase abstracta) que declara los pasos de construcción. | clases, interfaces y enums | – |
| `@BuilderPattern.ConcreteBuilder` | Implementa los pasos, guarda el producto parcial y devuelve el resultado (build()/getResult()). | clases, interfaces y enums | – |
| `@BuilderPattern.Product` | El objeto complejo que se está construyendo. | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@BuilderPattern`

Usa `@BuilderPattern` sobre un tipo para el idioma habitual de *builder fluido* (clase anidada estática `Builder` sin director) si no quieres anotar cada rol.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class MatchDirector {
    <<@Director>>
    +quickMatch(host) Match
    +rankedMatch(host) Match
  }
  class MatchBuilder {
    <<@Builder>>
    +reset() MatchBuilder
    +maxPlayers(n) MatchBuilder
    +addPlayer(name) MatchBuilder
    +build() Match
  }
  class StandardMatchBuilder { <<@ConcreteBuilder>> }
  class Match { <<@Product>> }
  MatchDirector o--> MatchBuilder
  MatchBuilder <|.. StandardMatchBuilder
  StandardMatchBuilder ..> Match : builds
```

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`BuilderExampleTest.java`](../../../src/test/java/org/jpatterns/examples/builder/BuilderExampleTest.java).

```java
package org.jpatterns.examples.builder;

import org.jpatterns.gof.BuilderPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@BuilderPattern.Product(comment = "Complex object with many optional parts")
class Match {
  final List<String> players = new ArrayList<String>();
  int maxPlayers;
  int turnSeconds;
  boolean ranked;
}

@BuilderPattern.Builder(participants = {Match.class, MatchDirector.class})
interface MatchBuilder {
  MatchBuilder reset();
  MatchBuilder maxPlayers(int n);
  MatchBuilder turnSeconds(int s);
  MatchBuilder ranked(boolean ranked);
  MatchBuilder addPlayer(String name);
  Match build();
}

@BuilderPattern.ConcreteBuilder
class StandardMatchBuilder implements MatchBuilder {
  private Match match = new Match();

  public MatchBuilder reset() { match = new Match(); return this; }
  public MatchBuilder maxPlayers(int n) { match.maxPlayers = n; return this; }
  public MatchBuilder turnSeconds(int s) { match.turnSeconds = s; return this; }
  public MatchBuilder ranked(boolean r) { match.ranked = r; return this; }

  public MatchBuilder addPlayer(String name) {
    if (match.players.size() == match.maxPlayers) {
      throw new IllegalStateException("Match is full");
    }
    match.players.add(name);
    return this;
  }

  public Match build() {
    Match result = match;
    reset();
    return result;
  }
}

@BuilderPattern.Director(comment = "Knows the construction steps of each kind of match")
class MatchDirector {
  private final MatchBuilder builder;

  MatchDirector(MatchBuilder builder) { this.builder = builder; }

  Match quickMatch(String host) {
    return builder.reset().maxPlayers(2).turnSeconds(30).ranked(false)
        .addPlayer(host).build();
  }

  Match rankedMatch(String host) {
    return builder.reset().maxPlayers(4).turnSeconds(90).ranked(true)
        .addPlayer(host).build();
  }
}

public class BuilderExampleTest {
  @Test
  public void directorBuildsDifferentRepresentationsWithTheSameSteps() {
    MatchDirector director = new MatchDirector(new StandardMatchBuilder());
    Match quick = director.quickMatch("ana");
    Match ranked = director.rankedMatch("luis");
    assertEquals(2, quick.maxPlayers);
    assertTrue(ranked.ranked);
    assertEquals("luis", ranked.players.get(0));
  }
}
```

## En Java y en Spring

- JDK: `StringBuilder`, `Stream.builder()`, `java.net.http.HttpRequest.newBuilder()` (Java 11+), `Locale.Builder`.
- Spring: `ResponseEntity.status(...).header(...).body(...)`, `UriComponentsBuilder`, `MockMvcRequestBuilders` en los tests.
- El `@Builder` de Lombok genera un builder fluido (sin director).

## Errores frecuentes

- Llamar "builder" a cualquier clase con setters: la clave es separar el proceso de construcción del producto.
- Olvidar reiniciar el builder tras `build()`, de modo que dos productos comparten estado.
- Anotar los builders generados por Lombok: esa clase no existe en tu código fuente; anota el producto con `@BuilderPattern.Product` y explícalo en `comment`.

## Patrones relacionados

- [Abstract Factory (Fábrica abstracta)](abstract-factory.md) (`@AbstractFactoryPattern`)
- [Composite (Compuesto)](composite.md) (`@CompositePattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`BuilderPattern.java`](../../../src/main/java/org/jpatterns/gof/BuilderPattern.java)
- Tests originales de JPatterns que usan este patrón: [`BuilderTest.java`](../../../src/test/java/org/jpatterns/gof/BuilderTest.java)
- [Referencia rápida](../referencia-rapida.md#builderpattern)

---

← Anterior: [Abstract Factory (Fábrica abstracta)](abstract-factory.md) · Siguiente: [Factory Method (Método fábrica)](factory-method.md) →
