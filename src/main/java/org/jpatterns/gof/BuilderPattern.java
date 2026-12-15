package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 97]:</b> Separate the construction of a complex object from its
 * representation so that the same construction process can create different representations.
 * <p>
 * A builder assembles a complex object step by step; a director knows the <em>order</em> of the
 * steps, so the same construction process can produce different representations or configurations.
 * <ul>
 * <li><b>Category:</b> Creational</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>The algorithm that creates the object must be independent of its parts and how they are
 * assembled.</li>
 * <li>The construction must allow different representations of the object.</li>
 * <li>A constructor would need many (optional) parameters or the object must be validated before
 * it is used.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Director} (on classes, interfaces and enums): Builds the product by calling the
 * builder steps in a given order (e.g. quickMatch(), rankedMatch()).</li>
 * <li>{@link Builder} (on classes, interfaces and enums): Interface (or abstract class) that
 * declares the construction steps.</li>
 * <li>{@link ConcreteBuilder} (on classes, interfaces and enums): Implements the steps, keeps the
 * partial product and returns the result (build()/getResult()).</li>
 * <li>{@link Product} (on classes, interfaces and enums): The complex object under
 * construction.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;BuilderPattern.Director</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p>Use <code>&#64;BuilderPattern</code> on a type for the common <em>fluent builder</em> idiom
 * (a static nested <code>Builder</code> class without director) when you do not want to annotate
 * every role.
 * <h2>Example</h2>
 * <pre>
 * &#64;BuilderPattern.Product(comment = "Complex object with many optional parts")
 * class Match {
 *   final List&lt;String&gt; players = new ArrayList&lt;String&gt;();
 *   int maxPlayers;
 *   int turnSeconds;
 *   boolean ranked;
 * }
 *
 * &#64;BuilderPattern.Builder(participants = {Match.class, MatchDirector.class})
 * interface MatchBuilder {
 *   MatchBuilder reset();
 *   MatchBuilder maxPlayers(int n);
 *   MatchBuilder turnSeconds(int s);
 *   MatchBuilder ranked(boolean ranked);
 *   MatchBuilder addPlayer(String name);
 *   Match build();
 * }
 *
 * &#64;BuilderPattern.ConcreteBuilder
 * class StandardMatchBuilder implements MatchBuilder {
 *   private Match match = new Match();
 *
 *   public MatchBuilder reset() { match = new Match(); return this; }
 *   public MatchBuilder maxPlayers(int n) { match.maxPlayers = n; return this; }
 *   public MatchBuilder turnSeconds(int s) { match.turnSeconds = s; return this; }
 *   public MatchBuilder ranked(boolean r) { match.ranked = r; return this; }
 *
 *   public MatchBuilder addPlayer(String name) {
 *     if (match.players.size() == match.maxPlayers) {
 *       throw new IllegalStateException("Match is full");
 *     }
 *     match.players.add(name);
 *     return this;
 *   }
 *
 *   public Match build() {
 *     Match result = match;
 *     reset();
 *     return result;
 *   }
 * }
 *
 * &#64;BuilderPattern.Director(comment = "Knows the construction steps of each kind of match")
 * class MatchDirector {
 *   private final MatchBuilder builder;
 *
 *   MatchDirector(MatchBuilder builder) { this.builder = builder; }
 *
 *   Match quickMatch(String host) {
 *     return builder.reset().maxPlayers(2).turnSeconds(30).ranked(false)
 *         .addPlayer(host).build();
 *   }
 *
 *   Match rankedMatch(String host) {
 *     return builder.reset().maxPlayers(4).turnSeconds(90).ranked(true)
 *         .addPlayer(host).build();
 *   }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/builder/BuilderExampleTest.java">BuilderExampleTest.java</a>.
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/builder.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/builder.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-08-09
 * @see org.jpatterns.gof.AbstractFactoryPattern
 * @see org.jpatterns.gof.CompositePattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/builder.md">Builder
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.CREATIONAL,
    related = {AbstractFactoryPattern.class, CompositePattern.class})
public @interface BuilderPattern {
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
   * <b>Director</b> role of the {@link BuilderPattern Builder} pattern: Builds the product by
   * calling the builder steps in a given order (e.g. quickMatch(), rankedMatch()).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;BuilderPattern.Director(comment = "Knows the construction steps of each kind of match")
   * class MatchDirector { ... }
   * </pre>
   * @see BuilderPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Director {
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
   * <b>Builder</b> role of the {@link BuilderPattern Builder} pattern: Interface (or abstract
   * class) that declares the construction steps.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;BuilderPattern.Builder(participants = {Match.class, MatchDirector.class})
   * interface MatchBuilder { ... }
   * </pre>
   * @see BuilderPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Builder {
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
   * <b>ConcreteBuilder</b> role of the {@link BuilderPattern Builder} pattern: Implements the
   * steps, keeps the partial product and returns the result (build()/getResult()).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;BuilderPattern.ConcreteBuilder
   * class StandardMatchBuilder implements MatchBuilder { ... }
   * </pre>
   * @see BuilderPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteBuilder {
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
   * <b>Product</b> role of the {@link BuilderPattern Builder} pattern: The complex object under
   * construction.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;BuilderPattern.Product(comment = "Complex object with many optional parts")
   * class Match { ... }
   * </pre>
   * @see BuilderPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Product {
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
