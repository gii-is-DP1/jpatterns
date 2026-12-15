# Business Delegate

**English** · [Español](../../es/patrones/business-delegate.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Enterprise (Java EE) |
| **Source** | Alur, Crupi & Malks, *Core J2EE Patterns*, 2nd ed. (2003) |
| **Package** | `org.jpatterns.jee` |
| **Pattern annotation** | `@BusinessDelegatePattern` |

## Intent

> use a BusinessDelegate to reduce coupling between presentation-tier clients and business services. The BusinessDelegate hides the underlying implementation details of the business service [...].
>
> — Core J2EE Patterns, pg 249

## In a nutshell

A client-side object hides from the presentation tier the details of calling a (usually remote) business service: lookup, connection, retries, caching and translation of technical exceptions.

## When to use it

- The presentation tier calls business services that may be remote or change technology.
- You want to translate technical exceptions (network, timeouts) into business-level errors.
- You want to add retries or caching transparently.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@BusinessDelegatePattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@BusinessDelegatePattern.BusinessDelegate` | Client-side abstraction of the business service used by the presentation tier. | classes, interfaces and enums; fields; local variables; parameters | – |
| `@BusinessDelegatePattern.BusinessService` | The (remote) business service hidden by the delegate. | classes, interfaces and enums; fields; local variables; parameters | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@BusinessDelegatePattern` itself

`@BusinessDelegatePattern` can mark the presentation-tier client. Role annotations can also be placed on fields, parameters and local variables.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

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

Original structure diagram (GoF notation):

![BusinessDelegateStructure](../../../src/main/java/org/jpatterns/jee/doc-files/BusinessDelegateStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`BusinessDelegateExampleTest.java`](../../../src/test/java/org/jpatterns/examples/businessdelegate/BusinessDelegateExampleTest.java).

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

## In Java and Spring

- A class that wraps calls to an external REST API (`RestClient`, `RestTemplate`, `WebClient`) and translates its errors.
- In the DP1 architecture (React + Spring REST API) the frontend modules that call the backend play a similar role, but they are not Java code.

## Common mistakes

- Delegates that just forward calls without adding anything: in that case they are unnecessary.
- Confusing it with Facade (which simplifies a subsystem) or Proxy (which keeps the same interface).

## Related patterns

- [Adapter](adapter.md) (`@AdapterPattern`)
- [Facade](facade.md) (`@FacadePattern`)
- [Proxy](proxy.md) (`@ProxyPattern`)

## See also

- Source code and Javadoc of the annotations: [`BusinessDelegatePattern.java`](../../../src/main/java/org/jpatterns/jee/BusinessDelegatePattern.java)
- Original JPatterns tests using this pattern: [`BusinessDelegateTest.java`](../../../src/test/java/org/jpatterns/jee/BusinessDelegateTest.java)
- [Quick reference](../quick-reference.md#businessdelegatepattern)

---

← Previous: [Visitor](visitor.md) · Next: [Data Access Object (DAO)](data-access-object.md) →
