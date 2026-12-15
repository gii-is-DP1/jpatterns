package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 117]:</b> Specify the kinds of objects to create using a prototypical
 * instance, and create new objects by copying this prototype.
 * <p>
 * New objects are created by <em>copying</em> a configured instance (the prototype) instead of
 * calling <code>new</code> on a concrete class. A registry of prototypes lets you add new kinds of
 * objects at runtime.
 * <ul>
 * <li><b>Category:</b> Creational</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>The classes to instantiate are decided at runtime.</li>
 * <li>Creating an object from scratch is expensive or complex, and copying a configured one is
 * easier.</li>
 * <li>Instances of a class can have only a few combinations of state: keep one prototype per
 * combination.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Prototype} (on classes, interfaces and enums): Declares the operation used to copy
 * itself.</li>
 * <li>{@link ConcretePrototype} (on classes, interfaces and enums): Implements the copy (copy
 * constructor, <code>clone()</code>, serialization...).</li>
 * <li>{@link Operation} (on methods): Placed on a METHOD: the copy operation (<code>copy()</code>,
 * <code>clone()</code>...).</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;PrototypePattern.Prototype</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p>Use <code>&#64;PrototypePattern</code> on the client or prototype registry (prototype
 * manager), which has no role annotation of its own.
 * <h2>Example</h2>
 * <pre>
 * &#64;PrototypePattern.Prototype(comment = "Pieces are created by copying a configured instance")
 * abstract class Piece {
 *   String color;
 *   int row;
 *   int column;
 *
 *   &#64;PrototypePattern.Operation(comment = "The cloning operation")
 *   abstract Piece copy();
 *
 *   Piece placedAt(int row, int column) {
 *     Piece p = copy();
 *     p.row = row;
 *     p.column = column;
 *     return p;
 *   }
 * }
 *
 * &#64;PrototypePattern.ConcretePrototype
 * class Pawn extends Piece {
 *   Pawn(String color) { this.color = color; }
 *
 *   private Pawn(Pawn other) { // copy constructor
 *     this.color = other.color;
 *     this.row = other.row;
 *     this.column = other.column;
 *   }
 *
 *   &#64;PrototypePattern.Operation
 *   Piece copy() { return new Pawn(this); }
 * }
 *
 * &#64;PrototypePattern.ConcretePrototype
 * class Knight extends Piece {
 *   Knight(String color) { this.color = color; }
 *
 *   private Knight(Knight other) {
 *     this.color = other.color;
 *     this.row = other.row;
 *     this.column = other.column;
 *   }
 *
 *   &#64;PrototypePattern.Operation
 *   Piece copy() { return new Knight(this); }
 * }
 *
 * // Client with a registry of prototypes ("prototype manager").
 * class PieceCatalog {
 *   private final Map&lt;String, Piece&gt; prototypes = new HashMap&lt;String, Piece&gt;();
 *
 *   PieceCatalog() {
 *     prototypes.put("white-pawn", new Pawn("white"));
 *     prototypes.put("black-knight", new Knight("black"));
 *   }
 *
 *   Piece create(String key, int row, int column) {
 *     return prototypes.get(key).placedAt(row, column);
 *   }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/prototype/PrototypeExampleTest.java">PrototypeExampleTest.java</a>.
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/prototype.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/prototype.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-08-09
 * @see org.jpatterns.gof.AbstractFactoryPattern
 * @see org.jpatterns.gof.CompositePattern
 * @see org.jpatterns.gof.DecoratorPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/prototype.md">Prototype
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.CREATIONAL,
    related = {AbstractFactoryPattern.class, CompositePattern.class,
        DecoratorPattern.class})
public @interface PrototypePattern {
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
   * <b>Prototype</b> role of the {@link PrototypePattern Prototype} pattern: Declares the
   * operation used to copy itself.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;PrototypePattern.Prototype(comment = "Pieces are created by copying a configured instance")
   * abstract class Piece { ... }
   * </pre>
   * @see PrototypePattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Prototype {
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
   * <b>ConcretePrototype</b> role of the {@link PrototypePattern Prototype} pattern: Implements
   * the copy (copy constructor, <code>clone()</code>, serialization...).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;PrototypePattern.ConcretePrototype
   * class Pawn extends Piece { ... }
   * </pre>
   * @see PrototypePattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcretePrototype {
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
   * <b>Operation</b> role of the {@link PrototypePattern Prototype} pattern: Placed on a METHOD:
   * the copy operation (<code>copy()</code>, <code>clone()</code>...).
   * <p>Can be placed on: methods.
   * <p>Example:
   * <pre>
   * &#64;PrototypePattern.Operation(comment = "The cloning operation")
   * abstract Piece copy();
   * </pre>
   * @see PrototypePattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.METHOD)
  @Documented
  public @interface Operation {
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
