package org.jpatterns.examples.chainofresponsibility;

import org.jpatterns.gof.ChainOfResponsibilityPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

// tag::example[]
class Move {
  final String player;
  final int row;
  final int column;

  Move(String player, int row, int column) {
    this.player = player;
    this.row = row;
    this.column = column;
  }
}

@ChainOfResponsibilityPattern.Handler(comment = "Each validator either rejects the move or passes it on")
abstract class MoveValidator {
  private MoveValidator next;

  MoveValidator linkWith(MoveValidator next) {
    this.next = next;
    return next;
  }

  String validate(Move move) {
    return next == null ? "OK" : next.validate(move);
  }
}

@ChainOfResponsibilityPattern.ConcreteHandler
class InsideBoardValidator extends MoveValidator {
  String validate(Move m) {
    if (m.row < 0 || m.row > 7 || m.column < 0 || m.column > 7) {
      return "Outside the board";
    }
    return super.validate(m);
  }
}

@ChainOfResponsibilityPattern.ConcreteHandler
class TurnValidator extends MoveValidator {
  private final String playerInTurn;

  TurnValidator(String playerInTurn) { this.playerInTurn = playerInTurn; }

  String validate(Move m) {
    if (!m.player.equals(playerInTurn)) {
      return "Not your turn";
    }
    return super.validate(m);
  }
}

@ChainOfResponsibilityPattern.ConcreteHandler(
    defaultHandler = true,
    comment = "Last link: accepts whatever reached the end of the chain")
class AcceptAllValidator extends MoveValidator {
  String validate(Move m) { return "OK"; }
}
// end::example[]

public class ChainOfResponsibilityExampleTest {
  @Test
  public void theRequestTravelsAlongTheChain() {
    MoveValidator chain = new InsideBoardValidator();
    chain.linkWith(new TurnValidator("ana")).linkWith(new AcceptAllValidator());
    assertEquals("Outside the board", chain.validate(new Move("ana", 9, 0)));
    assertEquals("Not your turn", chain.validate(new Move("luis", 1, 1)));
    assertEquals("OK", chain.validate(new Move("ana", 1, 1)));
  }
}
