# Business Delegate (Delegado de negocio)

**Español** · [English](../../en/patterns/business-delegate.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Empresarial (Java EE) |
| **Fuente** | Alur, Crupi y Malks, *Core J2EE Patterns*, 2.ª ed. (2003) |
| **Paquete** | `org.jpatterns.jee` |
| **Anotación del patrón** | `@BusinessDelegatePattern` |

## Intención

> Reducir el acoplamiento entre los clientes de la capa de presentación y los servicios de negocio, ocultando los detalles de implementación del servicio (localización, acceso, tratamiento de errores).
>
> — Core J2EE Patterns, pág. 249 (traducción libre)

## En pocas palabras

Un objeto del lado del cliente oculta a la capa de presentación los detalles de invocar un servicio de negocio (normalmente remoto): localización, conexión, reintentos, caché y traducción de excepciones técnicas.

## Cuándo usarlo

- La capa de presentación invoca servicios de negocio que pueden ser remotos o cambiar de tecnología.
- Quieres traducir excepciones técnicas (red, timeouts) en errores de negocio.
- Quieres añadir reintentos o caché de forma transparente.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@BusinessDelegatePattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@BusinessDelegatePattern.BusinessDelegate` | Abstracción del servicio de negocio en el lado del cliente, usada por la capa de presentación. | clases, interfaces y enums; atributos; variables locales; parámetros | – |
| `@BusinessDelegatePattern.BusinessService` | El servicio de negocio (remoto) que oculta el delegado. | clases, interfaces y enums; atributos; variables locales; parámetros | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@BusinessDelegatePattern`

`@BusinessDelegatePattern` puede marcar al cliente de la capa de presentación. Las anotaciones de rol también pueden ponerse en atributos, parámetros y variables locales.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

```mermaid
classDiagram
  direction LR
  class RankingDelegate {
    <<@BusinessDelegate>>
    +position(player) int
  }
  class RemoteRankingService {
    <<@BusinessService>>
    +position(player) int
  }
  class RankingUnavailableException
  RankingDelegate o--> RemoteRankingService
  RankingDelegate ..> RankingUnavailableException : throws
```

Diagrama de estructura original (notación del GoF):

![BusinessDelegateStructure](../../../src/main/java/org/jpatterns/jee/doc-files/BusinessDelegateStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`BusinessDelegateExampleTest.java`](../../../src/test/java/org/jpatterns/examples/businessdelegate/BusinessDelegateExampleTest.java).

```java
package org.jpatterns.examples.businessdelegate;

import org.jpatterns.jee.BusinessDelegatePattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

@BusinessDelegatePattern.BusinessService(comment = "Remote service: may fail with technical exceptions")
interface RemoteRankingService {
  int position(String player) throws java.io.IOException;
}

// Exception of the presentation tier, free of technical details.
class RankingUnavailableException extends RuntimeException {
  RankingUnavailableException(Throwable cause) { super("Ranking temporarily unavailable", cause); }
}

@BusinessDelegatePattern.BusinessDelegate(
    participants = RemoteRankingService.class,
    comment = "Hides lookup, retries and technical exceptions from the UI")
class RankingDelegate {
  private final RemoteRankingService service;

  RankingDelegate(RemoteRankingService service) { this.service = service; }

  int position(String player) {
    for (int attempt = 1; ; attempt++) {
      try {
        return service.position(player);
      } catch (java.io.IOException e) {
        if (attempt == 3) {
          throw new RankingUnavailableException(e);
        }
      }
    }
  }
}

public class BusinessDelegateExampleTest {
  @Test
  public void theDelegateRetriesAndTranslatesErrors() {
    final int[] calls = {0};
    RankingDelegate delegate = new RankingDelegate(new RemoteRankingService() {
      public int position(String player) throws java.io.IOException {
        if (++calls[0] < 3) {
          throw new java.io.IOException("timeout");
        }
        return 7;
      }
    });
    assertEquals(7, delegate.position("ana"));
    assertEquals(3, calls[0]);
  }
}
```

## En Java y en Spring

- Una clase que envuelve las llamadas a una API REST externa (`RestClient`, `RestTemplate`, `WebClient`) y traduce sus errores.
- En la arquitectura de DP1 (React + API REST de Spring) los módulos del frontend que llaman al backend cumplen un papel parecido, pero no son código Java.

## Errores frecuentes

- Delegados que se limitan a reenviar llamadas sin aportar nada: en ese caso sobran.
- Confundirlo con Facade (que simplifica un subsistema) o con Proxy (que mantiene la misma interfaz).

## Patrones relacionados

- [Adapter (Adaptador)](adapter.md) (`@AdapterPattern`)
- [Facade (Fachada)](facade.md) (`@FacadePattern`)
- [Proxy (Apoderado)](proxy.md) (`@ProxyPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`BusinessDelegatePattern.java`](../../../src/main/java/org/jpatterns/jee/BusinessDelegatePattern.java)
- Tests originales de JPatterns que usan este patrón: [`BusinessDelegateTest.java`](../../../src/test/java/org/jpatterns/jee/BusinessDelegateTest.java)
- [Referencia rápida](../referencia-rapida.md#businessdelegatepattern)

---

← Anterior: [Visitor (Visitante)](visitor.md) · Siguiente: [Data Access Object (DAO, Objeto de acceso a datos)](data-access-object.md) →
