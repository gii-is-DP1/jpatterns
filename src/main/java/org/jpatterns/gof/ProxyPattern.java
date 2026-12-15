package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 207]:</b> Provide a surrogate or placeholder for another object to control
 * access to it.
 * <p>
 * A proxy has the same interface as the real object and stands in front of it to control the
 * access: create it lazily (virtual), check permissions (protection), talk to it over the network
 * (remote), cache results, log calls...
 * <ul>
 * <li><b>Category:</b> Structural</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>Also known as:</b> Surrogate</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums, fields, local
 * variables</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>Virtual proxy: create expensive objects on demand.</li>
 * <li>Protection proxy: control access according to permissions.</li>
 * <li>Remote proxy: a local representative of an object in another address space.</li>
 * <li>Smart reference: extra actions on access (counting, locking, caching, logging,
 * transactions).</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Subject} (on classes, interfaces and enums): Interface shared by the real subject and
 * the proxy.</li>
 * <li>{@link RealSubject} (on classes, interfaces and enums): The real object the proxy
 * represents.</li>
 * <li>{@link Proxy} (on classes, interfaces and enums): Controls access to the real subject.
 * Attributes <code>type</code> (VIRTUAL, REMOTE, PROTECTION, UNDEFINED) and <code>variation</code>
 * (how the proxy is produced).</li>
 * <li>{@link Client} (on classes, interfaces and enums, fields, local variables): Code that uses
 * the subject without knowing whether it is a proxy. Can be placed on a type, a field or a local
 * variable.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;ProxyPattern.Subject</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p><code>&#64;ProxyPattern</code> can also be placed on a <b>field or local variable</b> that
 * holds a proxy (e.g. one created dynamically), and it has its own <code>variation</code>
 * attribute.
 * <h2>Example</h2>
 * <pre>
 * &#64;ProxyPattern.Subject
 * interface StatisticsService {
 *   String statsOf(String player);
 * }
 *
 * &#64;ProxyPattern.RealSubject(comment = "Expensive: aggregates every finished match")
 * class DatabaseStatisticsService implements StatisticsService {
 *   int calls;
 *
 *   public String statsOf(String player) {
 *     calls++;
 *     return player + ": 12 wins";
 *   }
 * }
 *
 * &#64;ProxyPattern.Proxy(
 *     type = ProxyPattern.Type.VIRTUAL,
 *     variation = ProxyPattern.Variation.STATIC_MANUAL,
 *     participants = DatabaseStatisticsService.class,
 *     comment = "Creates the real service lazily and caches the last answer")
 * class CachingStatisticsProxy implements StatisticsService {
 *   private DatabaseStatisticsService real; // created on first use
 *   private String lastPlayer;
 *   private String lastAnswer;
 *
 *   public String statsOf(String player) {
 *     if (player.equals(lastPlayer)) {
 *       return lastAnswer;
 *     }
 *     if (real == null) {
 *       real = new DatabaseStatisticsService();
 *     }
 *     lastPlayer = player;
 *     lastAnswer = real.statsOf(player);
 *     return lastAnswer;
 *   }
 *
 *   int realCalls() { return real == null ? 0 : real.calls; }
 * }
 *
 * &#64;ProxyPattern.Proxy(type = ProxyPattern.Type.PROTECTION)
 * class AdminOnlyStatisticsProxy implements StatisticsService {
 *   private final StatisticsService target;
 *   private final boolean admin;
 *
 *   AdminOnlyStatisticsProxy(StatisticsService target, boolean admin) {
 *     this.target = target;
 *     this.admin = admin;
 *   }
 *
 *   public String statsOf(String player) {
 *     if (!admin) {
 *       throw new SecurityException("Only admins can see statistics");
 *     }
 *     return target.statsOf(player);
 *   }
 * }
 *
 * &#64;ProxyPattern.Client
 * class ProfilePage {
 *   // Role annotations of Proxy can also mark fields and local variables.
 *   &#64;ProxyPattern.Client(comment = "Does not know whether it talks to a proxy")
 *   private final StatisticsService stats;
 *
 *   ProfilePage(StatisticsService stats) { this.stats = stats; }
 *
 *   String show(String player) { return stats.statsOf(player); }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/proxy/ProxyExampleTest.java">ProxyExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/ProxyStructure.gif" alt="Structure of the Proxy pattern
 * (ProxyStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/proxy.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/proxy.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-07-28
 * @see org.jpatterns.gof.AdapterPattern
 * @see org.jpatterns.gof.DecoratorPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/proxy.md">Proxy user
 * guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD,
    ElementType.LOCAL_VARIABLE})
@Documented
@DesignPattern(type = Type.STRUCTURAL,
    related = {AdapterPattern.class, DecoratorPattern.class})
public @interface ProxyPattern {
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
   * How the proxy is produced: <code>STATIC_MANUAL</code> (default, hand-written class),
   * <code>STATIC_GENERATED</code> (class generated at build time by a tool), <code>DYNAMIC</code>
   * (generated at runtime: <code>java.lang.reflect.Proxy</code>, CGLIB, ByteBuddy...).
   * @return the variation of the pattern
   */
  Variation variation() default Variation.STATIC_MANUAL;

  /**
   * <b>Subject</b> role of the {@link ProxyPattern Proxy} pattern: Interface shared by the real
   * subject and the proxy.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;ProxyPattern.Subject
   * interface StatisticsService { ... }
   * </pre>
   * @see ProxyPattern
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
   * <b>RealSubject</b> role of the {@link ProxyPattern Proxy} pattern: The real object the proxy
   * represents.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;ProxyPattern.RealSubject(comment = "Expensive: aggregates every finished match")
   * class DatabaseStatisticsService implements StatisticsService { ... }
   * </pre>
   * @see ProxyPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface RealSubject {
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
   * <b>Proxy</b> role of the {@link ProxyPattern Proxy} pattern: Controls access to the real
   * subject. Attributes <code>type</code> (VIRTUAL, REMOTE, PROTECTION, UNDEFINED) and
   * <code>variation</code> (how the proxy is produced).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;ProxyPattern.Proxy(
   *     type = ProxyPattern.Type.VIRTUAL,
   *     variation = ProxyPattern.Variation.STATIC_MANUAL,
   *     participants = DatabaseStatisticsService.class,
   *     comment = "Creates the real service lazily and caches the last answer")
   * class CachingStatisticsProxy implements StatisticsService { ... }
   * </pre>
   * @see ProxyPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Proxy {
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
     * Same meaning as the <code>variation</code> attribute of <code>&#64;ProxyPattern</code>.
     * @return the variation of the pattern
     */
    Variation variation() default Variation.STATIC_MANUAL;

    /**
     * Kind of proxy according to GoF: <code>VIRTUAL</code> (creates the real subject on demand),
     * <code>REMOTE</code> (represents an object in another process), <code>PROTECTION</code>
     * (checks access rights), <code>UNDEFINED</code> (default; e.g. smart references, caching,
     * logging).
     * @return the kind of proxy
     */
    Type type() default Type.UNDEFINED;
  }

  /**
   * <b>Client</b> role of the {@link ProxyPattern Proxy} pattern: Code that uses the subject
   * without knowing whether it is a proxy. Can be placed on a type, a field or a local variable.
   * <p>Can be placed on: classes, interfaces and enums, fields, local variables.
   * <p>Example:
   * <pre>
   * &#64;ProxyPattern.Client
   * class ProfilePage { ... }
   * </pre>
   * @see ProxyPattern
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
    Class[] participants() default {};

    /**
     * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
     * @return the explanatory comment
     */
    String comment() default "";
  }

  /**
   * How the proxy class is produced.
   */
  public static enum Variation {
    /**
     * Hand-written proxy class. This is the default.
     */
    STATIC_MANUAL,
    /**
     * Proxy class generated at build time by a tool.
     */
    STATIC_GENERATED,
    /**
     * Proxy generated at runtime (<code>java.lang.reflect.Proxy</code>, CGLIB, ByteBuddy, Spring
     * AOP...).
     */
    DYNAMIC
  }

  /**
   * Kinds of proxy described by GoF. Note that this nested enum hides {@link
   * org.jpatterns.core.Type}: write <code>ProxyPattern.Type.VIRTUAL</code>.
   */
  public static enum Type {
    /**
     * Not specified (e.g. smart references, caching or logging proxies). This is the default.
     */
    UNDEFINED,
    /**
     * Creates the expensive real subject on demand.
     */
    VIRTUAL,
    /**
     * Local representative of an object in another address space.
     */
    REMOTE,
    /**
     * Checks that the caller has the access rights required.
     */
    PROTECTION
  }
}
