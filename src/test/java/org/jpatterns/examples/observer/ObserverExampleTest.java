package org.jpatterns.examples.observer;

import org.jpatterns.gof.ObserverPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

// tag::example[]
@ObserverPattern.Observer
interface MatchListener {
  void matchFinished(String winner);
}

@ObserverPattern.Subject(comment = "Keeps the list of observers and notifies them")
abstract class ObservableMatch {
  private final List<MatchListener> listeners = new ArrayList<MatchListener>();

  void subscribe(MatchListener l) { listeners.add(l); }
  void unsubscribe(MatchListener l) { listeners.remove(l); }

  protected void notifyFinished(String winner) {
    for (MatchListener l : listeners) {
      l.matchFinished(winner);
    }
  }
}

@ObserverPattern.ConcreteSubject
class ChessMatch extends ObservableMatch {
  void checkmateBy(String player) {
    // ... update the state of the match ...
    notifyFinished(player);
  }
}

@ObserverPattern.ConcreteObserver
class Leaderboard implements MatchListener {
  final List<String> winners = new ArrayList<String>();
  public void matchFinished(String winner) { winners.add(winner); }
}

@ObserverPattern.ConcreteObserver
class AchievementTracker implements MatchListener {
  int victories;
  public void matchFinished(String winner) { victories++; }
}
// end::example[]

public class ObserverExampleTest {
  @Test
  public void allObserversAreNotified() {
    ChessMatch match = new ChessMatch();
    Leaderboard board = new Leaderboard();
    AchievementTracker tracker = new AchievementTracker();
    match.subscribe(board);
    match.subscribe(tracker);
    match.checkmateBy("ana");
    assertEquals("ana", board.winners.get(0));
    assertEquals(1, tracker.victories);
  }
}
