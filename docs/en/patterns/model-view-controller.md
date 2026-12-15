# Model-View-Controller (MVC)

**English** · [Español](../../es/patrones/model-view-controller.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Enterprise (Java EE) |
| **Source** | Other: MVC comes from Smalltalk-80 (Reenskaug, 1979) |
| **Package** | `org.jpatterns.jee` |
| **Pattern annotation** | `@ModelViewController` |

## Intent

> Divide an application in three components: the View presents data to clients; the Controller handles the requests, uses the Model to get things done and dispatches the response to the appropriate view; the Model wraps the domain logic.

## In a nutshell

The application is divided into three responsibilities: the *model* (domain data and logic), the *view* (presentation) and the *controller* (handles requests, updates the model and selects the view).

## When to use it

- Interactive applications whose presentation must evolve independently of the domain logic.
- The same data must be presented in several ways (HTML, JSON, mobile...).

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@ModelViewController` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@ModelViewController.Model` | Domain data and logic; independent of the presentation. | classes, interfaces and enums | – |
| `@ModelViewController.View` | Presents the model to the user. | classes, interfaces and enums | – |
| `@ModelViewController.Controller` | Receives the requests, invokes the model and selects/produces the response. | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@ModelViewController` itself

Note the name: the pattern annotation is `@ModelViewController` (without the *Pattern* suffix). It is an architectural pattern; its `source` is `Other`.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class ScoreboardController {
    <<@Controller>>
    +postResult(player, points) String
  }
  class Scoreboard { <<@Model>> }
  class ScoreboardTextView { <<@View>> }
  ScoreboardController --> Scoreboard : updates
  ScoreboardController --> ScoreboardTextView : selects
  ScoreboardTextView ..> Scoreboard : reads
```

Original structure diagram (GoF notation):

![MVCStructure](../../../src/main/java/org/jpatterns/jee/doc-files/MVCStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`ModelViewControllerExampleTest.java`](../../../src/test/java/org/jpatterns/examples/mvc/ModelViewControllerExampleTest.java).

```java
package org.jpatterns.examples.mvc;

import org.jpatterns.jee.ModelViewController;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

@ModelViewController.Model(comment = "Domain state and logic; knows nothing about views")
class Scoreboard {
  private final List<String> entries = new ArrayList<String>();

  void addResult(String player, int points) { entries.add(player + "=" + points); }
  List<String> entries() { return entries; }
}

@ModelViewController.View(comment = "Presents the model; no business logic")
class ScoreboardTextView {
  String render(List<String> entries) { return "Scores: " + String.join(", ", entries); }
}

@ModelViewController.Controller(
    participants = {Scoreboard.class, ScoreboardTextView.class},
    comment = "Handles the request, updates the model and picks the view")
class ScoreboardController {
  private final Scoreboard model;
  private final ScoreboardTextView view;

  ScoreboardController(Scoreboard model, ScoreboardTextView view) {
    this.model = model;
    this.view = view;
  }

  String postResult(String player, int points) {
    if (points < 0) {
      return "Error: negative points";
    }
    model.addResult(player, points);
    return view.render(model.entries());
  }
}

public class ModelViewControllerExampleTest {
  @Test
  public void theControllerCoordinatesModelAndView() {
    ScoreboardController controller =
        new ScoreboardController(new Scoreboard(), new ScoreboardTextView());
    controller.postResult("ana", 3);
    assertEquals("Scores: ana=3, luis=1", controller.postResult("luis", 1));
  }
}
```

## In Java and Spring

- Spring MVC: `@Controller`/`@RestController` classes are controllers; entities and services form the model.
- In the DP1 project the view is the React frontend, which is not Java: in the backend you annotate controllers and model; if you have Java classes that build the representation (DTOs, assemblers), you can mark them as `@ModelViewController.View` and explain it in `comment`.

## Common mistakes

- Business logic inside controllers (*fat controllers*): it belongs to the model/services.
- Writing `@ModelViewControllerPattern`: that annotation does not exist.

## Related patterns

None declared.

## See also

- Source code and Javadoc of the annotations: [`ModelViewController.java`](../../../src/main/java/org/jpatterns/jee/ModelViewController.java)
- Original JPatterns tests using this pattern: [`ModelViewControllerTest.java`](../../../src/test/java/org/jpatterns/jee/ModelViewControllerTest.java)
- [Quick reference](../quick-reference.md#modelviewcontroller)

---

← Previous: [Data Access Object (DAO)](data-access-object.md) · Next: [Null Object](null-object.md) →
