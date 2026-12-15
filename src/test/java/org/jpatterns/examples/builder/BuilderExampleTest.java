package org.jpatterns.examples.builder;

import org.jpatterns.gof.BuilderPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

// tag::example[]
@BuilderPattern.Product(comment = "Complex object with many optional parts")
class Match {
  final List<String> players = new ArrayList<String>();
  int maxPlayers;
  int turnSeconds;
  boolean ranked;
}

@BuilderPattern.Builder(participants = {Match.class, MatchDirector.class})
interface MatchBuilder {
  MatchBuilder reset();
  MatchBuilder maxPlayers(int n);
  MatchBuilder turnSeconds(int s);
  MatchBuilder ranked(boolean ranked);
  MatchBuilder addPlayer(String name);
  Match build();
}

@BuilderPattern.ConcreteBuilder
class StandardMatchBuilder implements MatchBuilder {
  private Match match = new Match();

  public MatchBuilder reset() { match = new Match(); return this; }
  public MatchBuilder maxPlayers(int n) { match.maxPlayers = n; return this; }
  public MatchBuilder turnSeconds(int s) { match.turnSeconds = s; return this; }
  public MatchBuilder ranked(boolean r) { match.ranked = r; return this; }

  public MatchBuilder addPlayer(String name) {
    if (match.players.size() == match.maxPlayers) {
      throw new IllegalStateException("Match is full");
    }
    match.players.add(name);
    return this;
  }

  public Match build() {
    Match result = match;
    reset();
    return result;
  }
}

@BuilderPattern.Director(comment = "Knows the construction steps of each kind of match")
class MatchDirector {
  private final MatchBuilder builder;

  MatchDirector(MatchBuilder builder) { this.builder = builder; }

  Match quickMatch(String host) {
    return builder.reset().maxPlayers(2).turnSeconds(30).ranked(false)
        .addPlayer(host).build();
  }

  Match rankedMatch(String host) {
    return builder.reset().maxPlayers(4).turnSeconds(90).ranked(true)
        .addPlayer(host).build();
  }
}
// end::example[]

public class BuilderExampleTest {
  @Test
  public void directorBuildsDifferentRepresentationsWithTheSameSteps() {
    MatchDirector director = new MatchDirector(new StandardMatchBuilder());
    Match quick = director.quickMatch("ana");
    Match ranked = director.rankedMatch("luis");
    assertEquals(2, quick.maxPlayers);
    assertTrue(ranked.ranked);
    assertEquals("luis", ranked.players.get(0));
  }
}
