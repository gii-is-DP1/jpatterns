package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 325]:</b> Define the skeleton of an algorithm in an operation, deferring some
 * steps to subclasses. Template Method lets subclasses redefine certain steps of an algorithm
 * without changing the algorithm's structure.
 * <p>
 * A superclass method fixes the skeleton of an algorithm and calls abstract (or overridable)
 * steps; subclasses implement those steps without changing the overall structure.
 * <ul>
 * <li><b>Category:</b> Behavioral</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums, methods</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>Implement the invariant parts of an algorithm once and let subclasses implement the parts
 * that vary.</li>
 * <li>Factor common behaviour of several subclasses to avoid code duplication.</li>
 * <li>Control the extension points of subclasses (<em>hooks</em>).</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link AbstractClass} (on classes, interfaces and enums): Defines the template method and
 * declares the primitive operations.</li>
 * <li>{@link ConcreteClass} (on classes, interfaces and enums): Implements the primitive
 * operations.</li>
 * <li>{@link TemplateMethod} (on methods): Placed on a METHOD: the method with the skeleton of the
 * algorithm (ideally <code>final</code>).</li>
 * <li>{@link PrimitiveOperation} (on methods): Placed on a METHOD: each step that subclasses
 * implement or may override (abstract operations and hooks).</li>
 * <li>{@link PrimitiveMethod} (on methods): <b>Deprecated</b> (misnamed): use
 * <code>PrimitiveOperation</code>.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;TemplateMethodPattern.AbstractClass</code>. Always use the qualified
 * form <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p>Unlike most pattern annotations, <code>&#64;TemplateMethodPattern</code> can also be put on a
 * <b>method</b>.
 * <h2>Example</h2>
 * <pre>
 * &#64;TemplateMethodPattern.AbstractClass
 * abstract class TurnBasedGame {
 *   final List&lt;String&gt; log = new ArrayList&lt;String&gt;();
 *
 *   &#64;TemplateMethodPattern.TemplateMethod(comment = "Fixed skeleton; final so subclasses cannot change it")
 *   public final String play(String... players) {
 *     setUp(players);
 *     int turn = 0;
 *     while (!isOver()) {
 *       playTurn(players[turn % players.length]);
 *       turn++;
 *     }
 *     return winner();
 *   }
 *
 *   &#64;TemplateMethodPattern.PrimitiveOperation
 *   protected abstract void setUp(String[] players);
 *
 *   &#64;TemplateMethodPattern.PrimitiveOperation
 *   protected abstract void playTurn(String player);
 *
 *   &#64;TemplateMethodPattern.PrimitiveOperation
 *   protected abstract boolean isOver();
 *
 *   &#64;TemplateMethodPattern.PrimitiveOperation(comment = "Hook: has a default implementation")
 *   protected String winner() { return "draw"; }
 * }
 *
 * &#64;TemplateMethodPattern.ConcreteClass
 * class CountToTen extends TurnBasedGame {
 *   private int counter;
 *   private String last;
 *
 *   &#64;TemplateMethodPattern.PrimitiveOperation
 *   protected void setUp(String[] players) { counter = 0; }
 *
 *   &#64;TemplateMethodPattern.PrimitiveOperation
 *   protected void playTurn(String player) {
 *     counter++;
 *     last = player;
 *     log.add(player + " says " + counter);
 *   }
 *
 *   &#64;TemplateMethodPattern.PrimitiveOperation
 *   protected boolean isOver() { return counter == 10; }
 *
 *   &#64;TemplateMethodPattern.PrimitiveOperation
 *   protected String winner() { return last; }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/templatemethod/TemplateMethodExampleTest.java">TemplateMethodExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/TemplateMethodStructure.gif" alt="Structure of the Template Method
 * pattern (TemplateMethodStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/template-method.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/template-method.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-07-28
 * @see org.jpatterns.gof.FactoryMethodPattern
 * @see org.jpatterns.gof.StrategyPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/template-method.md">Template
 * Method user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@Documented
@DesignPattern(type = Type.BEHAVIORAL,
    related = {FactoryMethodPattern.class, StrategyPattern.class})
public @interface TemplateMethodPattern {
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
   * <b>AbstractClass</b> role of the {@link TemplateMethodPattern Template Method} pattern:
   * Defines the template method and declares the primitive operations.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;TemplateMethodPattern.AbstractClass
   * abstract class TurnBasedGame { ... }
   * </pre>
   * @see TemplateMethodPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface AbstractClass {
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
   * <b>ConcreteClass</b> role of the {@link TemplateMethodPattern Template Method} pattern:
   * Implements the primitive operations.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;TemplateMethodPattern.ConcreteClass
   * class CountToTen extends TurnBasedGame { ... }
   * </pre>
   * @see TemplateMethodPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteClass {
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
   * <b>TemplateMethod</b> role of the {@link TemplateMethodPattern Template Method} pattern:
   * Placed on a METHOD: the method with the skeleton of the algorithm (ideally
   * <code>final</code>).
   * <p>Can be placed on: methods.
   * <p>Example:
   * <pre>
   * &#64;TemplateMethodPattern.TemplateMethod(comment = "Fixed skeleton; final so subclasses cannot change it")
   * public final String play(String... players) { ... }
   * </pre>
   * @see TemplateMethodPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.METHOD)
  @Documented
  public @interface TemplateMethod {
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
   * <b>PrimitiveMethod</b> role of the {@link TemplateMethodPattern Template Method} pattern:
   * <b>Deprecated</b> (misnamed): use <code>PrimitiveOperation</code>.
   * <p>Can be placed on: methods.
   *
   * @deprecated Misnamed, please use {@link PrimitiveOperation} instead.
   * @see TemplateMethodPattern
   */
  @Deprecated
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.METHOD)
  @Documented
  public @interface PrimitiveMethod {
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
   * <b>PrimitiveOperation</b> role of the {@link TemplateMethodPattern Template Method} pattern:
   * Placed on a METHOD: each step that subclasses implement or may override (abstract operations
   * and hooks).
   * <p>Can be placed on: methods.
   * <p>Example:
   * <pre>
   * &#64;TemplateMethodPattern.PrimitiveOperation
   * protected abstract void setUp(String[] players);
   * </pre>
   * @see TemplateMethodPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.METHOD)
  @Documented
  public @interface PrimitiveOperation {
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
