package org.jpatterns.examples.flyweight;

import org.jpatterns.gof.FlyweightPattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

// tag::example[]
@FlyweightPattern.Flyweight(comment = "Operations receive the extrinsic state as parameters")
interface PieceSprite {
  String render(int row, int column);
}

@FlyweightPattern.ConcreteFlyweight(comment = "Intrinsic (shared, immutable) state: kind and color")
final class SharedPieceSprite implements PieceSprite {
  private final String kind;
  private final String color;

  SharedPieceSprite(String kind, String color) {
    this.kind = kind;
    this.color = color;
  }

  public String render(int row, int column) {
    return color + " " + kind + " at " + row + "," + column;
  }
}

@FlyweightPattern.UnsharedConcreteFlyweight(comment = "Holds extrinsic state and is never shared")
class PlacedPiece implements PieceSprite {
  private final PieceSprite sprite;

  PlacedPiece(PieceSprite sprite) { this.sprite = sprite; }

  public String render(int row, int column) { return "[" + sprite.render(row, column) + "]"; }
}

@FlyweightPattern.FlyweightFactory(participants = SharedPieceSprite.class)
class SpriteFactory {
  private final Map<String, PieceSprite> pool = new HashMap<String, PieceSprite>();

  PieceSprite get(String kind, String color) {
    String key = kind + "/" + color;
    PieceSprite sprite = pool.get(key);
    if (sprite == null) {
      sprite = new SharedPieceSprite(kind, color);
      pool.put(key, sprite);
    }
    return sprite;
  }

  int poolSize() { return pool.size(); }
}
// end::example[]

public class FlyweightExampleTest {
  @Test
  public void identicalPiecesShareOneObject() {
    SpriteFactory factory = new SpriteFactory();
    for (int column = 0; column < 8; column++) {
      factory.get("pawn", "white").render(1, column);
      factory.get("pawn", "black").render(6, column);
    }
    assertEquals(2, factory.poolSize()); // 16 pawns, only 2 objects
    assertSame(factory.get("pawn", "white"), factory.get("pawn", "white"));
    assertEquals("[white pawn at 1,3]", new PlacedPiece(factory.get("pawn", "white")).render(1, 3));
  }
}
