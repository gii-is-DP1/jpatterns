package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 107]:</b> Define an interface for creating an object, but let subclasses
 * decide which class to instantiate. Factory Method lets a class defer instantiation to
 * subclasses.
 * <p>
 * A class declares a creation method and lets its <em>subclasses</em> decide which concrete class
 * to instantiate. The rest of the class works with the product through its interface.
 * <ul>
 * <li><b>Category:</b> Creational</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>Also known as:</b> Virtual Constructor</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>A class cannot anticipate the class of the objects it must create.</li>
 * <li>A class wants its subclasses to specify the objects it creates.</li>
 * <li>You want to localise the knowledge of which helper subclass is used.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Creator} (on classes, interfaces and enums): Declares the factory method (usually
 * abstract or with a default) and uses the product it returns.</li>
 * <li>{@link ConcreteCreator} (on classes, interfaces and enums): Overrides the factory method to
 * return a concrete product.</li>
 * <li>{@link Product} (on classes, interfaces and enums): Interface of the objects created by the
 * factory method.</li>
 * <li>{@link ConcreteProduct} (on classes, interfaces and enums): Implementation returned by a
 * concrete creator.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;FactoryMethodPattern.Creator</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p>All roles go on types; there is no method-level annotation for the factory method itself, so
 * name it in the <code>comment</code> of <code>&#64;FactoryMethodPattern.Creator</code>.
 * <h2>Example</h2>
 * <pre>
 * &#64;FactoryMethodPattern.Product
 * interface Board {
 *   int squares();
 * }
 *
 * &#64;FactoryMethodPattern.ConcreteProduct
 * class ChessBoard implements Board {
 *   public int squares() { return 64; }
 * }
 *
 * &#64;FactoryMethodPattern.ConcreteProduct
 * class CheckersBoard implements Board {
 *   public int squares() { return 100; } // international draughts
 * }
 *
 * &#64;FactoryMethodPattern.Creator(
 *     participants = Board.class,
 *     comment = "createBoard() is the factory method; start() uses it")
 * abstract class Game {
 *   // The factory method: subclasses decide which Board to instantiate.
 *   protected abstract Board createBoard();
 *
 *   public String start() {
 *     Board board = createBoard();
 *     return getClass().getSimpleName() + " on " + board.squares() + " squares";
 *   }
 * }
 *
 * &#64;FactoryMethodPattern.ConcreteCreator(participants = ChessBoard.class)
 * class ChessGame extends Game {
 *   protected Board createBoard() { return new ChessBoard(); }
 * }
 *
 * &#64;FactoryMethodPattern.ConcreteCreator(participants = CheckersBoard.class)
 * class CheckersGame extends Game {
 *   protected Board createBoard() { return new CheckersBoard(); }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/factorymethod/FactoryMethodExampleTest.java">FactoryMethodExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/FactoryMethodStructure.gif" alt="Structure of the Factory Method pattern
 * (FactoryMethodStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/factory-method.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/factory-method.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-08-09
 * @see org.jpatterns.gof.AbstractFactoryPattern
 * @see org.jpatterns.gof.TemplateMethodPattern
 * @see org.jpatterns.gof.PrototypePattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/factory-method.md">Factory
 * Method user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.CREATIONAL,
    related = {AbstractFactoryPattern.class, TemplateMethodPattern.class,
        PrototypePattern.class})
public @interface FactoryMethodPattern {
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
   * <b>Creator</b> role of the {@link FactoryMethodPattern Factory Method} pattern: Declares the
   * factory method (usually abstract or with a default) and uses the product it returns.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;FactoryMethodPattern.Creator(
   *     participants = Board.class,
   *     comment = "createBoard() is the factory method; start() uses it")
   * abstract class Game { ... }
   * </pre>
   * @see FactoryMethodPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Creator {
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
   * <b>Product</b> role of the {@link FactoryMethodPattern Factory Method} pattern: Interface of
   * the objects created by the factory method.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;FactoryMethodPattern.Product
   * interface Board { ... }
   * </pre>
   * @see FactoryMethodPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Product {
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
   * <b>ConcreteCreator</b> role of the {@link FactoryMethodPattern Factory Method} pattern:
   * Overrides the factory method to return a concrete product.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;FactoryMethodPattern.ConcreteCreator(participants = ChessBoard.class)
   * class ChessGame extends Game { ... }
   * </pre>
   * @see FactoryMethodPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteCreator {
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
   * <b>ConcreteProduct</b> role of the {@link FactoryMethodPattern Factory Method} pattern:
   * Implementation returned by a concrete creator.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;FactoryMethodPattern.ConcreteProduct
   * class ChessBoard implements Board { ... }
   * </pre>
   * @see FactoryMethodPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteProduct {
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
