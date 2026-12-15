package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 139]:</b> Convert the interface of a class into another interface clients
 * expect. Adapter lets classes work together that couldn't otherwise because of incompatible
 * interfaces.
 * <p>
 * An adapter sits between your code and a class with an incompatible interface (a legacy or
 * third-party class), translating calls so that both can work together without modifying either.
 * <ul>
 * <li><b>Category:</b> Structural</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>Also known as:</b> Wrapper</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>You want to use an existing class whose interface does not match the one you need.</li>
 * <li>You want to isolate your code from a library or external API that may change.</li>
 * <li>You need to reuse several existing subclasses without adapting each one (object
 * adapter).</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Adapter} (on classes, interfaces and enums): Implements the interface the client
 * expects (the <em>target</em>) and translates the calls to the adaptee. Attribute
 * <code>value</code> tells the variation (OBJECT, CLASS or DYNAMIC).</li>
 * <li>{@link Adaptee} (on classes, interfaces and enums): The existing class with the incompatible
 * interface. It is usually not annotated, because it does not know it is being adapted (and it is
 * often third-party code).</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;AdapterPattern.Adapter</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p>There is no role for the <em>target</em> interface or the client: mention them in the
 * <code>participants</code> of <code>&#64;AdapterPattern.Adapter</code>, or put
 * <code>&#64;AdapterPattern</code> on the target if you want it marked.
 * <h2>Example</h2>
 * <pre>
 * // Target: the interface our application expects.
 * interface RankingProvider {
 *   int eloOf(String username);
 * }
 *
 * // Third-party / legacy class with an incompatible interface.
 * &#64;AdapterPattern.Adaptee(comment = "Legacy service: works with numeric ids and returns a String")
 * class LegacyRatingService {
 *   private final Map&lt;Long, String&gt; ratings = new HashMap&lt;Long, String&gt;();
 *
 *   LegacyRatingService() { ratings.put(42L, "1850"); }
 *
 *   String fetchRating(long playerId) { return ratings.get(playerId); }
 *
 *   long idFor(String username) { return "ana".equals(username) ? 42L : -1L; }
 * }
 *
 * // Object adapter: wraps (composes) an instance of the adaptee.
 * &#64;AdapterPattern.Adapter(
 *     value = AdapterPattern.Variation.OBJECT,
 *     participants = {RankingProvider.class, LegacyRatingService.class})
 * class LegacyRatingAdapter implements RankingProvider {
 *   private final LegacyRatingService legacy;
 *
 *   LegacyRatingAdapter(LegacyRatingService legacy) { this.legacy = legacy; }
 *
 *   public int eloOf(String username) {
 *     return Integer.parseInt(legacy.fetchRating(legacy.idFor(username)));
 *   }
 * }
 *
 * // Class adapter: inherits from the adaptee and implements the target.
 * &#64;AdapterPattern.Adapter(AdapterPattern.Variation.CLASS)
 * class LegacyRatingClassAdapter extends LegacyRatingService implements RankingProvider {
 *   public int eloOf(String username) {
 *     return Integer.parseInt(fetchRating(idFor(username)));
 *   }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/adapter/AdapterExampleTest.java">AdapterExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/ObjectAdapterStructure.gif" alt="Structure of the Adapter pattern
 * (ObjectAdapterStructure)"></p>
 * <p><img src="doc-files/ClassAdapterStructure.gif" alt="Structure of the Adapter pattern
 * (ClassAdapterStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/adapter.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/adapter.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-07-28
 * @see org.jpatterns.gof.BridgePattern
 * @see org.jpatterns.gof.DecoratorPattern
 * @see org.jpatterns.gof.ProxyPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/adapter.md">Adapter
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.STRUCTURAL,
    related = {BridgePattern.class, DecoratorPattern.class, ProxyPattern.class})
public @interface AdapterPattern {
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
   * <b>Adapter</b> role of the {@link AdapterPattern Adapter} pattern: Implements the interface
   * the client expects (the <em>target</em>) and translates the calls to the adaptee. Attribute
   * <code>value</code> tells the variation (OBJECT, CLASS or DYNAMIC).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;AdapterPattern.Adapter(
   *     value = AdapterPattern.Variation.OBJECT,
   *     participants = {RankingProvider.class, LegacyRatingService.class})
   * class LegacyRatingAdapter implements RankingProvider { ... }
   * </pre>
   * @see AdapterPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Adapter {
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
     * <code>OBJECT</code> (default): the adapter holds a reference to the adaptee (composition).
     * <code>CLASS</code>: the adapter extends the adaptee (inheritance). <code>DYNAMIC</code>: the
     * adapter is generated at runtime, e.g. with <code>java.lang.reflect.Proxy</code>.
     * @return the value of the annotation
     */
    Variation value() default Variation.OBJECT;
  }

  /**
   * <b>Adaptee</b> role of the {@link AdapterPattern Adapter} pattern: The existing class with the
   * incompatible interface. It is usually not annotated, because it does not know it is being
   * adapted (and it is often third-party code).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;AdapterPattern.Adaptee(comment = "Legacy service: works with numeric ids and returns a String")
   * class LegacyRatingService { ... }
   * </pre>
   * @see AdapterPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Adaptee {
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
   * Kinds of adapter.
   */
  public enum Variation {
    /**
     * The adapter holds a reference to the adaptee (composition). This is the default.
     */
    OBJECT,
    /**
     * The adapter extends the adaptee (inheritance) and implements the target interface.
     */
    CLASS,
    /**
     * The adapter is generated at runtime, e.g. with <code>java.lang.reflect.Proxy</code>. See <a
     * href="https://www.javaspecialists.eu/archive/Issue108.html">The Java Specialists'
     * Newsletter, issue 108</a>.
     */
    DYNAMIC
  }
}
