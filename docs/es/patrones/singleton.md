# Singleton (Instancia única)

**Español** · [English](../../en/patterns/singleton.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Creacional |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@SingletonPattern` |

## Intención

> Garantizar que una clase tenga una única instancia y proporcionar un punto de acceso global a ella.
>
> — GoF, pág. 127 (traducción libre)

## En pocas palabras

La propia clase garantiza que solo existe una instancia (constructor privado) y ofrece un punto de acceso global a ella (un método o atributo estático).

## Cuándo usarlo

- Debe haber exactamente una instancia de una clase y tiene que ser accesible desde un punto conocido.
- La instancia única debería poder extenderse mediante herencia sin cambiar a los clientes (poco habitual en la práctica).

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@SingletonPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@SingletonPattern.Singleton` | La clase con una única instancia. El atributo `variation` indica si la instancia se crea de forma temprana (EAGER) o perezosa (LAZY). | clases, interfaces y enums | `variation` (`SingletonPattern.Variation`) |
| `@SingletonPattern.SingletonMethod` | Se coloca en un MÉTODO: el método estático de acceso (`getInstance()`). | métodos | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@SingletonPattern`

Es preferible `@SingletonPattern.Singleton`, que registra la variante; `@SingletonPattern` no aporta nada aquí.

### Atributos específicos

- **`variation`** en `@SingletonPattern.Singleton` — `SingletonPattern.Variation`, por defecto `SingletonPattern.Variation.LAZY`. `EAGER`: la instancia se crea al inicializar la clase (atributo static final). `LAZY` (por defecto): se crea en la primera llamada al método de acceso.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  class GameIdGenerator {
    <<@Singleton EAGER>>
    -INSTANCE$ GameIdGenerator
    -GameIdGenerator()
    +getInstance()$ GameIdGenerator
    +nextId() long
  }
  class RulesCatalog {
    <<@Singleton LAZY>>
    -RulesCatalog()
    +getInstance()$ RulesCatalog
  }
```

Diagrama de estructura original (notación del GoF):

![SingletonStructure](../../../src/main/java/org/jpatterns/gof/doc-files/SingletonStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`SingletonExampleTest.java`](../../../src/test/java/org/jpatterns/examples/singleton/SingletonExampleTest.java).

```java
package org.jpatterns.examples.singleton;

import org.jpatterns.gof.SingletonPattern;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@SingletonPattern.Singleton(variation = SingletonPattern.Variation.EAGER)
final class GameIdGenerator {
  private static final GameIdGenerator INSTANCE = new GameIdGenerator();
  private final AtomicLong next = new AtomicLong(1);

  private GameIdGenerator() { }

  @SingletonPattern.SingletonMethod
  static GameIdGenerator getInstance() { return INSTANCE; }

  long nextId() { return next.getAndIncrement(); }
}

@SingletonPattern.Singleton(
    variation = SingletonPattern.Variation.LAZY,
    comment = "Initialization-on-demand holder idiom: lazy and thread-safe")
final class RulesCatalog {
  private RulesCatalog() { }

  private static class Holder {
    static final RulesCatalog INSTANCE = new RulesCatalog();
  }

  @SingletonPattern.SingletonMethod
  static RulesCatalog getInstance() { return Holder.INSTANCE; }
}

public class SingletonExampleTest {
  @Test
  public void thereIsOnlyOneInstance() {
    assertSame(GameIdGenerator.getInstance(), GameIdGenerator.getInstance());
    assertSame(RulesCatalog.getInstance(), RulesCatalog.getInstance());
    long first = GameIdGenerator.getInstance().nextId();
    assertTrue(GameIdGenerator.getInstance().nextId() > first);
  }
}
```

## En Java y en Spring

- JDK: `Runtime.getRuntime()`, `Desktop.getDesktop()`.
- Un `enum` con una sola constante es el singleton seguro para hilos más sencillo (Effective Java, ítem 3).
- Spring: los beans tienen *ámbito singleton por defecto* (una instancia por contexto de aplicación). NO escribas `getInstance()` en una aplicación Spring: deja que el contenedor gestione la instancia única e inyéctala.

## Errores frecuentes

- La inicialización perezosa sin sincronización (`if (instance == null) instance = new ...`) no es segura para hilos; usa el idioma *holder* o un enum.
- Marcar cada `@Service` de Spring como `@SingletonPattern.Singleton`: la clase no impone la unicidad, la impone el contenedor. Si quieres dejar constancia, usa `comment`.
- Los singletons son estado global: dificultan las pruebas.

## Patrones relacionados

- [Abstract Factory (Fábrica abstracta)](abstract-factory.md) (`@AbstractFactoryPattern`)
- [Builder (Constructor)](builder.md) (`@BuilderPattern`)
- [Prototype (Prototipo)](prototype.md) (`@PrototypePattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`SingletonPattern.java`](../../../src/main/java/org/jpatterns/gof/SingletonPattern.java)
- Tests originales de JPatterns que usan este patrón: [`SingletonTest.java`](../../../src/test/java/org/jpatterns/gof/SingletonTest.java), [`SingletonEagerTest.java`](../../../src/test/java/org/jpatterns/gof/SingletonEagerTest.java), [`SingletonLazyTest.java`](../../../src/test/java/org/jpatterns/gof/SingletonLazyTest.java)
- [Referencia rápida](../referencia-rapida.md#singletonpattern)

---

← Anterior: [Prototype (Prototipo)](prototype.md) · Siguiente: [Adapter (Adaptador)](adapter.md) →
