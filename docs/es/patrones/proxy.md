# Proxy (Apoderado)

**Español** · [English](../../en/patterns/proxy.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Estructural |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@ProxyPattern` |
| **También conocido como** | Surrogate |

## Intención

> Proporcionar un sustituto o representante de otro objeto para controlar el acceso a este.
>
> — GoF, pág. 207 (traducción libre)

## En pocas palabras

Un proxy tiene la misma interfaz que el objeto real y se coloca delante de él para controlar el acceso: crearlo de forma perezosa (virtual), comprobar permisos (protección), comunicarse con él por red (remoto), cachear resultados, registrar llamadas...

## Cuándo usarlo

- Proxy virtual: crear objetos costosos bajo demanda.
- Proxy de protección: controlar el acceso según permisos.
- Proxy remoto: representante local de un objeto que está en otro espacio de direcciones.
- Referencia inteligente: acciones adicionales al acceder (contar, bloquear, cachear, registrar, transacciones).

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@ProxyPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums; atributos; variables locales | `variation` (`ProxyPattern.Variation`) |
| `@ProxyPattern.Subject` | Interfaz común al sujeto real y al proxy. | clases, interfaces y enums | – |
| `@ProxyPattern.RealSubject` | El objeto real al que representa el proxy. | clases, interfaces y enums | – |
| `@ProxyPattern.Proxy` | Controla el acceso al sujeto real. Atributos `type` (VIRTUAL, REMOTE, PROTECTION, UNDEFINED) y `variation` (cómo se produce el proxy). | clases, interfaces y enums | `type` (`ProxyPattern.Type`)<br>`variation` (`ProxyPattern.Variation`) |
| `@ProxyPattern.Client` | Código que usa el sujeto sin saber si es un proxy. Puede ponerse en un tipo, un atributo o una variable local. | clases, interfaces y enums; atributos; variables locales | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@ProxyPattern`

`@ProxyPattern` también puede ponerse sobre un **atributo o una variable local** que guarda un proxy (p. ej. uno creado dinámicamente), y tiene su propio atributo `variation`.

### Atributos específicos

- **`variation`** en `@ProxyPattern` — `ProxyPattern.Variation`, por defecto `ProxyPattern.Variation.STATIC_MANUAL`. Cómo se produce el proxy: `STATIC_MANUAL` (por defecto, clase escrita a mano), `STATIC_GENERATED` (clase generada en compilación por una herramienta), `DYNAMIC` (generada en tiempo de ejecución: `java.lang.reflect.Proxy`, CGLIB, ByteBuddy...).
- **`variation`** en `@ProxyPattern.Proxy` — `ProxyPattern.Variation`, por defecto `ProxyPattern.Variation.STATIC_MANUAL`. Mismo significado que el atributo `variation` de `@ProxyPattern`.
- **`type`** en `@ProxyPattern.Proxy` — `ProxyPattern.Type`, por defecto `ProxyPattern.Type.UNDEFINED`. Tipo de proxy según el GoF: `VIRTUAL` (crea el sujeto real bajo demanda), `REMOTE` (representa un objeto en otro proceso), `PROTECTION` (comprueba permisos), `UNDEFINED` (por defecto; p. ej. referencias inteligentes, caché, registro).

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class StatisticsService {
    <<@Subject>>
    +statsOf(player) String
  }
  class DatabaseStatisticsService { <<@RealSubject>> }
  class CachingStatisticsProxy { <<@Proxy VIRTUAL>> }
  class AdminOnlyStatisticsProxy { <<@Proxy PROTECTION>> }
  class ProfilePage { <<@Client>> }
  StatisticsService <|.. DatabaseStatisticsService
  StatisticsService <|.. CachingStatisticsProxy
  StatisticsService <|.. AdminOnlyStatisticsProxy
  CachingStatisticsProxy o--> DatabaseStatisticsService : real
  AdminOnlyStatisticsProxy o--> StatisticsService : target
  ProfilePage --> StatisticsService
```

Diagrama de estructura original (notación del GoF):

![ProxyStructure](../../../src/main/java/org/jpatterns/gof/doc-files/ProxyStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`ProxyExampleTest.java`](../../../src/test/java/org/jpatterns/examples/proxy/ProxyExampleTest.java).

```java
package org.jpatterns.examples.proxy;

import org.jpatterns.gof.ProxyPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

@ProxyPattern.Subject
interface StatisticsService {
  String statsOf(String player);
}

@ProxyPattern.RealSubject(comment = "Expensive: aggregates every finished match")
class DatabaseStatisticsService implements StatisticsService {
  int calls;

  public String statsOf(String player) {
    calls++;
    return player + ": 12 wins";
  }
}

@ProxyPattern.Proxy(
    type = ProxyPattern.Type.VIRTUAL,
    variation = ProxyPattern.Variation.STATIC_MANUAL,
    participants = DatabaseStatisticsService.class,
    comment = "Creates the real service lazily and caches the last answer")
class CachingStatisticsProxy implements StatisticsService {
  private DatabaseStatisticsService real; // created on first use
  private String lastPlayer;
  private String lastAnswer;

  public String statsOf(String player) {
    if (player.equals(lastPlayer)) {
      return lastAnswer;
    }
    if (real == null) {
      real = new DatabaseStatisticsService();
    }
    lastPlayer = player;
    lastAnswer = real.statsOf(player);
    return lastAnswer;
  }

  int realCalls() { return real == null ? 0 : real.calls; }
}

@ProxyPattern.Proxy(type = ProxyPattern.Type.PROTECTION)
class AdminOnlyStatisticsProxy implements StatisticsService {
  private final StatisticsService target;
  private final boolean admin;

  AdminOnlyStatisticsProxy(StatisticsService target, boolean admin) {
    this.target = target;
    this.admin = admin;
  }

  public String statsOf(String player) {
    if (!admin) {
      throw new SecurityException("Only admins can see statistics");
    }
    return target.statsOf(player);
  }
}

@ProxyPattern.Client
class ProfilePage {
  // Role annotations of Proxy can also mark fields and local variables.
  @ProxyPattern.Client(comment = "Does not know whether it talks to a proxy")
  private final StatisticsService stats;

  ProfilePage(StatisticsService stats) { this.stats = stats; }

  String show(String player) { return stats.statsOf(player); }
}

public class ProxyExampleTest {
  @Test
  public void proxyControlsAccessToTheRealSubject() {
    CachingStatisticsProxy proxy = new CachingStatisticsProxy();
    ProfilePage page = new ProfilePage(proxy);
    assertEquals(0, proxy.realCalls());
    page.show("ana");
    page.show("ana");
    assertEquals(1, proxy.realCalls());
  }

  @Test(expected = SecurityException.class)
  public void protectionProxyRejectsNonAdmins() {
    new AdminOnlyStatisticsProxy(new DatabaseStatisticsService(), false).statsOf("ana");
  }
}
```

## En Java y en Spring

- `java.lang.reflect.Proxy` crea proxies dinámicos para interfaces (variante `DYNAMIC`).
- Spring AOP envuelve tus beans en proxies para implementar `@Transactional`, `@Cacheable`, `@PreAuthorize` (protección), `@Async`... Por eso llamar a un método `@Transactional` desde la misma clase no abre una transacción.
- Spring Data: tus interfaces `JpaRepository` las implementan en tiempo de ejecución unos proxies.
- Hibernate/JPA: las asociaciones `FetchType.LAZY` son proxies virtuales.

## Errores frecuentes

- Confundirlo con Decorator (ver Decorator) o con Adapter (un proxy mantiene la misma interfaz).
- Olvidar que `ProxyPattern.Type` es un enum anidado que oculta a `org.jpatterns.core.Type`: escribe `ProxyPattern.Type.VIRTUAL`.
- Anotar los proxies que genera Spring: no existen en tu código. Si quieres documentarlo, usa `comment` en tu bean.

## Patrones relacionados

- [Adapter (Adaptador)](adapter.md) (`@AdapterPattern`)
- [Decorator (Decorador)](decorator.md) (`@DecoratorPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`ProxyPattern.java`](../../../src/main/java/org/jpatterns/gof/ProxyPattern.java)
- Tests originales de JPatterns que usan este patrón: [`ProxyTest.java`](../../../src/test/java/org/jpatterns/gof/ProxyTest.java)
- [Referencia rápida](../referencia-rapida.md#proxypattern)

---

← Anterior: [Flyweight (Peso ligero)](flyweight.md) · Siguiente: [Chain of Responsibility (Cadena de responsabilidad)](chain-of-responsibility.md) →
