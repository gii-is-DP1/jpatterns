package org.jpatterns.examples.memento;

import org.jpatterns.gof.MementoPattern;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

import static org.junit.Assert.assertEquals;

// tag::example[]
@MementoPattern.Memento(comment = "Narrow interface: the caretaker cannot read or change the state")
interface BoardSnapshot {
}

@MementoPattern.Originator
class TicTacToeBoard {
  private char[] cells = "         ".toCharArray();

  void mark(int cell, char symbol) { cells[cell] = symbol; }

  String asText() { return new String(cells); }

  BoardSnapshot save() { return new Snapshot(cells); }

  void restore(BoardSnapshot snapshot) { cells = ((Snapshot) snapshot).copyOfCells(); }

  @MementoPattern.Memento(comment = "Implementation with the wide interface, only accessible to the originator")
  private static final class Snapshot implements BoardSnapshot {
    private final char[] savedCells;

    Snapshot(char[] cells) { savedCells = Arrays.copyOf(cells, cells.length); }

    char[] copyOfCells() { return Arrays.copyOf(savedCells, savedCells.length); }
  }
}

@MementoPattern.Caretaker(comment = "Stores snapshots without looking inside them")
class UndoStack {
  private final Deque<BoardSnapshot> snapshots = new ArrayDeque<BoardSnapshot>();

  void push(BoardSnapshot s) { snapshots.push(s); }
  BoardSnapshot pop() { return snapshots.pop(); }
}
// end::example[]

public class MementoExampleTest {
  @Test
  public void theOriginatorCanBeRestoredToAPreviousState() {
    TicTacToeBoard board = new TicTacToeBoard();
    UndoStack undo = new UndoStack();
    board.mark(4, 'X');
    undo.push(board.save());
    board.mark(0, 'O');
    board.restore(undo.pop());
    assertEquals("    X    ", board.asText());
  }
}
