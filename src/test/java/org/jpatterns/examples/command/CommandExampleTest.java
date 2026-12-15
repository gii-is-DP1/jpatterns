package org.jpatterns.examples.command;

import org.jpatterns.gof.CommandPattern;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.Assert.assertEquals;

// tag::example[]
@CommandPattern.Command(undoable = true)
interface GameCommand {
  void execute();
  void undo();
}

@CommandPattern.Receiver(comment = "Knows how to actually perform the operations")
class Board {
  private final String[][] cells = new String[8][8];

  void put(String piece, int r, int c) { cells[r][c] = piece; }
  String remove(int r, int c) { String p = cells[r][c]; cells[r][c] = null; return p; }
  String at(int r, int c) { return cells[r][c]; }
}

@CommandPattern.ConcreteCommand(participants = Board.class)
class MovePieceCommand implements GameCommand {
  private final Board board;
  private final int fromR, fromC, toR, toC;
  private String captured;

  MovePieceCommand(Board board, int fromR, int fromC, int toR, int toC) {
    this.board = board;
    this.fromR = fromR;
    this.fromC = fromC;
    this.toR = toR;
    this.toC = toC;
  }

  public void execute() {
    captured = board.remove(toR, toC);
    board.put(board.remove(fromR, fromC), toR, toC);
  }

  public void undo() {
    board.put(board.remove(toR, toC), fromR, fromC);
    if (captured != null) {
      board.put(captured, toR, toC);
    }
  }
}

@CommandPattern.Invoker(comment = "Executes commands and keeps the history for undo")
class TurnManager {
  private final Deque<GameCommand> history = new ArrayDeque<GameCommand>();

  void play(GameCommand command) {
    command.execute();
    history.push(command);
  }

  void undoLast() {
    if (!history.isEmpty()) {
      history.pop().undo();
    }
  }
}

@CommandPattern.Client(comment = "Creates the concrete commands and configures their receiver")
class MatchSession {
  final Board board = new Board();
  final TurnManager turns = new TurnManager();

  void move(int fromR, int fromC, int toR, int toC) {
    turns.play(new MovePieceCommand(board, fromR, fromC, toR, toC));
  }
}
// end::example[]

public class CommandExampleTest {
  @Test
  public void commandsCanBeExecutedAndUndone() {
    MatchSession session = new MatchSession();
    session.board.put("white-pawn", 1, 0);
    session.move(1, 0, 3, 0);
    assertEquals("white-pawn", session.board.at(3, 0));
    session.turns.undoLast();
    assertEquals("white-pawn", session.board.at(1, 0));
  }
}
