# Adapter

**English** · [Español](../../es/patrones/adapter.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Structural |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@AdapterPattern` |
| **Also known as** | Wrapper |

## Intent

> Convert the interface of a class into another interface clients expect. Adapter lets classes work together that couldn't otherwise because of incompatible interfaces.
>
> — GoF, pg 139

## In a nutshell

An adapter sits between your code and a class with an incompatible interface (a legacy or third-party class), translating calls so that both can work together without modifying either.

## When to use it

- You want to use an existing class whose interface does not match the one you need.
- You want to isolate your code from a library or external API that may change.
- You need to reuse several existing subclasses without adapting each one (object adapter).

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@AdapterPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@AdapterPattern.Adapter` | Implements the interface the client expects (the *target*) and translates the calls to the adaptee. Attribute `value` tells the variation (OBJECT, CLASS or DYNAMIC). | classes, interfaces and enums | `value` (`AdapterPattern.Variation`) |
| `@AdapterPattern.Adaptee` | The existing class with the incompatible interface. It is usually not annotated, because it does not know it is being adapted (and it is often third-party code). | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@AdapterPattern` itself

There is no role for the *target* interface or the client: mention them in the `participants` of `@AdapterPattern.Adapter`, or put `@AdapterPattern` on the target if you want it marked.

### Specific attributes

- **`value`** in `@AdapterPattern.Adapter` — `AdapterPattern.Variation`, default `AdapterPattern.Variation.OBJECT`. `OBJECT` (default): the adapter holds a reference to the adaptee (composition). `CLASS`: the adapter extends the adaptee (inheritance). `DYNAMIC`: the adapter is generated at runtime, e.g. with `java.lang.reflect.Proxy`.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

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

Original structure diagram (GoF notation):

![ObjectAdapterStructure](../../../src/main/java/org/jpatterns/gof/doc-files/ObjectAdapterStructure.gif)

![ClassAdapterStructure](../../../src/main/java/org/jpatterns/gof/doc-files/ClassAdapterStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`AdapterExampleTest.java`](../../../src/test/java/org/jpatterns/examples/adapter/AdapterExampleTest.java).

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

## In Java and Spring

- JDK: `InputStreamReader` adapts an `InputStream` (bytes) to a `Reader` (characters); `Arrays.asList(array)` adapts an array to `List`.
- Spring MVC: `HandlerAdapter` lets the `DispatcherServlet` invoke very different kinds of handlers through one interface.
- In a project: a class that wraps an external REST API or library so that the rest of the code uses your own interface.

## Common mistakes

- Calling Adapter any class that delegates: an adapter *changes* the interface; if it keeps the same interface and adds behaviour it is a Decorator, and if it controls access it is a Proxy.
- Annotating third-party classes as `@Adaptee`: you cannot (and do not need to); list them in `participants`.
- Forgetting to declare the variation with a class adapter (the default is OBJECT).

## Related patterns

- [Bridge](bridge.md) (`@BridgePattern`)
- [Decorator](decorator.md) (`@DecoratorPattern`)
- [Proxy](proxy.md) (`@ProxyPattern`)

## See also

- Source code and Javadoc of the annotations: [`AdapterPattern.java`](../../../src/main/java/org/jpatterns/gof/AdapterPattern.java)
- Original JPatterns tests using this pattern: [`AdapterTest.java`](../../../src/test/java/org/jpatterns/gof/AdapterTest.java)
- [Quick reference](../quick-reference.md#adapterpattern)

---

← Previous: [Singleton](singleton.md) · Next: [Bridge](bridge.md) →
