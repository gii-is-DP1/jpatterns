package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 195]:</b> Use sharing to support large numbers of fine-grained objects
 * efficiently.
 * <p>
 * When there are huge numbers of similar small objects, share them: keep the <em>intrinsic</em>
 * state (identical for many uses) inside a shared immutable object, and pass the
 * <em>extrinsic</em> state (position, owner...) as parameters.
 * <ul>
 * <li><b>Category:</b> Structural</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>The application uses a large number of objects and storage costs are high.</li>
 * <li>Most of the object state can be made extrinsic.</li>
 * <li>Object identity does not matter to the application (shared objects will be
 * <code>==</code>).</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Flyweight} (on classes, interfaces and enums): Interface through which flyweights
 * receive the extrinsic state.</li>
 * <li>{@link ConcreteFlyweight} (on classes, interfaces and enums): Shared object; stores only
 * intrinsic state and must be immutable.</li>
 * <li>{@link UnsharedConcreteFlyweight} (on classes, interfaces and enums): Implements the
 * Flyweight interface but is not shared (it may hold extrinsic state or contain flyweights).</li>
 * <li>{@link FlyweightFactory} (on classes, interfaces and enums): Creates and manages the pool of
 * flyweights, returning the existing instance when there is one.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;FlyweightPattern.Flyweight</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p>Use the role annotations; <code>&#64;FlyweightPattern</code> can mark the client that
 * computes the extrinsic state.
 * <h2>Example</h2>
 * <pre>
 * &#64;FlyweightPattern.Flyweight(comment = "Operations receive the extrinsic state as parameters")
 * interface PieceSprite {
 *   String render(int row, int column);
 * }
 *
 * &#64;FlyweightPattern.ConcreteFlyweight(comment = "Intrinsic (shared, immutable) state: kind and color")
 * final class SharedPieceSprite implements PieceSprite {
 *   private final String kind;
 *   private final String color;
 *
 *   SharedPieceSprite(String kind, String color) {
 *     this.kind = kind;
 *     this.color = color;
 *   }
 *
 *   public String render(int row, int column) {
 *     return color + " " + kind + " at " + row + "," + column;
 *   }
 * }
 *
 * &#64;FlyweightPattern.UnsharedConcreteFlyweight(comment = "Holds extrinsic state and is never shared")
 * class PlacedPiece implements PieceSprite {
 *   private final PieceSprite sprite;
 *
 *   PlacedPiece(PieceSprite sprite) { this.sprite = sprite; }
 *
 *   public String render(int row, int column) { return "[" + sprite.render(row, column) + "]"; }
 * }
 *
 * &#64;FlyweightPattern.FlyweightFactory(participants = SharedPieceSprite.class)
 * class SpriteFactory {
 *   private final Map&lt;String, PieceSprite&gt; pool = new HashMap&lt;String, PieceSprite&gt;();
 *
 *   PieceSprite get(String kind, String color) {
 *     String key = kind + "/" + color;
 *     PieceSprite sprite = pool.get(key);
 *     if (sprite == null) {
 *       sprite = new SharedPieceSprite(kind, color);
 *       pool.put(key, sprite);
 *     }
 *     return sprite;
 *   }
 *
 *   int poolSize() { return pool.size(); }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/flyweight/FlyweightExampleTest.java">FlyweightExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/FlyweightStructure.gif" alt="Structure of the Flyweight pattern
 * (FlyweightStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/flyweight.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/flyweight.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-07-28
 * @see org.jpatterns.gof.CompositePattern
 * @see org.jpatterns.gof.StatePattern
 * @see org.jpatterns.gof.StrategyPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/flyweight.md">Flyweight
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.STRUCTURAL,
    related = {CompositePattern.class, StatePattern.class,
        StrategyPattern.class})
public @interface FlyweightPattern {
  /**
   * Other classes that take part in the same instance of the pattern. It is documentation: the
   * compiler does not check that they really play a role. Default: none.
   * @return the other classes that take part in the pattern
   */
  Class[] participants() default {};

  /**
   * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
   * @return the explanatory comment
   */
  String comment() default "";

  /**
   * <b>FlyweightFactory</b> role of the {@link FlyweightPattern Flyweight} pattern: Creates and
   * manages the pool of flyweights, returning the existing instance when there is one.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;FlyweightPattern.FlyweightFactory(participants = SharedPieceSprite.class)
   * class SpriteFactory { ... }
   * </pre>
   * @see FlyweightPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface FlyweightFactory {
    /**
     * Other classes that take part in the same instance of the pattern. It is documentation: the
     * compiler does not check that they really play a role. Default: none.
     * @return the other classes that take part in the pattern
     */
    Class[] participants() default {};

    /**
     * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
     * @return the explanatory comment
     */
    String comment() default "";
  }

  /**
   * <b>Flyweight</b> role of the {@link FlyweightPattern Flyweight} pattern: Interface through
   * which flyweights receive the extrinsic state.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;FlyweightPattern.Flyweight(comment = "Operations receive the extrinsic state as parameters")
   * interface PieceSprite { ... }
   * </pre>
   * @see FlyweightPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Flyweight {
    /**
     * Other classes that take part in the same instance of the pattern. It is documentation: the
     * compiler does not check that they really play a role. Default: none.
     * @return the other classes that take part in the pattern
     */
    Class[] participants() default {};

    /**
     * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
     * @return the explanatory comment
     */
    String comment() default "";
  }

  /**
   * <b>UnsharedConcreteFlyweight</b> role of the {@link FlyweightPattern Flyweight} pattern:
   * Implements the Flyweight interface but is not shared (it may hold extrinsic state or contain
   * flyweights).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;FlyweightPattern.UnsharedConcreteFlyweight(comment = "Holds extrinsic state and is never shared")
   * class PlacedPiece implements PieceSprite { ... }
   * </pre>
   * @see FlyweightPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface UnsharedConcreteFlyweight {
    /**
     * Other classes that take part in the same instance of the pattern. It is documentation: the
     * compiler does not check that they really play a role. Default: none.
     * @return the other classes that take part in the pattern
     */
    Class[] participants() default {};

    /**
     * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
     * @return the explanatory comment
     */
    String comment() default "";
  }

  /**
   * <b>ConcreteFlyweight</b> role of the {@link FlyweightPattern Flyweight} pattern: Shared
   * object; stores only intrinsic state and must be immutable.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;FlyweightPattern.ConcreteFlyweight(comment = "Intrinsic (shared, immutable) state: kind and color")
   * final class SharedPieceSprite implements PieceSprite { ... }
   * </pre>
   * @see FlyweightPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteFlyweight {
    /**
     * Other classes that take part in the same instance of the pattern. It is documentation: the
     * compiler does not check that they really play a role. Default: none.
     * @return the other classes that take part in the pattern
     */
    Class[] participants() default {};

    /**
     * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
     * @return the explanatory comment
     */
    String comment() default "";
  }
}
