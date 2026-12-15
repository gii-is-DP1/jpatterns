package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 331]:</b> Represent an operation to be performed on the elements of an object
 * structure. Visitor lets you define a new operation without changing the classes of the elements
 * on which it operates.
 * <p>
 * Operations over a stable class hierarchy are moved to separate visitor classes. Each element
 * <em>accepts</em> a visitor and calls the visit method for its own type (double dispatch), so new
 * operations can be added without touching the elements.
 * <ul>
 * <li><b>Category:</b> Behavioral</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>An object structure contains many classes with different interfaces and you want to perform
 * operations that depend on their concrete classes.</li>
 * <li>Many unrelated operations must be performed and you do not want to pollute the element
 * classes.</li>
 * <li>The element classes rarely change, but new operations are often added.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Visitor} (on classes, interfaces and enums): Declares one visit operation per
 * concrete element class.</li>
 * <li>{@link ConcreteVisitor} (on classes, interfaces and enums): Implements one operation for
 * every element (value, rendering, export...).</li>
 * <li>{@link Element} (on classes, interfaces and enums): Declares
 * <code>accept(visitor)</code>.</li>
 * <li>{@link ConcreteElement} (on classes, interfaces and enums): Implements <code>accept</code>
 * by calling the visit method for its own type.</li>
 * <li>{@link ObjectStructure} (on classes, interfaces and enums): Holds the elements and lets a
 * visitor go over them (collection, composite...).</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;VisitorPattern.Visitor</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p><code>&#64;VisitorPattern</code> can mark the client that applies the visitors.
 * <h2>Example</h2>
 * <pre>
 * &#64;VisitorPattern.Element
 * interface ChessPiece {
 *   &lt;R&gt; R accept(PieceVisitor&lt;R&gt; visitor);
 * }
 *
 * &#64;VisitorPattern.ConcreteElement
 * class Queen implements ChessPiece {
 *   public &lt;R&gt; R accept(PieceVisitor&lt;R&gt; v) { return v.visitQueen(this); }
 * }
 *
 * &#64;VisitorPattern.ConcreteElement
 * class Rook implements ChessPiece {
 *   public &lt;R&gt; R accept(PieceVisitor&lt;R&gt; v) { return v.visitRook(this); }
 * }
 *
 * &#64;VisitorPattern.ConcreteElement
 * class Pawn implements ChessPiece {
 *   public &lt;R&gt; R accept(PieceVisitor&lt;R&gt; v) { return v.visitPawn(this); }
 * }
 *
 * &#64;VisitorPattern.Visitor(comment = "One visit method per concrete element (double dispatch)")
 * interface PieceVisitor&lt;R&gt; {
 *   R visitQueen(Queen q);
 *   R visitRook(Rook r);
 *   R visitPawn(Pawn p);
 * }
 *
 * &#64;VisitorPattern.ConcreteVisitor(comment = "New operation added without touching the pieces")
 * class MaterialValue implements PieceVisitor&lt;Integer&gt; {
 *   public Integer visitQueen(Queen q) { return 9; }
 *   public Integer visitRook(Rook r) { return 5; }
 *   public Integer visitPawn(Pawn p) { return 1; }
 * }
 *
 * &#64;VisitorPattern.ConcreteVisitor
 * class Notation implements PieceVisitor&lt;String&gt; {
 *   public String visitQueen(Queen q) { return "Q"; }
 *   public String visitRook(Rook r) { return "R"; }
 *   public String visitPawn(Pawn p) { return ""; }
 * }
 *
 * &#64;VisitorPattern.ObjectStructure(comment = "Lets a visitor go over all its elements")
 * class Army {
 *   private final List&lt;ChessPiece&gt; pieces = new ArrayList&lt;ChessPiece&gt;();
 *
 *   Army add(ChessPiece p) {
 *     pieces.add(p);
 *     return this;
 *   }
 *
 *   int totalValue() {
 *     int total = 0;
 *     MaterialValue value = new MaterialValue();
 *     for (ChessPiece p : pieces) {
 *       total += p.accept(value);
 *     }
 *     return total;
 *   }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/visitor/VisitorExampleTest.java">VisitorExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/VisitorStructure.gif" alt="Structure of the Visitor pattern
 * (VisitorStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/visitor.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/visitor.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-08-09
 * @see org.jpatterns.gof.CompositePattern
 * @see org.jpatterns.gof.InterpreterPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/visitor.md">Visitor
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.BEHAVIORAL,
    related = {CompositePattern.class, InterpreterPattern.class})
public @interface VisitorPattern {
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
   * <b>Visitor</b> role of the {@link VisitorPattern Visitor} pattern: Declares one visit
   * operation per concrete element class.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;VisitorPattern.Visitor(comment = "One visit method per concrete element (double dispatch)")
   * interface PieceVisitor&lt;R&gt; { ... }
   * </pre>
   * @see VisitorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Visitor {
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
   * <b>ConcreteVisitor</b> role of the {@link VisitorPattern Visitor} pattern: Implements one
   * operation for every element (value, rendering, export...).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;VisitorPattern.ConcreteVisitor(comment = "New operation added without touching the pieces")
   * class MaterialValue implements PieceVisitor&lt;Integer&gt; { ... }
   * </pre>
   * @see VisitorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteVisitor {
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
   * <b>Element</b> role of the {@link VisitorPattern Visitor} pattern: Declares
   * <code>accept(visitor)</code>.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;VisitorPattern.Element
   * interface ChessPiece { ... }
   * </pre>
   * @see VisitorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Element {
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
   * <b>ConcreteElement</b> role of the {@link VisitorPattern Visitor} pattern: Implements
   * <code>accept</code> by calling the visit method for its own type.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;VisitorPattern.ConcreteElement
   * class Queen implements ChessPiece { ... }
   * </pre>
   * @see VisitorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteElement {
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
   * <b>ObjectStructure</b> role of the {@link VisitorPattern Visitor} pattern: Holds the elements
   * and lets a visitor go over them (collection, composite...).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;VisitorPattern.ObjectStructure(comment = "Lets a visitor go over all its elements")
   * class Army { ... }
   * </pre>
   * @see VisitorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ObjectStructure {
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
