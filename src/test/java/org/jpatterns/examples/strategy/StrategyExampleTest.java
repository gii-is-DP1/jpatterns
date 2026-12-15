package org.jpatterns.examples.strategy;

import org.jpatterns.gof.StrategyPattern;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

// tag::example[]
@StrategyPattern.Strategy
interface MoveStrategy {
  int chooseColumn(List<Integer> freeColumns);
}

@StrategyPattern.ConcreteStrategy(comment = "Easy bot")
class FirstFreeColumn implements MoveStrategy {
  public int chooseColumn(List<Integer> free) { return free.get(0); }
}

@StrategyPattern.ConcreteStrategy(comment = "Medium bot: prefers the centre of the board")
class CentreFirst implements MoveStrategy {
  public int chooseColumn(List<Integer> free) {
    return free.contains(3) ? 3 : Collections.max(free);
  }
}

@StrategyPattern.Context
class Bot {
  @StrategyPattern.StrategyField(comment = "Can be replaced at runtime")
  private MoveStrategy strategy;

  Bot(MoveStrategy strategy) { this.strategy = strategy; }

  void setStrategy(MoveStrategy strategy) { this.strategy = strategy; }

  int play(List<Integer> freeColumns) { return strategy.chooseColumn(freeColumns); }
}
// end::example[]

public class StrategyExampleTest {
  @Test
  public void theContextDelegatesOnItsCurrentStrategy() {
    List<Integer> free = Arrays.asList(0, 3, 5);
    Bot bot = new Bot(new FirstFreeColumn());
    assertEquals(0, bot.play(free));
    bot.setStrategy(new CentreFirst());
    assertEquals(3, bot.play(free));
    // A lambda can also be a concrete strategy (but it cannot be annotated):
    bot.setStrategy(columns -> columns.get(columns.size() - 1));
    assertEquals(5, bot.play(free));
  }
}
