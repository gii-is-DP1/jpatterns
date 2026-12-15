package org.jpatterns.examples.abstractfactory;

import org.jpatterns.gof.AbstractFactoryPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

// tag::example[]
@AbstractFactoryPattern.AbstractProduct
interface Board {
  int size();
}

@AbstractFactoryPattern.AbstractProduct
interface Piece {
  String material();
}

@AbstractFactoryPattern.ConcreteProduct
class WoodenBoard implements Board {
  public int size() { return 8; }
}

@AbstractFactoryPattern.ConcreteProduct
class WoodenPiece implements Piece {
  public String material() { return "wood"; }
}

@AbstractFactoryPattern.ConcreteProduct
class MagneticTravelBoard implements Board {
  public int size() { return 6; }
}

@AbstractFactoryPattern.ConcreteProduct
class MagneticPiece implements Piece {
  public String material() { return "magnet"; }
}

@AbstractFactoryPattern.AbstractFactory(
    participants = {Board.class, Piece.class},
    comment = "Every factory creates a consistent family: board + pieces")
interface GameSetFactory {
  @AbstractFactoryPattern.FactoryMethod
  Board createBoard();

  @AbstractFactoryPattern.FactoryMethod
  Piece createPiece();
}

@AbstractFactoryPattern.ConcreteFactory(participants = {WoodenBoard.class, WoodenPiece.class})
class ClassicSetFactory implements GameSetFactory {
  @AbstractFactoryPattern.FactoryMethod
  public Board createBoard() { return new WoodenBoard(); }

  @AbstractFactoryPattern.FactoryMethod
  public Piece createPiece() { return new WoodenPiece(); }
}

@AbstractFactoryPattern.ConcreteFactory(participants = {MagneticTravelBoard.class, MagneticPiece.class})
class TravelSetFactory implements GameSetFactory {
  @AbstractFactoryPattern.FactoryMethod
  public Board createBoard() { return new MagneticTravelBoard(); }

  @AbstractFactoryPattern.FactoryMethod
  public Piece createPiece() { return new MagneticPiece(); }
}
// end::example[]

public class AbstractFactoryExampleTest {
  // The client only knows the abstract factory and the abstract products.
  private String describe(GameSetFactory factory) {
    return factory.createBoard().size() + "x" + factory.createPiece().material();
  }

  @Test
  public void eachFactoryCreatesAConsistentFamily() {
    assertEquals("8xwood", describe(new ClassicSetFactory()));
    assertEquals("6xmagnet", describe(new TravelSetFactory()));
  }
}
