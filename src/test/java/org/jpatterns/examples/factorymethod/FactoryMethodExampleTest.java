package org.jpatterns.examples.factorymethod;

import org.jpatterns.gof.FactoryMethodPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

// tag::example[]
@FactoryMethodPattern.Product
interface Board {
  int squares();
}

@FactoryMethodPattern.ConcreteProduct
class ChessBoard implements Board {
  public int squares() { return 64; }
}

@FactoryMethodPattern.ConcreteProduct
class CheckersBoard implements Board {
  public int squares() { return 100; } // international draughts
}

@FactoryMethodPattern.Creator(
    participants = Board.class,
    comment = "createBoard() is the factory method; start() uses it")
abstract class Game {
  // The factory method: subclasses decide which Board to instantiate.
  protected abstract Board createBoard();

  public String start() {
    Board board = createBoard();
    return getClass().getSimpleName() + " on " + board.squares() + " squares";
  }
}

@FactoryMethodPattern.ConcreteCreator(participants = ChessBoard.class)
class ChessGame extends Game {
  protected Board createBoard() { return new ChessBoard(); }
}

@FactoryMethodPattern.ConcreteCreator(participants = CheckersBoard.class)
class CheckersGame extends Game {
  protected Board createBoard() { return new CheckersBoard(); }
}
// end::example[]

public class FactoryMethodExampleTest {
  @Test
  public void subclassesDecideWhichProductIsCreated() {
    assertEquals("ChessGame on 64 squares", new ChessGame().start());
    assertEquals("CheckersGame on 100 squares", new CheckersGame().start());
  }
}
