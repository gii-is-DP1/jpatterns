# Decorator (Decorador)

**Español** · [English](../../en/patterns/decorator.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Estructural |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@DecoratorPattern` |
| **También conocido como** | Wrapper |

## Intención

> Asignar responsabilidades adicionales a un objeto de forma dinámica; los decoradores ofrecen una alternativa flexible a la herencia para extender funcionalidad.
>
> — GoF, pág. 175 (traducción libre)

## En pocas palabras

Un decorador envuelve a un objeto con su misma interfaz y añade comportamiento antes o después de delegar en él. Los decoradores se pueden apilar en tiempo de ejecución, evitando una subclase por cada combinación de funcionalidades.

## Cuándo usarlo

- Quieres añadir responsabilidades a objetos concretos de forma dinámica y transparente.
- Las responsabilidades pueden retirarse o combinarse en distinto orden.
- Extender mediante herencia no es práctico (demasiadas combinaciones).

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@DecoratorPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@DecoratorPattern.Component` | Interfaz común a los objetos decorados y a los decoradores. | clases, interfaces y enums | – |
| `@DecoratorPattern.ConcreteComponent` | El objeto original al que se añaden responsabilidades. | clases, interfaces y enums | – |
| `@DecoratorPattern.Decorator` | Implementa Component y guarda una referencia al Component envuelto (normalmente abstracta). | clases, interfaces y enums | – |
| `@DecoratorPattern.ConcreteDecorator` | Añade una responsabilidad concreta. | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@DecoratorPattern`

Usa las cuatro anotaciones de rol; `@DecoratorPattern` puede marcar al cliente que compone la cadena de decoradores.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class ScoreRule {
    <<@Component>>
    +score(captured) int
  }
  class BaseScore { <<@ConcreteComponent>> }
  class ScoreBonus {
    <<@Decorator>>
    #wrapped ScoreRule
  }
  class DoubleWeekendBonus { <<@ConcreteDecorator>> }
  class FirstGameBonus { <<@ConcreteDecorator>> }
  ScoreRule <|.. BaseScore
  ScoreRule <|.. ScoreBonus
  ScoreBonus o--> ScoreRule : wrapped
  ScoreBonus <|-- DoubleWeekendBonus
  ScoreBonus <|-- FirstGameBonus
```

Diagrama de estructura original (notación del GoF):

![DecoratorStructure](../../../src/main/java/org/jpatterns/gof/doc-files/DecoratorStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`DecoratorExampleTest.java`](../../../src/test/java/org/jpatterns/examples/decorator/DecoratorExampleTest.java).

```java
package org.jpatterns.examples.decorator;

import org.jpatterns.gof.DecoratorPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

@DecoratorPattern.Component
interface ScoreRule {
  int score(int capturedPieces);
}

@DecoratorPattern.ConcreteComponent
class BaseScore implements ScoreRule {
  public int score(int capturedPieces) { return capturedPieces * 10; }
}

@DecoratorPattern.Decorator(
    participants = ScoreRule.class,
    comment = "Is-a ScoreRule and has-a ScoreRule (the wrapped one)")
abstract class ScoreBonus implements ScoreRule {
  protected final ScoreRule wrapped;

  protected ScoreBonus(ScoreRule wrapped) { this.wrapped = wrapped; }
}

@DecoratorPattern.ConcreteDecorator
class DoubleWeekendBonus extends ScoreBonus {
  DoubleWeekendBonus(ScoreRule wrapped) { super(wrapped); }
  public int score(int captured) { return wrapped.score(captured) * 2; }
}

@DecoratorPattern.ConcreteDecorator
class FirstGameBonus extends ScoreBonus {
  FirstGameBonus(ScoreRule wrapped) { super(wrapped); }
  public int score(int captured) { return wrapped.score(captured) + 50; }
}

public class DecoratorExampleTest {
  @Test
  public void decoratorsAddResponsibilitiesAtRuntime() {
    ScoreRule rule = new FirstGameBonus(new DoubleWeekendBonus(new BaseScore()));
    assertEquals(3 * 10 * 2 + 50, rule.score(3));
    // The order of the decorators matters:
    ScoreRule other = new DoubleWeekendBonus(new FirstGameBonus(new BaseScore()));
    assertEquals((3 * 10 + 50) * 2, other.score(3));
  }
}
```

## En Java y en Spring

- `java.io`: `new BufferedReader(new InputStreamReader(new FileInputStream(f)))` apila decoradores (el buffered añade el búfer).
- `Collections.unmodifiableList(lista)` y `Collections.synchronizedList(lista)` decoran una lista.
- API de Servlets / Spring: `HttpServletRequestWrapper` y `ContentCachingRequestWrapper` decoran la petición.

## Errores frecuentes

- Un decorador que no implementa la interfaz Component (el cliente no podría usarlo en lugar del original).
- Confundirlo con Proxy: un proxy controla el acceso al sujeto (y suele crearlo o localizarlo); un decorador añade comportamiento y lo compone el cliente.
- Confundirlo con Composite: un decorador envuelve exactamente un componente; un compuesto tiene muchos hijos.

## Patrones relacionados

- [Adapter (Adaptador)](adapter.md) (`@AdapterPattern`)
- [Composite (Compuesto)](composite.md) (`@CompositePattern`)
- [Strategy (Estrategia)](strategy.md) (`@StrategyPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`DecoratorPattern.java`](../../../src/main/java/org/jpatterns/gof/DecoratorPattern.java)
- Tests originales de JPatterns que usan este patrón: [`DecoratorTest.java`](../../../src/test/java/org/jpatterns/gof/DecoratorTest.java)
- [Referencia rápida](../referencia-rapida.md#decoratorpattern)

---

← Anterior: [Composite (Compuesto)](composite.md) · Siguiente: [Facade (Fachada)](facade.md) →
