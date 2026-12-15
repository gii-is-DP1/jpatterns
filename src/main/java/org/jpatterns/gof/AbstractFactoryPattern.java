package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 87]:</b> Provide an interface for creating families of related or dependent
 * objects without specifying their concrete classes.
 * <p>
 * A factory object creates a whole <em>family</em> of related objects (for example, a board and
 * its pieces) so that the client never instantiates concrete classes and cannot mix products of
 * different families by mistake.
 * <ul>
 * <li><b>Category:</b> Creational</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>Also known as:</b> Kit</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>The system must be independent of how its products are created and represented.</li>
 * <li>It must be configured with one of several families of products (themes, platforms,
 * providers...).</li>
 * <li>Products of the same family are designed to be used together and you want to enforce
 * it.</li>
 * <li>You want to expose a library of products revealing only their interfaces.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link AbstractFactory} (on classes, interfaces and enums): Interface (or abstract class)
 * that declares one creation method per kind of product.</li>
 * <li>{@link ConcreteFactory} (on classes, interfaces and enums): Implements the creation methods
 * for ONE family of products.</li>
 * <li>{@link AbstractProduct} (on classes, interfaces and enums): Interface of one kind of product
 * (e.g. Board, Piece).</li>
 * <li>{@link ConcreteProduct} (on classes, interfaces and enums): Product created by a concrete
 * factory; belongs to one family.</li>
 * <li>{@link FactoryMethod} (on methods): Placed on a METHOD: each creation method of the
 * factories. It is the only role of this pattern that goes on methods.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;AbstractFactoryPattern.AbstractFactory</code>. Always use the
 * qualified form <code>Pattern.Role</code>: many role names (<code>Client</code>,
 * <code>Context</code>, <code>Component</code>...) exist in several patterns. These annotations
 * are not inherited, so annotate every concrete class explicitly. Every annotation has the
 * optional attributes <code>participants</code> and <code>comment</code>.
 * <p>Use <code>&#64;AbstractFactoryPattern</code> on a type only when one class plays the whole
 * pattern and the role annotations would not add information; normally prefer the role
 * annotations.
 * <h2>Example</h2>
 * <pre>
 * &#64;AbstractFactoryPattern.AbstractProduct
 * interface Board {
 *   int size();
 * }
 *
 * &#64;AbstractFactoryPattern.AbstractProduct
 * interface Piece {
 *   String material();
 * }
 *
 * &#64;AbstractFactoryPattern.ConcreteProduct
 * class WoodenBoard implements Board {
 *   public int size() { return 8; }
 * }
 *
 * &#64;AbstractFactoryPattern.ConcreteProduct
 * class WoodenPiece implements Piece {
 *   public String material() { return "wood"; }
 * }
 *
 * &#64;AbstractFactoryPattern.ConcreteProduct
 * class MagneticTravelBoard implements Board {
 *   public int size() { return 6; }
 * }
 *
 * &#64;AbstractFactoryPattern.ConcreteProduct
 * class MagneticPiece implements Piece {
 *   public String material() { return "magnet"; }
 * }
 *
 * &#64;AbstractFactoryPattern.AbstractFactory(
 *     participants = {Board.class, Piece.class},
 *     comment = "Every factory creates a consistent family: board + pieces")
 * interface GameSetFactory {
 *   &#64;AbstractFactoryPattern.FactoryMethod
 *   Board createBoard();
 *
 *   &#64;AbstractFactoryPattern.FactoryMethod
 *   Piece createPiece();
 * }
 *
 * &#64;AbstractFactoryPattern.ConcreteFactory(participants = {WoodenBoard.class, WoodenPiece.class})
 * class ClassicSetFactory implements GameSetFactory {
 *   &#64;AbstractFactoryPattern.FactoryMethod
 *   public Board createBoard() { return new WoodenBoard(); }
 *
 *   &#64;AbstractFactoryPattern.FactoryMethod
 *   public Piece createPiece() { return new WoodenPiece(); }
 * }
 *
 * &#64;AbstractFactoryPattern.ConcreteFactory(participants = {MagneticTravelBoard.class, MagneticPiece.class})
 * class TravelSetFactory implements GameSetFactory {
 *   &#64;AbstractFactoryPattern.FactoryMethod
 *   public Board createBoard() { return new MagneticTravelBoard(); }
 *
 *   &#64;AbstractFactoryPattern.FactoryMethod
 *   public Piece createPiece() { return new MagneticPiece(); }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/abstractfactory/AbstractFactoryExampleTest.java">AbstractFactoryExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/AbstractFactoryStructure.gif" alt="Structure of the Abstract Factory
 * pattern (AbstractFactoryStructure)"></p>
 * <p><img src="doc-files/AbstractFactoryUserViewStructure.gif" alt="Structure of the Abstract
 * Factory pattern (AbstractFactoryUserViewStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/abstract-factory.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/abstract-factory.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz, Michael Hunger
 * @since 2010-08-09
 * @see org.jpatterns.gof.FactoryMethodPattern
 * @see org.jpatterns.gof.PrototypePattern
 * @see org.jpatterns.gof.SingletonPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/abstract-factory.md">Abstract
 * Factory user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.CREATIONAL,
    related = {FactoryMethodPattern.class, PrototypePattern.class,
        SingletonPattern.class})
public @interface AbstractFactoryPattern {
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
   * <b>AbstractProduct</b> role of the {@link AbstractFactoryPattern Abstract Factory} pattern:
   * Interface of one kind of product (e.g. Board, Piece).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;AbstractFactoryPattern.AbstractProduct
   * interface Board { ... }
   * </pre>
   * @see AbstractFactoryPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface AbstractProduct {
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
   * <b>ConcreteProduct</b> role of the {@link AbstractFactoryPattern Abstract Factory} pattern:
   * Product created by a concrete factory; belongs to one family.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;AbstractFactoryPattern.ConcreteProduct
   * class WoodenBoard implements Board { ... }
   * </pre>
   * @see AbstractFactoryPattern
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

  /**
   * <b>FactoryMethod</b> role of the {@link AbstractFactoryPattern Abstract Factory} pattern:
   * Placed on a METHOD: each creation method of the factories. It is the only role of this pattern
   * that goes on methods.
   * <p>Can be placed on: methods.
   * <p>Example:
   * <pre>
   * &#64;AbstractFactoryPattern.FactoryMethod
   * Board createBoard();
   * </pre>
   * @see AbstractFactoryPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.METHOD)
  @Documented
  public @interface FactoryMethod {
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
   * <b>AbstractFactory</b> role of the {@link AbstractFactoryPattern Abstract Factory} pattern:
   * Interface (or abstract class) that declares one creation method per kind of product.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;AbstractFactoryPattern.AbstractFactory(
   *     participants = {Board.class, Piece.class},
   *     comment = "Every factory creates a consistent family: board + pieces")
   * interface GameSetFactory { ... }
   * </pre>
   * @see AbstractFactoryPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface AbstractFactory {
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
   * <b>ConcreteFactory</b> role of the {@link AbstractFactoryPattern Abstract Factory} pattern:
   * Implements the creation methods for ONE family of products.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;AbstractFactoryPattern.ConcreteFactory(participants = {WoodenBoard.class, WoodenPiece.class})
   * class ClassicSetFactory implements GameSetFactory { ... }
   * </pre>
   * @see AbstractFactoryPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteFactory {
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
