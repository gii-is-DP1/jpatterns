# Proxy

**English** · [Español](../../es/patrones/proxy.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Structural |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@ProxyPattern` |
| **Also known as** | Surrogate |

## Intent

> Provide a surrogate or placeholder for another object to control access to it.
>
> — GoF, pg 207

## In a nutshell

A proxy has the same interface as the real object and stands in front of it to control the access: create it lazily (virtual), check permissions (protection), talk to it over the network (remote), cache results, log calls...

## When to use it

- Virtual proxy: create expensive objects on demand.
- Protection proxy: control access according to permissions.
- Remote proxy: a local representative of an object in another address space.
- Smart reference: extra actions on access (counting, locking, caching, logging, transactions).

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@ProxyPattern` | The pattern as a whole (see below) | classes, interfaces and enums; fields; local variables | `variation` (`ProxyPattern.Variation`) |
| `@ProxyPattern.Subject` | Interface shared by the real subject and the proxy. | classes, interfaces and enums | – |
| `@ProxyPattern.RealSubject` | The real object the proxy represents. | classes, interfaces and enums | – |
| `@ProxyPattern.Proxy` | Controls access to the real subject. Attributes `type` (VIRTUAL, REMOTE, PROTECTION, UNDEFINED) and `variation` (how the proxy is produced). | classes, interfaces and enums | `type` (`ProxyPattern.Type`)<br>`variation` (`ProxyPattern.Variation`) |
| `@ProxyPattern.Client` | Code that uses the subject without knowing whether it is a proxy. Can be placed on a type, a field or a local variable. | classes, interfaces and enums; fields; local variables | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@ProxyPattern` itself

`@ProxyPattern` can also be placed on a **field or local variable** that holds a proxy (e.g. one created dynamically), and it has its own `variation` attribute.

### Specific attributes

- **`variation`** in `@ProxyPattern` — `ProxyPattern.Variation`, default `ProxyPattern.Variation.STATIC_MANUAL`. How the proxy is produced: `STATIC_MANUAL` (default, hand-written class), `STATIC_GENERATED` (class generated at build time by a tool), `DYNAMIC` (generated at runtime: `java.lang.reflect.Proxy`, CGLIB, ByteBuddy...).
- **`variation`** in `@ProxyPattern.Proxy` — `ProxyPattern.Variation`, default `ProxyPattern.Variation.STATIC_MANUAL`. Same meaning as the `variation` attribute of `@ProxyPattern`.
- **`type`** in `@ProxyPattern.Proxy` — `ProxyPattern.Type`, default `ProxyPattern.Type.UNDEFINED`. Kind of proxy according to GoF: `VIRTUAL` (creates the real subject on demand), `REMOTE` (represents an object in another process), `PROTECTION` (checks access rights), `UNDEFINED` (default; e.g. smart references, caching, logging).

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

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

Original structure diagram (GoF notation):

![ProxyStructure](../../../src/main/java/org/jpatterns/gof/doc-files/ProxyStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`ProxyExampleTest.java`](../../../src/test/java/org/jpatterns/examples/proxy/ProxyExampleTest.java).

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

## In Java and Spring

- `java.lang.reflect.Proxy` creates dynamic proxies for interfaces (variation `DYNAMIC`).
- Spring AOP wraps your beans in proxies to implement `@Transactional`, `@Cacheable`, `@PreAuthorize` (protection), `@Async`... This is why calling a `@Transactional` method from the same class does not start a transaction.
- Spring Data: your `JpaRepository` interfaces are implemented at runtime by proxies.
- Hibernate/JPA: `FetchType.LAZY` associations are virtual proxies.

## Common mistakes

- Confusing it with Decorator (see Decorator) or Adapter (a proxy keeps the same interface).
- Forgetting that `ProxyPattern.Type` is a nested enum that hides `org.jpatterns.core.Type`: write `ProxyPattern.Type.VIRTUAL`.
- Annotating Spring-generated proxies: they do not exist in your code. If you want to document it, use `comment` on your bean.

## Related patterns

- [Adapter](adapter.md) (`@AdapterPattern`)
- [Decorator](decorator.md) (`@DecoratorPattern`)

## See also

- Source code and Javadoc of the annotations: [`ProxyPattern.java`](../../../src/main/java/org/jpatterns/gof/ProxyPattern.java)
- Original JPatterns tests using this pattern: [`ProxyTest.java`](../../../src/test/java/org/jpatterns/gof/ProxyTest.java)
- [Quick reference](../quick-reference.md#proxypattern)

---

← Previous: [Flyweight](flyweight.md) · Next: [Chain of Responsibility](chain-of-responsibility.md) →
