# Modelo-Vista-Controlador (MVC)

**Español** · [English](../../en/patterns/model-view-controller.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Empresarial (Java EE) |
| **Fuente** | Otra: MVC procede de Smalltalk-80 (Reenskaug, 1979) |
| **Paquete** | `org.jpatterns.jee` |
| **Anotación del patrón** | `@ModelViewController` |

## Intención

> Dividir una aplicación en tres componentes: la vista presenta los datos a los clientes; el controlador atiende las peticiones, usa el modelo para resolverlas y envía la respuesta a la vista adecuada; el modelo encapsula la lógica y el dominio de la aplicación.

## En pocas palabras

La aplicación se divide en tres responsabilidades: el *modelo* (datos y lógica del dominio), la *vista* (presentación) y el *controlador* (atiende las peticiones, actualiza el modelo y elige la vista).

## Cuándo usarlo

- Aplicaciones interactivas cuya presentación debe evolucionar de forma independiente de la lógica del dominio.
- Los mismos datos deben presentarse de varias formas (HTML, JSON, móvil...).

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@ModelViewController` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@ModelViewController.Model` | Datos y lógica del dominio; independientes de la presentación. | clases, interfaces y enums | – |
| `@ModelViewController.View` | Presenta el modelo al usuario. | clases, interfaces y enums | – |
| `@ModelViewController.Controller` | Recibe las peticiones, invoca al modelo y selecciona/produce la respuesta. | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@ModelViewController`

Fíjate en el nombre: la anotación del patrón es `@ModelViewController` (sin el sufijo *Pattern*). Es un patrón arquitectónico; su `source` es `Other`.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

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

Diagrama de estructura original (notación del GoF):

![MVCStructure](../../../src/main/java/org/jpatterns/jee/doc-files/MVCStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`ModelViewControllerExampleTest.java`](../../../src/test/java/org/jpatterns/examples/mvc/ModelViewControllerExampleTest.java).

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

## En Java y en Spring

- Spring MVC: las clases `@Controller`/`@RestController` son controladores; las entidades y los servicios forman el modelo.
- En el proyecto de DP1 la vista es el frontend en React, que no es Java: en el backend se anotan controladores y modelo; si tienes clases Java que construyen la representación (DTOs, ensambladores), puedes marcarlas como `@ModelViewController.View` y explicarlo en `comment`.

## Errores frecuentes

- Lógica de negocio dentro de los controladores (*fat controllers*): pertenece al modelo/servicios.
- Escribir `@ModelViewControllerPattern`: esa anotación no existe.

## Patrones relacionados

No se declara ninguno.

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`ModelViewController.java`](../../../src/main/java/org/jpatterns/jee/ModelViewController.java)
- Tests originales de JPatterns que usan este patrón: [`ModelViewControllerTest.java`](../../../src/test/java/org/jpatterns/jee/ModelViewControllerTest.java)
- [Referencia rápida](../referencia-rapida.md#modelviewcontroller)

---

← Anterior: [Data Access Object (DAO, Objeto de acceso a datos)](data-access-object.md) · Siguiente: [Null Object (Objeto nulo)](null-object.md) →
