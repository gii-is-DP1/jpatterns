# Adapter (Adaptador)

**Español** · [English](../../en/patterns/adapter.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Estructural |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@AdapterPattern` |
| **También conocido como** | Wrapper |

## Intención

> Convertir la interfaz de una clase en otra interfaz que esperan los clientes, permitiendo que colaboren clases que de otro modo no podrían por tener interfaces incompatibles.
>
> — GoF, pág. 139 (traducción libre)

## En pocas palabras

Un adaptador se sitúa entre tu código y una clase con una interfaz incompatible (heredada o de terceros) y traduce las llamadas para que ambas puedan trabajar juntas sin modificar ninguna.

## Cuándo usarlo

- Quieres usar una clase existente cuya interfaz no coincide con la que necesitas.
- Quieres aislar tu código de una biblioteca o API externa que puede cambiar.
- Necesitas reutilizar varias subclases existentes sin adaptar cada una (adaptador de objetos).

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@AdapterPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@AdapterPattern.Adapter` | Implementa la interfaz que espera el cliente (el *target*) y traduce las llamadas al adaptado. El atributo `value` indica la variante (OBJECT, CLASS o DYNAMIC). | clases, interfaces y enums | `value` (`AdapterPattern.Variation`) |
| `@AdapterPattern.Adaptee` | La clase existente con la interfaz incompatible. Normalmente no se anota, porque no sabe que la están adaptando (y a menudo es código de terceros). | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@AdapterPattern`

No hay rol para la interfaz *target* ni para el cliente: menciónalos en `participants` de `@AdapterPattern.Adapter`, o pon `@AdapterPattern` sobre el target si quieres marcarlo.

### Atributos específicos

- **`value`** en `@AdapterPattern.Adapter` — `AdapterPattern.Variation`, por defecto `AdapterPattern.Variation.OBJECT`. `OBJECT` (por defecto): el adaptador guarda una referencia al adaptado (composición). `CLASS`: el adaptador hereda del adaptado. `DYNAMIC`: el adaptador se genera en tiempo de ejecución, p. ej. con `java.lang.reflect.Proxy`.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class RankingProvider {
    <<interface>>
    +eloOf(username) int
  }
  class LegacyRatingAdapter {
    <<@Adapter OBJECT>>
    +eloOf(username) int
  }
  class LegacyRatingClassAdapter { <<@Adapter CLASS>> }
  class LegacyRatingService {
    <<@Adaptee>>
    +fetchRating(id) String
    +idFor(username) long
  }
  RankingProvider <|.. LegacyRatingAdapter
  RankingProvider <|.. LegacyRatingClassAdapter
  LegacyRatingAdapter o--> LegacyRatingService : adaptee
  LegacyRatingService <|-- LegacyRatingClassAdapter
```

Diagrama de estructura original (notación del GoF):

![ObjectAdapterStructure](../../../src/main/java/org/jpatterns/gof/doc-files/ObjectAdapterStructure.gif)

![ClassAdapterStructure](../../../src/main/java/org/jpatterns/gof/doc-files/ClassAdapterStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`AdapterExampleTest.java`](../../../src/test/java/org/jpatterns/examples/adapter/AdapterExampleTest.java).

```java
package org.jpatterns.examples.adapter;

import org.jpatterns.gof.AdapterPattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

// Target: the interface our application expects.
interface RankingProvider {
  int eloOf(String username);
}

// Third-party / legacy class with an incompatible interface.
@AdapterPattern.Adaptee(comment = "Legacy service: works with numeric ids and returns a String")
class LegacyRatingService {
  private final Map<Long, String> ratings = new HashMap<Long, String>();

  LegacyRatingService() { ratings.put(42L, "1850"); }

  String fetchRating(long playerId) { return ratings.get(playerId); }

  long idFor(String username) { return "ana".equals(username) ? 42L : -1L; }
}

// Object adapter: wraps (composes) an instance of the adaptee.
@AdapterPattern.Adapter(
    value = AdapterPattern.Variation.OBJECT,
    participants = {RankingProvider.class, LegacyRatingService.class})
class LegacyRatingAdapter implements RankingProvider {
  private final LegacyRatingService legacy;

  LegacyRatingAdapter(LegacyRatingService legacy) { this.legacy = legacy; }

  public int eloOf(String username) {
    return Integer.parseInt(legacy.fetchRating(legacy.idFor(username)));
  }
}

// Class adapter: inherits from the adaptee and implements the target.
@AdapterPattern.Adapter(AdapterPattern.Variation.CLASS)
class LegacyRatingClassAdapter extends LegacyRatingService implements RankingProvider {
  public int eloOf(String username) {
    return Integer.parseInt(fetchRating(idFor(username)));
  }
}

public class AdapterExampleTest {
  @Test
  public void bothAdaptersExposeTheTargetInterface() {
    RankingProvider objectAdapter = new LegacyRatingAdapter(new LegacyRatingService());
    RankingProvider classAdapter = new LegacyRatingClassAdapter();
    assertEquals(1850, objectAdapter.eloOf("ana"));
    assertEquals(1850, classAdapter.eloOf("ana"));
  }
}
```

## En Java y en Spring

- JDK: `InputStreamReader` adapta un `InputStream` (bytes) a un `Reader` (caracteres); `Arrays.asList(array)` adapta un array a `List`.
- Spring MVC: `HandlerAdapter` permite al `DispatcherServlet` invocar tipos de manejadores muy distintos a través de una única interfaz.
- En un proyecto: una clase que envuelve una API REST externa o una biblioteca para que el resto del código use tu propia interfaz.

## Errores frecuentes

- Llamar Adapter a cualquier clase que delega: un adaptador *cambia* la interfaz; si mantiene la misma interfaz y añade comportamiento es un Decorator, y si controla el acceso es un Proxy.
- Anotar clases de terceros como `@Adaptee`: no puedes (ni hace falta); inclúyelas en `participants`.
- Olvidar indicar la variante en un adaptador de clase (por defecto es OBJECT).

## Patrones relacionados

- [Bridge (Puente)](bridge.md) (`@BridgePattern`)
- [Decorator (Decorador)](decorator.md) (`@DecoratorPattern`)
- [Proxy (Apoderado)](proxy.md) (`@ProxyPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`AdapterPattern.java`](../../../src/main/java/org/jpatterns/gof/AdapterPattern.java)
- Tests originales de JPatterns que usan este patrón: [`AdapterTest.java`](../../../src/test/java/org/jpatterns/gof/AdapterTest.java)
- [Referencia rápida](../referencia-rapida.md#adapterpattern)

---

← Anterior: [Singleton (Instancia única)](singleton.md) · Siguiente: [Bridge (Puente)](bridge.md) →
