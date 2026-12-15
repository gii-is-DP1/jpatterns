package org.jpatterns.examples.prototype;

import org.jpatterns.gof.PrototypePattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;

// tag::example[]
@PrototypePattern.Prototype(comment = "Pieces are created by copying a configured instance")
abstract class Piece {
  String color;
  int row;
  int column;

  @PrototypePattern.Operation(comment = "The cloning operation")
  abstract Piece copy();

  Piece placedAt(int row, int column) {
    Piece p = copy();
    p.row = row;
    p.column = column;
    return p;
  }
}

@PrototypePattern.ConcretePrototype
class Pawn extends Piece {
  Pawn(String color) { this.color = color; }

  private Pawn(Pawn other) { // copy constructor
    this.color = other.color;
    this.row = other.row;
    this.column = other.column;
  }

  @PrototypePattern.Operation
  Piece copy() { return new Pawn(this); }
}

@PrototypePattern.ConcretePrototype
class Knight extends Piece {
  Knight(String color) { this.color = color; }

  private Knight(Knight other) {
    this.color = other.color;
    this.row = other.row;
    this.column = other.column;
  }

  @PrototypePattern.Operation
  Piece copy() { return new Knight(this); }
}

// Client with a registry of prototypes ("prototype manager").
class PieceCatalog {
  private final Map<String, Piece> prototypes = new HashMap<String, Piece>();

  PieceCatalog() {
    prototypes.put("white-pawn", new Pawn("white"));
    prototypes.put("black-knight", new Knight("black"));
  }

  Piece create(String key, int row, int column) {
    return prototypes.get(key).placedAt(row, column);
  }
}
// end::example[]

public class PrototypeExampleTest {
  @Test
  public void newPiecesAreCopiesOfThePrototype() {
    PieceCatalog catalog = new PieceCatalog();
    Piece a = catalog.create("white-pawn", 1, 0);
    Piece b = catalog.create("white-pawn", 1, 1);
    assertNotSame(a, b);
    assertEquals("white", b.color);
    assertEquals(1, b.column);
  }
}
