package org.jpatterns.examples.state;

import org.jpatterns.gof.StatePattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

// tag::example[]
@StatePattern.State
interface MatchState {
  MatchState join(Match match, String player);
  MatchState finish(Match match);
  String name();
}

@StatePattern.Context(comment = "Delegates the state-dependent behaviour to its current state")
class Match {
  private MatchState state = new WaitingForPlayers();
  int players;

  void join(String player) { state = state.join(this, player); }
  void finish() { state = state.finish(this); }
  String status() { return state.name(); }
}

@StatePattern.ConcreteState
class WaitingForPlayers implements MatchState {
  public MatchState join(Match m, String player) {
    m.players++;
    return m.players == 2 ? new InProgress() : this;
  }
  public MatchState finish(Match m) { throw new IllegalStateException("Not started"); }
  public String name() { return "WAITING"; }
}

@StatePattern.ConcreteState
class InProgress implements MatchState {
  public MatchState join(Match m, String player) { throw new IllegalStateException("Match is full"); }
  public MatchState finish(Match m) { return new Finished(); }
  public String name() { return "IN_PROGRESS"; }
}

@StatePattern.ConcreteState
class Finished implements MatchState {
  public MatchState join(Match m, String player) { throw new IllegalStateException("Match is over"); }
  public MatchState finish(Match m) { return this; }
  public String name() { return "FINISHED"; }
}
// end::example[]

public class StateExampleTest {
  @Test
  public void behaviourChangesWithTheState() {
    Match match = new Match();
    match.join("ana");
    assertEquals("WAITING", match.status());
    match.join("luis");
    assertEquals("IN_PROGRESS", match.status());
    match.finish();
    assertEquals("FINISHED", match.status());
  }

  @Test(expected = IllegalStateException.class)
  public void aFinishedMatchCannotBeJoined() {
    Match match = new Match();
    match.join("ana");
    match.join("luis");
    match.finish();
    match.join("eva");
  }
}
