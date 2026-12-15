package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 127]:</b> Ensure a class only has one instance, and provide a global point of
 * access to it.
 * <p>
 * The class itself guarantees that only one instance exists (private constructor) and offers a
 * global access point to it (a static method or field).
 * <ul>
 * <li><b>Category:</b> Creational</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>There must be exactly one instance of a class and it must be accessible from a well-known
 * access point.</li>
 * <li>The single instance should be extensible by subclassing without changing the clients (rare
 * in practice).</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Singleton} (on classes, interfaces and enums): The class with a single instance.
 * Attribute <code>variation</code> tells whether the instance is created eagerly or lazily.</li>
 * <li>{@link SingletonMethod} (on methods): Placed on a METHOD: the static access method
 * (<code>getInstance()</code>).</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;SingletonPattern.Singleton</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p>Prefer <code>&#64;SingletonPattern.Singleton</code>, which records the variation;
 * <code>&#64;SingletonPattern</code> adds nothing here.
 * <h2>Example</h2>
 * <pre>
 * &#64;SingletonPattern.Singleton(variation = SingletonPattern.Variation.EAGER)
 * final class GameIdGenerator {
 *   private static final GameIdGenerator INSTANCE = new GameIdGenerator();
 *   private final AtomicLong next = new AtomicLong(1);
 *
 *   private GameIdGenerator() { }
 *
 *   &#64;SingletonPattern.SingletonMethod
 *   static GameIdGenerator getInstance() { return INSTANCE; }
 *
 *   long nextId() { return next.getAndIncrement(); }
 * }
 *
 * &#64;SingletonPattern.Singleton(
 *     variation = SingletonPattern.Variation.LAZY,
 *     comment = "Initialization-on-demand holder idiom: lazy and thread-safe")
 * final class RulesCatalog {
 *   private RulesCatalog() { }
 *
 *   private static class Holder {
 *     static final RulesCatalog INSTANCE = new RulesCatalog();
 *   }
 *
 *   &#64;SingletonPattern.SingletonMethod
 *   static RulesCatalog getInstance() { return Holder.INSTANCE; }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/singleton/SingletonExampleTest.java">SingletonExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/SingletonStructure.gif" alt="Structure of the Singleton pattern
 * (SingletonStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/singleton.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/singleton.md">Espa&ntilde;ol</a>
 *
 * @author Alex Gout
 * @since 2010-08-08
 * @see org.jpatterns.gof.AbstractFactoryPattern
 * @see org.jpatterns.gof.BuilderPattern
 * @see org.jpatterns.gof.PrototypePattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/singleton.md">Singleton
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.CREATIONAL,
    related = {AbstractFactoryPattern.class, BuilderPattern.class,
        PrototypePattern.class})
public @interface SingletonPattern {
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
   * <b>Singleton</b> role of the {@link SingletonPattern Singleton} pattern: The class with a
   * single instance. Attribute <code>variation</code> tells whether the instance is created
   * eagerly or lazily.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;SingletonPattern.Singleton(variation = SingletonPattern.Variation.EAGER)
   * final class GameIdGenerator { ... }
   * </pre>
   * @see SingletonPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Singleton {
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
     * <code>EAGER</code>: the instance is created when the class is initialised (static final
     * field). <code>LAZY</code> (default): it is created on the first call to the access method.
     * @return the variation of the pattern
     */
    Variation variation() default Variation.LAZY;
  }

  /**
   * <b>SingletonMethod</b> role of the {@link SingletonPattern Singleton} pattern: Placed on a
   * METHOD: the static access method (<code>getInstance()</code>).
   * <p>Can be placed on: methods.
   * <p>Example:
   * <pre>
   * &#64;SingletonPattern.SingletonMethod
   * static GameIdGenerator getInstance() { return INSTANCE; }
   * </pre>
   * @see SingletonPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.METHOD)
  @Documented
  public @interface SingletonMethod {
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
   * When the single instance is created.
   */
  public enum Variation {
    /**
     * On the first call to the access method. This is the default.
     */
    LAZY,
    /**
     * When the class is initialised (e.g. a <code>static final</code> field).
     */
    EAGER
  }
}
