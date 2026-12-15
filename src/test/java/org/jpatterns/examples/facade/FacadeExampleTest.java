package org.jpatterns.examples.facade;

import org.jpatterns.gof.FacadePattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

// tag::example[]
// Subsystem classes: they do NOT know the facade and need no annotation.
class PlayerRegistry {
  boolean exists(String player) { return !player.isEmpty(); }
}

class BoardFactory {
  String newBoard(String game) { return game + "-board"; }
}

class MatchRepository {
  final List<String> saved = new ArrayList<String>();
  void save(String match) { saved.add(match); }
}

@FacadePattern(
    participants = {PlayerRegistry.class, BoardFactory.class, MatchRepository.class},
    comment = "Single entry point to start a match; hides the order of the calls")
class MatchSetupFacade {
  private final PlayerRegistry players;
  private final BoardFactory boards;
  private final MatchRepository matches;

  MatchSetupFacade(PlayerRegistry p, BoardFactory b, MatchRepository m) {
    this.players = p;
    this.boards = b;
    this.matches = m;
  }

  String startMatch(String game, String host, String guest) {
    if (!players.exists(host) || !players.exists(guest)) {
      throw new IllegalArgumentException("Unknown player");
    }
    String match = host + " vs " + guest + " @ " + boards.newBoard(game);
    matches.save(match);
    return match;
  }
}
// end::example[]

public class FacadeExampleTest {
  @Test
  public void clientsUseOnlyTheFacade() {
    MatchRepository repo = new MatchRepository();
    MatchSetupFacade facade = new MatchSetupFacade(new PlayerRegistry(), new BoardFactory(), repo);
    assertEquals("ana vs luis @ chess-board", facade.startMatch("chess", "ana", "luis"));
    assertEquals(1, repo.saved.size());
  }
}
