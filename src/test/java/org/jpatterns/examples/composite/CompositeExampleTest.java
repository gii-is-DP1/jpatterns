package org.jpatterns.examples.composite;

import org.jpatterns.gof.CompositePattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

// tag::example[]
@CompositePattern.Component(participants = {SingleMatch.class, Tournament.class})
interface Competition {
  int pointsOf(String player);
}

@CompositePattern.Leaf
class SingleMatch implements Competition {
  private final String winner;

  SingleMatch(String winner) { this.winner = winner; }

  public int pointsOf(String player) { return winner.equals(player) ? 3 : 0; }
}

@CompositePattern.Composite(comment = "A tournament (or a round) is made of other competitions")
class Tournament implements Competition {
  private final List<Competition> children = new ArrayList<Competition>();

  Tournament add(Competition c) {
    children.add(c);
    return this;
  }

  public int pointsOf(String player) {
    int total = 0;
    for (Competition c : children) {
      total += c.pointsOf(player); // uniform treatment of leaves and composites
    }
    return total;
  }
}
// end::example[]

public class CompositeExampleTest {
  @Test
  public void clientsTreatLeavesAndCompositesUniformly() {
    Competition round1 = new Tournament().add(new SingleMatch("ana")).add(new SingleMatch("luis"));
    Competition round2 = new Tournament().add(new SingleMatch("ana"));
    Competition league = new Tournament().add(round1).add(round2);
    assertEquals(6, league.pointsOf("ana"));
    assertEquals(3, league.pointsOf("luis"));
  }
}
