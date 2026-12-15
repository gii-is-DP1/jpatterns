package org.jpatterns.examples.iterator;

import org.jpatterns.gof.IteratorPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.Assert.assertEquals;

// tag::example[]
@IteratorPattern.Aggregate(comment = "Extends Iterable so it works with the for-each loop")
interface TurnOrder extends Iterable<String> {
  TurnIterator iterator();
}

@IteratorPattern.Iterator(comment = "Our own iterator type, compatible with java.util.Iterator")
interface TurnIterator extends Iterator<String> {
  int lap(); // extra operation not offered by java.util.Iterator
}

@IteratorPattern.ConcreteAggregate(participants = ClockwiseIterator.class)
class Table implements TurnOrder {
  private final String[] seats; // internal representation stays hidden

  Table(String... seats) { this.seats = seats; }

  public TurnIterator iterator() { return new ClockwiseIterator(seats, 2); }
}

@IteratorPattern.ConcreteIterator(comment = "Visits every seat clockwise, a fixed number of laps")
class ClockwiseIterator implements TurnIterator {
  private final String[] seats;
  private final int laps;
  private int position;

  ClockwiseIterator(String[] seats, int laps) {
    this.seats = seats;
    this.laps = laps;
  }

  public boolean hasNext() { return position < seats.length * laps; }

  public String next() {
    if (!hasNext()) {
      throw new NoSuchElementException();
    }
    return seats[position++ % seats.length];
  }

  public int lap() { return position / seats.length; }

  public void remove() { throw new UnsupportedOperationException(); }
}
// end::example[]

public class IteratorExampleTest {
  @Test
  public void clientsTraverseWithoutKnowingTheRepresentation() {
    List<String> turns = new ArrayList<String>();
    for (String player : new Table("ana", "luis", "eva")) {
      turns.add(player);
    }
    assertEquals(Arrays.asList("ana", "luis", "eva", "ana", "luis", "eva"), turns);
  }
}
