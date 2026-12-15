package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 293]:</b> Define a one-to-many dependency between objects so that when one
 * object changes state, all its dependents are notified and updated automatically.
 * <p>
 * Observers subscribe to a subject; when the subject changes it notifies all of them
 * automatically. The subject only knows the observers through a small interface, so new observers
 * can be added without changing it.
 * <ul>
 * <li><b>Category:</b> Behavioral</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>Also known as:</b> Dependents, Publish-Subscribe</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>A change to one object requires changing others, and you do not know how many.</li>
 * <li>An object should notify others without making assumptions about who they are.</li>
 * <li>Event-driven designs: notifications, real-time updates, achievements, statistics.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Subject} (on classes, interfaces and enums): Knows its observers and provides the
 * operations to attach, detach and notify them.</li>
 * <li>{@link ConcreteSubject} (on classes, interfaces and enums): Stores the state of interest and
 * sends the notification when it changes.</li>
 * <li>{@link Observer} (on classes, interfaces and enums): Interface with the update/notification
 * operation.</li>
 * <li>{@link ConcreteObserver} (on classes, interfaces and enums): Reacts to the
 * notifications.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;ObserverPattern.Subject</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p><code>&#64;ObserverPattern</code> can mark the class that wires subjects and observers, or an
 * event class.
 * <h2>Example</h2>
 * <pre>
 * &#64;ObserverPattern.Observer
 * interface MatchListener {
 *   void matchFinished(String winner);
 * }
 *
 * &#64;ObserverPattern.Subject(comment = "Keeps the list of observers and notifies them")
 * abstract class ObservableMatch {
 *   private final List&lt;MatchListener&gt; listeners = new ArrayList&lt;MatchListener&gt;();
 *
 *   void subscribe(MatchListener l) { listeners.add(l); }
 *   void unsubscribe(MatchListener l) { listeners.remove(l); }
 *
 *   protected void notifyFinished(String winner) {
 *     for (MatchListener l : listeners) {
 *       l.matchFinished(winner);
 *     }
 *   }
 * }
 *
 * &#64;ObserverPattern.ConcreteSubject
 * class ChessMatch extends ObservableMatch {
 *   void checkmateBy(String player) {
 *     // ... update the state of the match ...
 *     notifyFinished(player);
 *   }
 * }
 *
 * &#64;ObserverPattern.ConcreteObserver
 * class Leaderboard implements MatchListener {
 *   final List&lt;String&gt; winners = new ArrayList&lt;String&gt;();
 *   public void matchFinished(String winner) { winners.add(winner); }
 * }
 *
 * &#64;ObserverPattern.ConcreteObserver
 * class AchievementTracker implements MatchListener {
 *   int victories;
 *   public void matchFinished(String winner) { victories++; }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/observer/ObserverExampleTest.java">ObserverExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/ObserverStructure.gif" alt="Structure of the Observer pattern
 * (ObserverStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/observer.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/observer.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-08-09
 * @see org.jpatterns.gof.MediatorPattern
 * @see org.jpatterns.gof.SingletonPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/observer.md">Observer
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.BEHAVIORAL,
    related = {MediatorPattern.class, SingletonPattern.class})
public @interface ObserverPattern {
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
   * <b>Observer</b> role of the {@link ObserverPattern Observer} pattern: Interface with the
   * update/notification operation.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;ObserverPattern.Observer
   * interface MatchListener { ... }
   * </pre>
   * @see ObserverPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Observer {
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
   * <b>Subject</b> role of the {@link ObserverPattern Observer} pattern: Knows its observers and
   * provides the operations to attach, detach and notify them.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;ObserverPattern.Subject(comment = "Keeps the list of observers and notifies them")
   * abstract class ObservableMatch { ... }
   * </pre>
   * @see ObserverPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Subject {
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
   * <b>ConcreteObserver</b> role of the {@link ObserverPattern Observer} pattern: Reacts to the
   * notifications.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;ObserverPattern.ConcreteObserver
   * class Leaderboard implements MatchListener { ... }
   * </pre>
   * @see ObserverPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteObserver {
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
   * <b>ConcreteSubject</b> role of the {@link ObserverPattern Observer} pattern: Stores the state
   * of interest and sends the notification when it changes.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;ObserverPattern.ConcreteSubject
   * class ChessMatch extends ObservableMatch { ... }
   * </pre>
   * @see ObserverPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteSubject {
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
