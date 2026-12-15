package org.jpatterns.plopd;

import org.jpatterns.core.*;
import org.jpatterns.gof.*;

import java.lang.annotation.*;

/**
 * <b>Intent [PLoPD3, pg 5]:</b> A Null Object provides a surrogate for another object that shares
 * the same interface but does nothing.  Thus, the Null Object encapsulates the implementation
 * decisions of how to do nothing and hides those details from its collaborators.
 * <p>
 * Instead of using <code>null</code> to represent "nothing", use an object of the same interface
 * whose methods do nothing (or return neutral values). Clients no longer need <code>if (x !=
 * null)</code> checks.
 * <ul>
 * <li><b>Category:</b> Behavioral</li>
 * <li><b>Source:</b> Martin, Riehle &amp; Buschmann (eds.), <em>Pattern Languages of Program
 * Design 3</em> (1997)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums, fields, local
 * variables</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>An object needs a collaborator that may be absent, and "absent" means "do nothing".</li>
 * <li>You want to remove repeated null checks from clients.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link AbstractObject} (on classes, interfaces and enums): Interface (or abstract class)
 * shared by the real and the null objects.</li>
 * <li>{@link RealObject} (on classes, interfaces and enums): Implementation that really does
 * something.</li>
 * <li>{@link NullObject} (on classes, interfaces and enums): Implementation that does nothing
 * (neutral behaviour). Often a singleton, since it is stateless.</li>
 * <li>{@link Client} (on classes, interfaces and enums, fields, local variables): Uses the
 * AbstractObject without null checks. Can be placed on a type, a field or a local variable.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;NullObjectPattern.AbstractObject</code>. Always use the qualified
 * form <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p><code>&#64;NullObjectPattern</code> can also be placed on a field or local variable that
 * holds the null object. Source: <em>Pattern Languages of Program Design 3</em> (PLoPD3).
 * <h2>Example</h2>
 * <pre>
 * &#64;NullObjectPattern.AbstractObject
 * interface TurnTimer {
 *   void start(String player);
 *   int remainingSeconds();
 * }
 *
 * &#64;NullObjectPattern.RealObject
 * class CountdownTimer implements TurnTimer {
 *   private final int seconds;
 *   private int remaining;
 *
 *   CountdownTimer(int seconds) { this.seconds = seconds; }
 *
 *   public void start(String player) { remaining = seconds; }
 *   public int remainingSeconds() { return remaining; }
 * }
 *
 * &#64;NullObjectPattern.NullObject(comment = "Casual matches have no timer: it does nothing, safely")
 * final class NoTimer implements TurnTimer {
 *   static final NoTimer INSTANCE = new NoTimer(); // stateless, so it can be shared
 *
 *   private NoTimer() { }
 *
 *   public void start(String player) { }
 *   public int remainingSeconds() { return Integer.MAX_VALUE; }
 * }
 *
 * &#64;NullObjectPattern.Client
 * class MatchClock {
 *   &#64;NullObjectPattern.Client(comment = "Never null: no 'if (timer != null)' checks needed")
 *   private final TurnTimer timer;
 *
 *   MatchClock(TurnTimer timer) { this.timer = timer; }
 *
 *   String nextTurn(String player) {
 *     timer.start(player);
 *     return player + " has " + timer.remainingSeconds() + "s";
 *   }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/nullobject/NullObjectExampleTest.java">NullObjectExampleTest.java</a>.
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/null-object.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/null-object.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-09-01
 * @see org.jpatterns.gof.FlyweightPattern
 * @see org.jpatterns.gof.StrategyPattern
 * @see org.jpatterns.gof.SingletonPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/null-object.md">Null
 * Object user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD,
    ElementType.LOCAL_VARIABLE})
@Documented
@DesignPattern(
    source = Source.PLoPD3,
    type = Type.BEHAVIORAL,
    related = {FlyweightPattern.class, StrategyPattern.class,
        SingletonPattern.class})
public @interface NullObjectPattern {
  /**
   * Other classes that take part in the same instance of the pattern. It is documentation: the
   * compiler does not check that they really play a role. Default: none.
   * @return the other classes that take part in the pattern
   */
  public abstract Class[] participants() default {};

  /**
   * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
   * @return the explanatory comment
   */
  public abstract String comment() default "";

  /**
   * <b>AbstractObject</b> role of the {@link NullObjectPattern Null Object} pattern: Interface (or
   * abstract class) shared by the real and the null objects.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;NullObjectPattern.AbstractObject
   * interface TurnTimer { ... }
   * </pre>
   * @see NullObjectPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface AbstractObject {
    /**
     * Other classes that take part in the same instance of the pattern. It is documentation: the
     * compiler does not check that they really play a role. Default: none.
     * @return the other classes that take part in the pattern
     */
    public abstract Class[] participants() default {};

    /**
     * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
     * @return the explanatory comment
     */
    public abstract String comment() default "";
  }

  /**
   * <b>RealObject</b> role of the {@link NullObjectPattern Null Object} pattern: Implementation
   * that really does something.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;NullObjectPattern.RealObject
   * class CountdownTimer implements TurnTimer { ... }
   * </pre>
   * @see NullObjectPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface RealObject {
    /**
     * Other classes that take part in the same instance of the pattern. It is documentation: the
     * compiler does not check that they really play a role. Default: none.
     * @return the other classes that take part in the pattern
     */
    public abstract Class[] participants() default {};

    /**
     * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
     * @return the explanatory comment
     */
    public abstract String comment() default "";
  }

  /**
   * <b>NullObject</b> role of the {@link NullObjectPattern Null Object} pattern: Implementation
   * that does nothing (neutral behaviour). Often a singleton, since it is stateless.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;NullObjectPattern.NullObject(comment = "Casual matches have no timer: it does nothing, safely")
   * final class NoTimer implements TurnTimer { ... }
   * </pre>
   * @see NullObjectPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface NullObject {
    /**
     * Other classes that take part in the same instance of the pattern. It is documentation: the
     * compiler does not check that they really play a role. Default: none.
     * @return the other classes that take part in the pattern
     */
    public abstract Class[] participants() default {};

    /**
     * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
     * @return the explanatory comment
     */
    public abstract String comment() default "";
  }

  /**
   * <b>Client</b> role of the {@link NullObjectPattern Null Object} pattern: Uses the
   * AbstractObject without null checks. Can be placed on a type, a field or a local variable.
   * <p>Can be placed on: classes, interfaces and enums, fields, local variables.
   * <p>Example:
   * <pre>
   * &#64;NullObjectPattern.Client
   * class MatchClock { ... }
   * </pre>
   * @see NullObjectPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target({ElementType.TYPE, ElementType.FIELD,
      ElementType.LOCAL_VARIABLE})
  @Documented
  public @interface Client {
    /**
     * Other classes that take part in the same instance of the pattern. It is documentation: the
     * compiler does not check that they really play a role. Default: none.
     * @return the other classes that take part in the pattern
     */
    public abstract Class[] participants() default {};

    /**
     * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
     * @return the explanatory comment
     */
    public abstract String comment() default "";
  }
}
