package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 257]:</b> Provide a way to access the elements of an aggregate object
 * sequentially without exposing its underlying representation.
 * <p>
 * An iterator object knows how to traverse a collection and keeps track of the current position,
 * so clients can go over the elements without knowing how the collection is implemented.
 * <ul>
 * <li><b>Category:</b> Behavioral</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>Also known as:</b> Cursor</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>Access the contents of an aggregate without exposing its internal representation.</li>
 * <li>Support several simultaneous or different traversals of the same aggregate.</li>
 * <li>Provide a uniform interface to traverse different structures (polymorphic iteration).</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Aggregate} (on classes, interfaces and enums): Interface that declares the operation
 * to create an iterator (in Java, usually extends <code>Iterable</code>).</li>
 * <li>{@link ConcreteAggregate} (on classes, interfaces and enums): Collection that returns the
 * appropriate concrete iterator.</li>
 * <li>{@link Iterator} (on classes, interfaces and enums): Interface to traverse the elements (in
 * Java, <code>java.util.Iterator</code>, which you cannot annotate: annotate your own
 * sub-interface if you have one).</li>
 * <li>{@link ConcreteIterator} (on classes, interfaces and enums): Implements the traversal and
 * keeps the current position.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;IteratorPattern.Aggregate</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p><code>&#64;IteratorPattern</code> can mark a client or a class that both stores and traverses
 * data when roles are not separate.
 * <h2>Example</h2>
 * <pre>
 * &#64;IteratorPattern.Aggregate(comment = "Extends Iterable so it works with the for-each loop")
 * interface TurnOrder extends Iterable&lt;String&gt; {
 *   TurnIterator iterator();
 * }
 *
 * &#64;IteratorPattern.Iterator(comment = "Our own iterator type, compatible with java.util.Iterator")
 * interface TurnIterator extends Iterator&lt;String&gt; {
 *   int lap(); // extra operation not offered by java.util.Iterator
 * }
 *
 * &#64;IteratorPattern.ConcreteAggregate(participants = ClockwiseIterator.class)
 * class Table implements TurnOrder {
 *   private final String[] seats; // internal representation stays hidden
 *
 *   Table(String... seats) { this.seats = seats; }
 *
 *   public TurnIterator iterator() { return new ClockwiseIterator(seats, 2); }
 * }
 *
 * &#64;IteratorPattern.ConcreteIterator(comment = "Visits every seat clockwise, a fixed number of laps")
 * class ClockwiseIterator implements TurnIterator {
 *   private final String[] seats;
 *   private final int laps;
 *   private int position;
 *
 *   ClockwiseIterator(String[] seats, int laps) {
 *     this.seats = seats;
 *     this.laps = laps;
 *   }
 *
 *   public boolean hasNext() { return position &lt; seats.length * laps; }
 *
 *   public String next() {
 *     if (!hasNext()) {
 *       throw new NoSuchElementException();
 *     }
 *     return seats[position++ % seats.length];
 *   }
 *
 *   public int lap() { return position / seats.length; }
 *
 *   public void remove() { throw new UnsupportedOperationException(); }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/iterator/IteratorExampleTest.java">IteratorExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/IteratorStructure.gif" alt="Structure of the Iterator pattern
 * (IteratorStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/iterator.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/iterator.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-08-09
 * @see org.jpatterns.gof.CompositePattern
 * @see org.jpatterns.gof.FactoryMethodPattern
 * @see org.jpatterns.gof.MementoPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/iterator.md">Iterator
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.BEHAVIORAL,
    related = {CompositePattern.class, FactoryMethodPattern.class,
        MementoPattern.class})
public @interface IteratorPattern {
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
   * <b>Aggregate</b> role of the {@link IteratorPattern Iterator} pattern: Interface that declares
   * the operation to create an iterator (in Java, usually extends <code>Iterable</code>).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;IteratorPattern.Aggregate(comment = "Extends Iterable so it works with the for-each loop")
   * interface TurnOrder extends Iterable&lt;String&gt; { ... }
   * </pre>
   * @see IteratorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Aggregate {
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
   * <b>Iterator</b> role of the {@link IteratorPattern Iterator} pattern: Interface to traverse
   * the elements (in Java, <code>java.util.Iterator</code>, which you cannot annotate: annotate
   * your own sub-interface if you have one).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;IteratorPattern.Iterator(comment = "Our own iterator type, compatible with java.util.Iterator")
   * interface TurnIterator extends Iterator&lt;String&gt; { ... }
   * </pre>
   * @see IteratorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Iterator {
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
   * <b>ConcreteAggregate</b> role of the {@link IteratorPattern Iterator} pattern: Collection that
   * returns the appropriate concrete iterator.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;IteratorPattern.ConcreteAggregate(participants = ClockwiseIterator.class)
   * class Table implements TurnOrder { ... }
   * </pre>
   * @see IteratorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteAggregate {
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
   * <b>ConcreteIterator</b> role of the {@link IteratorPattern Iterator} pattern: Implements the
   * traversal and keeps the current position.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;IteratorPattern.ConcreteIterator(comment = "Visits every seat clockwise, a fixed number of laps")
   * class ClockwiseIterator implements TurnIterator { ... }
   * </pre>
   * @see IteratorPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteIterator {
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
