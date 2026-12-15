package org.jpatterns.examples.decorator;

import org.jpatterns.gof.DecoratorPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

// tag::example[]
@DecoratorPattern.Component
interface ScoreRule {
  int score(int capturedPieces);
}

@DecoratorPattern.ConcreteComponent
class BaseScore implements ScoreRule {
  public int score(int capturedPieces) { return capturedPieces * 10; }
}

@DecoratorPattern.Decorator(
    participants = ScoreRule.class,
    comment = "Is-a ScoreRule and has-a ScoreRule (the wrapped one)")
abstract class ScoreBonus implements ScoreRule {
  protected final ScoreRule wrapped;

  protected ScoreBonus(ScoreRule wrapped) { this.wrapped = wrapped; }
}

@DecoratorPattern.ConcreteDecorator
class DoubleWeekendBonus extends ScoreBonus {
  DoubleWeekendBonus(ScoreRule wrapped) { super(wrapped); }
  public int score(int captured) { return wrapped.score(captured) * 2; }
}

@DecoratorPattern.ConcreteDecorator
class FirstGameBonus extends ScoreBonus {
  FirstGameBonus(ScoreRule wrapped) { super(wrapped); }
  public int score(int captured) { return wrapped.score(captured) + 50; }
}
// end::example[]

public class DecoratorExampleTest {
  @Test
  public void decoratorsAddResponsibilitiesAtRuntime() {
    ScoreRule rule = new FirstGameBonus(new DoubleWeekendBonus(new BaseScore()));
    assertEquals(3 * 10 * 2 + 50, rule.score(3));
    // The order of the decorators matters:
    ScoreRule other = new DoubleWeekendBonus(new FirstGameBonus(new BaseScore()));
    assertEquals((3 * 10 + 50) * 2, other.score(3));
  }
}
