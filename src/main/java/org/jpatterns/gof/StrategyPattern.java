package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 315]:</b> Define a family of algorithms, encapsulate each one, and make them
 * interchangeable. Strategy lets the algorithm vary independently from clients that use it.
 * <p>
 * A family of interchangeable algorithms behind one interface; the context holds a reference to
 * one of them and can switch it at runtime, without <code>if/else</code> to choose the algorithm.
 * <ul>
 * <li><b>Category:</b> Behavioral</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>Also known as:</b> Policy</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>Many related classes differ only in their behaviour.</li>
 * <li>You need different variants of an algorithm (difficulty levels, scoring rules, sorting
 * criteria).</li>
 * <li>A class defines many behaviours as multiple conditional statements.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Context} (on classes, interfaces and enums): Uses a strategy through its
 * interface.</li>
 * <li>{@link Strategy} (on classes, interfaces and enums): Common interface of the
 * algorithms.</li>
 * <li>{@link ConcreteStrategy} (on classes, interfaces and enums): One algorithm.</li>
 * <li>{@link StrategyField} (on fields): Placed on a FIELD: the attribute of the context that
 * holds the current strategy. It is the only role of this pattern that goes on fields.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;StrategyPattern.Context</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p><code>&#64;StrategyPattern</code> can mark the class that selects or configures the
 * strategies (for instance a Spring <code>&#64;Configuration</code>).
 * <h2>Example</h2>
 * <pre>
 * &#64;StrategyPattern.Strategy
 * interface MoveStrategy {
 *   int chooseColumn(List&lt;Integer&gt; freeColumns);
 * }
 *
 * &#64;StrategyPattern.ConcreteStrategy(comment = "Easy bot")
 * class FirstFreeColumn implements MoveStrategy {
 *   public int chooseColumn(List&lt;Integer&gt; free) { return free.get(0); }
 * }
 *
 * &#64;StrategyPattern.ConcreteStrategy(comment = "Medium bot: prefers the centre of the board")
 * class CentreFirst implements MoveStrategy {
 *   public int chooseColumn(List&lt;Integer&gt; free) {
 *     return free.contains(3) ? 3 : Collections.max(free);
 *   }
 * }
 *
 * &#64;StrategyPattern.Context
 * class Bot {
 *   &#64;StrategyPattern.StrategyField(comment = "Can be replaced at runtime")
 *   private MoveStrategy strategy;
 *
 *   Bot(MoveStrategy strategy) { this.strategy = strategy; }
 *
 *   void setStrategy(MoveStrategy strategy) { this.strategy = strategy; }
 *
 *   int play(List&lt;Integer&gt; freeColumns) { return strategy.chooseColumn(freeColumns); }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/strategy/StrategyExampleTest.java">StrategyExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/StrategyStructure.gif" alt="Structure of the Strategy pattern
 * (StrategyStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/strategy.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/strategy.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-07-28
 * @see org.jpatterns.gof.FlyweightPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/strategy.md">Strategy
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.BEHAVIORAL,
    related = {FlyweightPattern.class})
public @interface StrategyPattern {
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
   * <b>Context</b> role of the {@link StrategyPattern Strategy} pattern: Uses a strategy through
   * its interface.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;StrategyPattern.Context
   * class Bot { ... }
   * </pre>
   * @see StrategyPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Context {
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
   * <b>Strategy</b> role of the {@link StrategyPattern Strategy} pattern: Common interface of the
   * algorithms.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;StrategyPattern.Strategy
   * interface MoveStrategy { ... }
   * </pre>
   * @see StrategyPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Strategy {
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
   * <b>StrategyField</b> role of the {@link StrategyPattern Strategy} pattern: Placed on a FIELD:
   * the attribute of the context that holds the current strategy. It is the only role of this
   * pattern that goes on fields.
   * <p>Can be placed on: fields.
   * <p>Example:
   * <pre>
   * &#64;StrategyPattern.StrategyField(comment = "Can be replaced at runtime")
   * private MoveStrategy strategy;
   * </pre>
   * @see StrategyPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.FIELD)
  @Documented
  public @interface StrategyField {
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
   * <b>ConcreteStrategy</b> role of the {@link StrategyPattern Strategy} pattern: One algorithm.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;StrategyPattern.ConcreteStrategy(comment = "Easy bot")
   * class FirstFreeColumn implements MoveStrategy { ... }
   * </pre>
   * @see StrategyPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteStrategy {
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
