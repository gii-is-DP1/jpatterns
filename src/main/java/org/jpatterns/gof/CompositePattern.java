package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 163]:</b> Compose objects into tree structures to represent whole-part
 * hierarchies. Composite lets clients treat individual objects and compositions of objects
 * uniformly.
 * <p>
 * Objects are organised as a tree in which a group (composite) and a single element (leaf) share
 * the same interface, so clients can treat both in exactly the same way, recursively.
 * <ul>
 * <li><b>Category:</b> Structural</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>You want to represent part-whole hierarchies (tournaments made of rounds made of matches,
 * menus, file systems...).</li>
 * <li>You want clients to ignore the difference between compositions and individual objects.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Component} (on classes, interfaces and enums): Common interface (or abstract class)
 * for leaves and composites.</li>
 * <li>{@link Leaf} (on classes, interfaces and enums): Element without children; implements the
 * operations directly.</li>
 * <li>{@link Composite} (on classes, interfaces and enums): Element with children (other
 * Components); implements the operations by delegating to its children.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;CompositePattern.Component</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p>Use the three role annotations; <code>&#64;CompositePattern</code> can mark the client that
 * builds or traverses the tree.
 * <h2>Example</h2>
 * <pre>
 * &#64;CompositePattern.Component(participants = {SingleMatch.class, Tournament.class})
 * interface Competition {
 *   int pointsOf(String player);
 * }
 *
 * &#64;CompositePattern.Leaf
 * class SingleMatch implements Competition {
 *   private final String winner;
 *
 *   SingleMatch(String winner) { this.winner = winner; }
 *
 *   public int pointsOf(String player) { return winner.equals(player) ? 3 : 0; }
 * }
 *
 * &#64;CompositePattern.Composite(comment = "A tournament (or a round) is made of other competitions")
 * class Tournament implements Competition {
 *   private final List&lt;Competition&gt; children = new ArrayList&lt;Competition&gt;();
 *
 *   Tournament add(Competition c) {
 *     children.add(c);
 *     return this;
 *   }
 *
 *   public int pointsOf(String player) {
 *     int total = 0;
 *     for (Competition c : children) {
 *       total += c.pointsOf(player); // uniform treatment of leaves and composites
 *     }
 *     return total;
 *   }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/composite/CompositeExampleTest.java">CompositeExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/CompositeStructure.gif" alt="Structure of the Composite pattern
 * (CompositeStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/composite.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/composite.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-07-28
 * @see org.jpatterns.gof.ChainOfResponsibilityPattern
 * @see org.jpatterns.gof.DecoratorPattern
 * @see org.jpatterns.gof.FlyweightPattern
 * @see org.jpatterns.gof.IteratorPattern
 * @see org.jpatterns.gof.VisitorPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/composite.md">Composite
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.STRUCTURAL,
    related = {ChainOfResponsibilityPattern.class, DecoratorPattern.class,
        FlyweightPattern.class, IteratorPattern.class, VisitorPattern.class})
public @interface CompositePattern {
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
   * <b>Component</b> role of the {@link CompositePattern Composite} pattern: Common interface (or
   * abstract class) for leaves and composites.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;CompositePattern.Component(participants = {SingleMatch.class, Tournament.class})
   * interface Competition { ... }
   * </pre>
   * @see CompositePattern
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
   * <b>Leaf</b> role of the {@link CompositePattern Composite} pattern: Element without children;
   * implements the operations directly.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;CompositePattern.Leaf
   * class SingleMatch implements Competition { ... }
   * </pre>
   * @see CompositePattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Leaf {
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
   * <b>Composite</b> role of the {@link CompositePattern Composite} pattern: Element with children
   * (other Components); implements the operations by delegating to its children.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;CompositePattern.Composite(comment = "A tournament (or a round) is made of other competitions")
   * class Tournament implements Competition { ... }
   * </pre>
   * @see CompositePattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Composite {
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
