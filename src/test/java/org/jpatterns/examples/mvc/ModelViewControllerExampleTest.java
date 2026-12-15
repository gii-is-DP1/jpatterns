package org.jpatterns.examples.mvc;

import org.jpatterns.jee.ModelViewController;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

// tag::example[]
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
// end::example[]

public class ModelViewControllerExampleTest {
  @Test
  public void theControllerCoordinatesModelAndView() {
    ScoreboardController controller =
        new ScoreboardController(new Scoreboard(), new ScoreboardTextView());
    controller.postResult("ana", 3);
    assertEquals("Scores: ana=3, luis=1", controller.postResult("luis", 1));
  }
}
