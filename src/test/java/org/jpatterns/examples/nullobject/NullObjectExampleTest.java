package org.jpatterns.examples.nullobject;

import org.jpatterns.plopd.NullObjectPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

// tag::example[]
@NullObjectPattern.AbstractObject
interface TurnTimer {
  void start(String player);
  int remainingSeconds();
}

@NullObjectPattern.RealObject
class CountdownTimer implements TurnTimer {
  private final int seconds;
  private int remaining;

  CountdownTimer(int seconds) { this.seconds = seconds; }

  public void start(String player) { remaining = seconds; }
  public int remainingSeconds() { return remaining; }
}

@NullObjectPattern.NullObject(comment = "Casual matches have no timer: it does nothing, safely")
final class NoTimer implements TurnTimer {
  static final NoTimer INSTANCE = new NoTimer(); // stateless, so it can be shared

  private NoTimer() { }

  public void start(String player) { }
  public int remainingSeconds() { return Integer.MAX_VALUE; }
}

@NullObjectPattern.Client
class MatchClock {
  @NullObjectPattern.Client(comment = "Never null: no 'if (timer != null)' checks needed")
  private final TurnTimer timer;

  MatchClock(TurnTimer timer) { this.timer = timer; }

  String nextTurn(String player) {
    timer.start(player);
    return player + " has " + timer.remainingSeconds() + "s";
  }
}
// end::example[]

public class NullObjectExampleTest {
  @Test
  public void theClientDoesNotNeedNullChecks() {
    assertEquals("ana has 30s", new MatchClock(new CountdownTimer(30)).nextTurn("ana"));
    assertEquals("ana has " + Integer.MAX_VALUE + "s",
        new MatchClock(NoTimer.INSTANCE).nextTurn("ana"));
  }
}
