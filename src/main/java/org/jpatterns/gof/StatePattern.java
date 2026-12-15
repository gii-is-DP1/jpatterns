package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 305]:</b> Allow an object to alter its behavior when its internal state
 * changes. The object will appear to change its class.
 * <p>
 * Each state of an object becomes a class; the object (context) delegates the state-dependent
 * behaviour to its current state object and changes that object when it changes state, replacing
 * big <code>switch</code>/<code>if</code> blocks.
 * <ul>
 * <li><b>Category:</b> Behavioral</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>Also known as:</b> Objects for States</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>An object's behaviour depends on its state and must change at runtime.</li>
 * <li>Operations have large conditional statements that depend on the state (e.g. <code>switch
 * (status)</code> in many methods).</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Context} (on classes, interfaces and enums): The object whose behaviour changes;
 * holds the current state and delegates to it.</li>
 * <li>{@link State} (on classes, interfaces and enums): Interface of the state-dependent
 * behaviour.</li>
 * <li>{@link ConcreteState} (on classes, interfaces and enums): Behaviour for one state; usually
 * decides which state comes next.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;StatePattern.Context</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p><code>&#64;StatePattern</code> can mark an <code>enum</code> that implements the states with
 * constant-specific methods, if you do not use separate classes.
 * <h2>Example</h2>
 * <pre>
 * &#64;StatePattern.State
 * interface MatchState {
 *   MatchState join(Match match, String player);
 *   MatchState finish(Match match);
 *   String name();
 * }
 *
 * &#64;StatePattern.Context(comment = "Delegates the state-dependent behaviour to its current state")
 * class Match {
 *   private MatchState state = new WaitingForPlayers();
 *   int players;
 *
 *   void join(String player) { state = state.join(this, player); }
 *   void finish() { state = state.finish(this); }
 *   String status() { return state.name(); }
 * }
 *
 * &#64;StatePattern.ConcreteState
 * class WaitingForPlayers implements MatchState {
 *   public MatchState join(Match m, String player) {
 *     m.players++;
 *     return m.players == 2 ? new InProgress() : this;
 *   }
 *   public MatchState finish(Match m) { throw new IllegalStateException("Not started"); }
 *   public String name() { return "WAITING"; }
 * }
 *
 * &#64;StatePattern.ConcreteState
 * class InProgress implements MatchState {
 *   public MatchState join(Match m, String player) { throw new IllegalStateException("Match is full"); }
 *   public MatchState finish(Match m) { return new Finished(); }
 *   public String name() { return "IN_PROGRESS"; }
 * }
 *
 * &#64;StatePattern.ConcreteState
 * class Finished implements MatchState {
 *   public MatchState join(Match m, String player) { throw new IllegalStateException("Match is over"); }
 *   public MatchState finish(Match m) { return this; }
 *   public String name() { return "FINISHED"; }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/state/StateExampleTest.java">StateExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/StateStructure.gif" alt="Structure of the State pattern
 * (StateStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/state.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/state.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-08-09
 * @see org.jpatterns.gof.FlyweightPattern
 * @see org.jpatterns.gof.SingletonPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/state.md">State user
 * guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.BEHAVIORAL,
    related = {FlyweightPattern.class, SingletonPattern.class})
public @interface StatePattern {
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
   * <b>Context</b> role of the {@link StatePattern State} pattern: The object whose behaviour
   * changes; holds the current state and delegates to it.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;StatePattern.Context(comment = "Delegates the state-dependent behaviour to its current state")
   * class Match { ... }
   * </pre>
   * @see StatePattern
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
   * <b>State</b> role of the {@link StatePattern State} pattern: Interface of the state-dependent
   * behaviour.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;StatePattern.State
   * interface MatchState { ... }
   * </pre>
   * @see StatePattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface State {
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
   * <b>ConcreteState</b> role of the {@link StatePattern State} pattern: Behaviour for one state;
   * usually decides which state comes next.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;StatePattern.ConcreteState
   * class WaitingForPlayers implements MatchState { ... }
   * </pre>
   * @see StatePattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteState {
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
