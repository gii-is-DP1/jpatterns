package org.jpatterns.examples.templatemethod;

import org.jpatterns.gof.TemplateMethodPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

// tag::example[]
@TemplateMethodPattern.AbstractClass
abstract class TurnBasedGame {
  final List<String> log = new ArrayList<String>();

  @TemplateMethodPattern.TemplateMethod(comment = "Fixed skeleton; final so subclasses cannot change it")
  public final String play(String... players) {
    setUp(players);
    int turn = 0;
    while (!isOver()) {
      playTurn(players[turn % players.length]);
      turn++;
    }
    return winner();
  }

  @TemplateMethodPattern.PrimitiveOperation
  protected abstract void setUp(String[] players);

  @TemplateMethodPattern.PrimitiveOperation
  protected abstract void playTurn(String player);

  @TemplateMethodPattern.PrimitiveOperation
  protected abstract boolean isOver();

  @TemplateMethodPattern.PrimitiveOperation(comment = "Hook: has a default implementation")
  protected String winner() { return "draw"; }
}

@TemplateMethodPattern.ConcreteClass
class CountToTen extends TurnBasedGame {
  private int counter;
  private String last;

  @TemplateMethodPattern.PrimitiveOperation
  protected void setUp(String[] players) { counter = 0; }

  @TemplateMethodPattern.PrimitiveOperation
  protected void playTurn(String player) {
    counter++;
    last = player;
    log.add(player + " says " + counter);
  }

  @TemplateMethodPattern.PrimitiveOperation
  protected boolean isOver() { return counter == 10; }

  @TemplateMethodPattern.PrimitiveOperation
  protected String winner() { return last; }
}
// end::example[]

public class TemplateMethodExampleTest {
  @Test
  public void theSkeletonCallsTheSubclassSteps() {
    CountToTen game = new CountToTen();
    assertEquals("luis", game.play("ana", "luis"));
    assertEquals(10, game.log.size());
  }
}
