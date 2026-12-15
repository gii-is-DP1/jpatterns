package org.jpatterns.examples.visitor;

import org.jpatterns.gof.VisitorPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

// tag::example[]
@VisitorPattern.Element
interface ChessPiece {
  <R> R accept(PieceVisitor<R> visitor);
}

@VisitorPattern.ConcreteElement
class Queen implements ChessPiece {
  public <R> R accept(PieceVisitor<R> v) { return v.visitQueen(this); }
}

@VisitorPattern.ConcreteElement
class Rook implements ChessPiece {
  public <R> R accept(PieceVisitor<R> v) { return v.visitRook(this); }
}

@VisitorPattern.ConcreteElement
class Pawn implements ChessPiece {
  public <R> R accept(PieceVisitor<R> v) { return v.visitPawn(this); }
}

@VisitorPattern.Visitor(comment = "One visit method per concrete element (double dispatch)")
interface PieceVisitor<R> {
  R visitQueen(Queen q);
  R visitRook(Rook r);
  R visitPawn(Pawn p);
}

@VisitorPattern.ConcreteVisitor(comment = "New operation added without touching the pieces")
class MaterialValue implements PieceVisitor<Integer> {
  public Integer visitQueen(Queen q) { return 9; }
  public Integer visitRook(Rook r) { return 5; }
  public Integer visitPawn(Pawn p) { return 1; }
}

@VisitorPattern.ConcreteVisitor
class Notation implements PieceVisitor<String> {
  public String visitQueen(Queen q) { return "Q"; }
  public String visitRook(Rook r) { return "R"; }
  public String visitPawn(Pawn p) { return ""; }
}

@VisitorPattern.ObjectStructure(comment = "Lets a visitor go over all its elements")
class Army {
  private final List<ChessPiece> pieces = new ArrayList<ChessPiece>();

  Army add(ChessPiece p) {
    pieces.add(p);
    return this;
  }

  int totalValue() {
    int total = 0;
    MaterialValue value = new MaterialValue();
    for (ChessPiece p : pieces) {
      total += p.accept(value);
    }
    return total;
  }
}
// end::example[]

public class VisitorExampleTest {
  @Test
  public void visitorsAddOperationsToAStableHierarchy() {
    Army army = new Army().add(new Queen()).add(new Rook()).add(new Pawn()).add(new Pawn());
    assertEquals(16, army.totalValue());
    assertEquals("R", new Rook().accept(new Notation()));
  }
}
