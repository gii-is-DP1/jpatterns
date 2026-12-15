package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 151]:</b> Decouple an abstraction from its implementation so that the two can
 * vary independently.
 * <p>
 * Two hierarchies instead of one: the <em>abstraction</em> (what is done) holds a reference to an
 * <em>implementor</em> (how it is done). Both can be extended independently, avoiding a
 * combinatorial explosion of subclasses.
 * <ul>
 * <li><b>Category:</b> Structural</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>Also known as:</b> Handle/Body</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>You want to avoid a permanent binding between an abstraction and its implementation (e.g.
 * choose it at runtime).</li>
 * <li>Both the abstractions and their implementations should be extensible by subclassing.</li>
 * <li>Otherwise you would end up with classes such as EmailTurnNotification, AppTurnNotification,
 * EmailAchievementNotification...</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Abstraction} (on classes, interfaces and enums): Defines the high-level interface and
 * keeps the reference (the bridge) to an implementor.</li>
 * <li>{@link RefinedAbstraction} (on classes, interfaces and enums): Extends the abstraction.</li>
 * <li>{@link Implementor} (on classes, interfaces and enums): Interface of the low-level
 * implementation operations.</li>
 * <li>{@link ConcreteImplementor} (on classes, interfaces and enums): A concrete implementation
 * (platform, channel, driver...).</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;BridgePattern.Abstraction</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p>Prefer the four role annotations; <code>&#64;BridgePattern</code> can mark the client that
 * wires abstraction and implementor.
 * <h2>Example</h2>
 * <pre>
 * &#64;BridgePattern.Implementor(comment = "HOW a message is delivered")
 * interface MessageChannel {
 *   void deliver(String to, String text);
 * }
 *
 * &#64;BridgePattern.ConcreteImplementor
 * class EmailChannel implements MessageChannel {
 *   final List&lt;String&gt; sent = new ArrayList&lt;String&gt;();
 *   public void deliver(String to, String text) { sent.add("mail:" + to + ":" + text); }
 * }
 *
 * &#64;BridgePattern.ConcreteImplementor
 * class InAppChannel implements MessageChannel {
 *   final List&lt;String&gt; sent = new ArrayList&lt;String&gt;();
 *   public void deliver(String to, String text) { sent.add("app:" + to + ":" + text); }
 * }
 *
 * &#64;BridgePattern.Abstraction(
 *     participants = MessageChannel.class,
 *     comment = "WHAT is notified; holds the bridge to the implementor")
 * abstract class Notification {
 *   protected final MessageChannel channel; // the "bridge"
 *
 *   protected Notification(MessageChannel channel) { this.channel = channel; }
 *
 *   abstract void send(String player);
 * }
 *
 * &#64;BridgePattern.RefinedAbstraction
 * class YourTurnNotification extends Notification {
 *   YourTurnNotification(MessageChannel channel) { super(channel); }
 *   void send(String player) { channel.deliver(player, "It is your turn"); }
 * }
 *
 * &#64;BridgePattern.RefinedAbstraction
 * class AchievementNotification extends Notification {
 *   private final String achievement;
 *
 *   AchievementNotification(MessageChannel channel, String achievement) {
 *     super(channel);
 *     this.achievement = achievement;
 *   }
 *
 *   void send(String player) { channel.deliver(player, "Unlocked: " + achievement); }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/bridge/BridgeExampleTest.java">BridgeExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/BridgeStructure.gif" alt="Structure of the Bridge pattern
 * (BridgeStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/bridge.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/bridge.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-07-28
 * @see org.jpatterns.gof.AbstractFactoryPattern
 * @see org.jpatterns.gof.AdapterPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/bridge.md">Bridge
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.STRUCTURAL,
    related = {AbstractFactoryPattern.class, AdapterPattern.class})
public @interface BridgePattern {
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
   * <b>Abstraction</b> role of the {@link BridgePattern Bridge} pattern: Defines the high-level
   * interface and keeps the reference (the bridge) to an implementor.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;BridgePattern.Abstraction(
   *     participants = MessageChannel.class,
   *     comment = "WHAT is notified; holds the bridge to the implementor")
   * abstract class Notification { ... }
   * </pre>
   * @see BridgePattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Abstraction {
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
   * <b>RefinedAbstraction</b> role of the {@link BridgePattern Bridge} pattern: Extends the
   * abstraction.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;BridgePattern.RefinedAbstraction
   * class YourTurnNotification extends Notification { ... }
   * </pre>
   * @see BridgePattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface RefinedAbstraction {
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
   * <b>Implementor</b> role of the {@link BridgePattern Bridge} pattern: Interface of the
   * low-level implementation operations.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;BridgePattern.Implementor(comment = "HOW a message is delivered")
   * interface MessageChannel { ... }
   * </pre>
   * @see BridgePattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Implementor {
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
   * <b>ConcreteImplementor</b> role of the {@link BridgePattern Bridge} pattern: A concrete
   * implementation (platform, channel, driver...).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;BridgePattern.ConcreteImplementor
   * class EmailChannel implements MessageChannel { ... }
   * </pre>
   * @see BridgePattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteImplementor {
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
