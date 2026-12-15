package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 175]:</b> Attach additional responsibilities to an object dynamically.
 * Decorators provide a flexible alternative to subclassing for extending functionality.
 * <p>
 * A decorator wraps an object that has the same interface and adds behaviour before or after
 * delegating to it. Decorators can be stacked at runtime, avoiding one subclass per combination of
 * features.
 * <ul>
 * <li><b>Category:</b> Structural</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>Also known as:</b> Wrapper</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>You want to add responsibilities to individual objects dynamically and transparently.</li>
 * <li>Responsibilities can be withdrawn or combined in different orders.</li>
 * <li>Extension by subclassing is impractical (too many combinations).</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Component} (on classes, interfaces and enums): Interface shared by the decorated
 * objects and the decorators.</li>
 * <li>{@link ConcreteComponent} (on classes, interfaces and enums): The original object to which
 * responsibilities are added.</li>
 * <li>{@link Decorator} (on classes, interfaces and enums): Implements Component and holds a
 * reference to the wrapped Component (usually abstract).</li>
 * <li>{@link ConcreteDecorator} (on classes, interfaces and enums): Adds a specific
 * responsibility.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;DecoratorPattern.Component</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p>Use the four role annotations; <code>&#64;DecoratorPattern</code> can mark the client that
 * composes the chain of decorators.
 * <h2>Example</h2>
 * <pre>
 * &#64;DecoratorPattern.Component
 * interface ScoreRule {
 *   int score(int capturedPieces);
 * }
 *
 * &#64;DecoratorPattern.ConcreteComponent
 * class BaseScore implements ScoreRule {
 *   public int score(int capturedPieces) { return capturedPieces * 10; }
 * }
 *
 * &#64;DecoratorPattern.Decorator(
 *     participants = ScoreRule.class,
 *     comment = "Is-a ScoreRule and has-a ScoreRule (the wrapped one)")
 * abstract class ScoreBonus implements ScoreRule {
 *   protected final ScoreRule wrapped;
 *
 *   protected ScoreBonus(ScoreRule wrapped) { this.wrapped = wrapped; }
 * }
 *
 * &#64;DecoratorPattern.ConcreteDecorator
 * class DoubleWeekendBonus extends ScoreBonus {
 *   DoubleWeekendBonus(ScoreRule wrapped) { super(wrapped); }
 *   public int score(int captured) { return wrapped.score(captured) * 2; }
 * }
 *
 * &#64;DecoratorPattern.ConcreteDecorator
 * class FirstGameBonus extends ScoreBonus {
 *   FirstGameBonus(ScoreRule wrapped) { super(wrapped); }
 *   public int score(int captured) { return wrapped.score(captured) + 50; }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/decorator/DecoratorExampleTest.java">DecoratorExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/DecoratorStructure.gif" alt="Structure of the Decorator pattern
 * (DecoratorStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/decorator.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/decorator.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-08-09
 * @see org.jpatterns.gof.AdapterPattern
 * @see org.jpatterns.gof.CompositePattern
 * @see org.jpatterns.gof.StrategyPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/decorator.md">Decorator
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.STRUCTURAL,
    related = {AdapterPattern.class, CompositePattern.class,
        StrategyPattern.class})
public @interface DecoratorPattern {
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
   * <b>Component</b> role of the {@link DecoratorPattern Decorator} pattern: Interface shared by
   * the decorated objects and the decorators.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;DecoratorPattern.Component
   * interface ScoreRule { ... }
   * </pre>
   * @see DecoratorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Component {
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
   * <b>Decorator</b> role of the {@link DecoratorPattern Decorator} pattern: Implements Component
   * and holds a reference to the wrapped Component (usually abstract).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;DecoratorPattern.Decorator(
   *     participants = ScoreRule.class,
   *     comment = "Is-a ScoreRule and has-a ScoreRule (the wrapped one)")
   * abstract class ScoreBonus implements ScoreRule { ... }
   * </pre>
   * @see DecoratorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Decorator {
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
   * <b>ConcreteComponent</b> role of the {@link DecoratorPattern Decorator} pattern: The original
   * object to which responsibilities are added.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;DecoratorPattern.ConcreteComponent
   * class BaseScore implements ScoreRule { ... }
   * </pre>
   * @see DecoratorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteComponent {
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
   * <b>ConcreteDecorator</b> role of the {@link DecoratorPattern Decorator} pattern: Adds a
   * specific responsibility.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;DecoratorPattern.ConcreteDecorator
   * class DoubleWeekendBonus extends ScoreBonus { ... }
   * </pre>
   * @see DecoratorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteDecorator {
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
