package org.jpatterns.examples.singleton;

import org.jpatterns.gof.SingletonPattern;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

// tag::example[]
@SingletonPattern.Singleton(variation = SingletonPattern.Variation.EAGER)
final class GameIdGenerator {
  private static final GameIdGenerator INSTANCE = new GameIdGenerator();
  private final AtomicLong next = new AtomicLong(1);

  private GameIdGenerator() { }

  @SingletonPattern.SingletonMethod
  static GameIdGenerator getInstance() { return INSTANCE; }

  long nextId() { return next.getAndIncrement(); }
}

@SingletonPattern.Singleton(
    variation = SingletonPattern.Variation.LAZY,
    comment = "Initialization-on-demand holder idiom: lazy and thread-safe")
final class RulesCatalog {
  private RulesCatalog() { }

  private static class Holder {
    static final RulesCatalog INSTANCE = new RulesCatalog();
  }

  @SingletonPattern.SingletonMethod
  static RulesCatalog getInstance() { return Holder.INSTANCE; }
}
// end::example[]

public class SingletonExampleTest {
  @Test
  public void thereIsOnlyOneInstance() {
    assertSame(GameIdGenerator.getInstance(), GameIdGenerator.getInstance());
    assertSame(RulesCatalog.getInstance(), RulesCatalog.getInstance());
    long first = GameIdGenerator.getInstance().nextId();
    assertTrue(GameIdGenerator.getInstance().nextId() > first);
  }
}
