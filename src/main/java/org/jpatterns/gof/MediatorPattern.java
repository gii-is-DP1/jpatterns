package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 273]:</b> Define an object that encapsulates how a set of objects interact.
 * Mediator promotes loose coupling by keeping objects from referring to each other explicitly, and
 * it lets you vary their interaction independently.
 * <p>
 * Instead of objects talking to each other directly (many-to-many), they talk to a mediator that
 * encapsulates the interaction rules (one-to-many). Colleagues only know the mediator.
 * <ul>
 * <li><b>Category:</b> Behavioral</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>A set of objects communicate in well-defined but complex ways, and the dependencies are hard
 * to understand.</li>
 * <li>Reusing an object is difficult because it refers to many others.</li>
 * <li>Behaviour distributed between several classes should be customisable without lots of
 * subclassing.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Mediator} (on classes, interfaces and enums): Interface for communicating with the
 * colleagues.</li>
 * <li>{@link ConcreteMediator} (on classes, interfaces and enums): Implements the cooperative
 * behaviour; knows and coordinates the colleagues.</li>
 * <li>{@link Colleague} (on classes, interfaces and enums): Abstract type of the objects that
 * communicate through the mediator.</li>
 * <li>{@link ConcreteColleague} (on classes, interfaces and enums): Each object that communicates
 * through the mediator instead of with other colleagues.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;MediatorPattern.Mediator</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p><code>&#64;MediatorPattern</code> can mark the client that creates the mediator and registers
 * the colleagues.
 * <h2>Example</h2>
 * <pre>
 * &#64;MediatorPattern.Mediator
 * interface Lobby {
 *   void join(LobbyMember member);
 *   void broadcast(LobbyMember from, String message);
 * }
 *
 * &#64;MediatorPattern.Colleague(comment = "Members only know the lobby, never each other")
 * abstract class LobbyMember {
 *   protected final Lobby lobby;
 *   final String name;
 *   final List&lt;String&gt; inbox = new ArrayList&lt;String&gt;();
 *
 *   LobbyMember(Lobby lobby, String name) {
 *     this.lobby = lobby;
 *     this.name = name;
 *     lobby.join(this);
 *   }
 *
 *   void say(String message) { lobby.broadcast(this, message); }
 *
 *   abstract void receive(String from, String message);
 * }
 *
 * &#64;MediatorPattern.ConcreteColleague
 * class Player extends LobbyMember {
 *   Player(Lobby lobby, String name) { super(lobby, name); }
 *   void receive(String from, String message) { inbox.add(from + ": " + message); }
 * }
 *
 * &#64;MediatorPattern.ConcreteColleague
 * class Spectator extends LobbyMember {
 *   Spectator(Lobby lobby, String name) { super(lobby, name); }
 *   void receive(String from, String message) { inbox.add("(watching) " + from + ": " + message); }
 * }
 *
 * &#64;MediatorPattern.ConcreteMediator(
 *     participants = {Player.class, Spectator.class},
 *     comment = "Encapsulates the interaction rules: spectators cannot talk to players")
 * class GameLobby implements Lobby {
 *   private final List&lt;LobbyMember&gt; members = new ArrayList&lt;LobbyMember&gt;();
 *
 *   public void join(LobbyMember member) { members.add(member); }
 *
 *   public void broadcast(LobbyMember from, String message) {
 *     for (LobbyMember m : members) {
 *       boolean allowed = !(from instanceof Spectator) || m instanceof Spectator;
 *       if (m != from &amp;&amp; allowed) {
 *         m.receive(from.name, message);
 *       }
 *     }
 *   }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/mediator/MediatorExampleTest.java">MediatorExampleTest.java</a>.
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/mediator.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/mediator.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-08-09
 * @see org.jpatterns.gof.FacadePattern
 * @see org.jpatterns.gof.ObserverPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/mediator.md">Mediator
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.BEHAVIORAL,
    related = {FacadePattern.class, ObserverPattern.class})
public @interface MediatorPattern {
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
   * <b>Mediator</b> role of the {@link MediatorPattern Mediator} pattern: Interface for
   * communicating with the colleagues.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;MediatorPattern.Mediator
   * interface Lobby { ... }
   * </pre>
   * @see MediatorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Mediator {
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
   * <b>Colleague</b> role of the {@link MediatorPattern Mediator} pattern: Abstract type of the
   * objects that communicate through the mediator.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;MediatorPattern.Colleague(comment = "Members only know the lobby, never each other")
   * abstract class LobbyMember { ... }
   * </pre>
   * @see MediatorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Colleague {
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
   * <b>ConcreteMediator</b> role of the {@link MediatorPattern Mediator} pattern: Implements the
   * cooperative behaviour; knows and coordinates the colleagues.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;MediatorPattern.ConcreteMediator(
   *     participants = {Player.class, Spectator.class},
   *     comment = "Encapsulates the interaction rules: spectators cannot talk to players")
   * class GameLobby implements Lobby { ... }
   * </pre>
   * @see MediatorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteMediator {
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
   * <b>ConcreteColleague</b> role of the {@link MediatorPattern Mediator} pattern: Each object
   * that communicates through the mediator instead of with other colleagues.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;MediatorPattern.ConcreteColleague
   * class Player extends LobbyMember { ... }
   * </pre>
   * @see MediatorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteColleague {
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
