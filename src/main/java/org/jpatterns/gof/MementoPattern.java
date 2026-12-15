package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 283]:</b> Without violating encapsulation, capture and externalize an
 * object's internal state so that the object can be restored to this state later.
 * <p>
 * An object (originator) produces a snapshot of its own state (memento) that someone else
 * (caretaker) keeps without being able to look inside. Later the originator can restore itself
 * from the snapshot.
 * <ul>
 * <li><b>Category:</b> Behavioral</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>Also known as:</b> Token</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>A snapshot of (part of) an object's state must be saved so it can be restored later (undo,
 * checkpoints, save game).</li>
 * <li>A direct interface to obtain the state would expose implementation details and break
 * encapsulation.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Originator} (on classes, interfaces and enums): Creates mementos of its current state
 * and uses them to restore itself.</li>
 * <li>{@link Memento} (on classes, interfaces and enums): The <em>narrow</em> interface of the
 * snapshot seen by the caretaker (it exposes nothing, or almost nothing).</li>
 * <li>{@link MementoImpl} (on classes, interfaces and enums): The implementation of the memento
 * that stores the state; only the originator can access it (typically a private nested class).
 * <b>Not available in JPatterns 0.0.1</b> (the version in Maven Central): there, annotate the
 * implementation with <code>&#64;MementoPattern.Memento</code> as well and explain it in
 * <code>comment</code>, as the example does.</li>
 * <li>{@link Caretaker} (on classes, interfaces and enums): Keeps the mementos (e.g. an undo
 * stack) but never operates on or examines their content.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;MementoPattern.Originator</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p><code>&#64;MementoPattern</code> can mark a client that coordinates originator and caretaker.
 * <h2>Example</h2>
 * <pre>
 * &#64;MementoPattern.Memento(comment = "Narrow interface: the caretaker cannot read or change the state")
 * interface BoardSnapshot {
 * }
 *
 * &#64;MementoPattern.Originator
 * class TicTacToeBoard {
 *   private char[] cells = "         ".toCharArray();
 *
 *   void mark(int cell, char symbol) { cells[cell] = symbol; }
 *
 *   String asText() { return new String(cells); }
 *
 *   BoardSnapshot save() { return new Snapshot(cells); }
 *
 *   void restore(BoardSnapshot snapshot) { cells = ((Snapshot) snapshot).copyOfCells(); }
 *
 *   &#64;MementoPattern.Memento(comment = "Implementation with the wide interface, only accessible to the originator")
 *   private static final class Snapshot implements BoardSnapshot {
 *     private final char[] savedCells;
 *
 *     Snapshot(char[] cells) { savedCells = Arrays.copyOf(cells, cells.length); }
 *
 *     char[] copyOfCells() { return Arrays.copyOf(savedCells, savedCells.length); }
 *   }
 * }
 *
 * &#64;MementoPattern.Caretaker(comment = "Stores snapshots without looking inside them")
 * class UndoStack {
 *   private final Deque&lt;BoardSnapshot&gt; snapshots = new ArrayDeque&lt;BoardSnapshot&gt;();
 *
 *   void push(BoardSnapshot s) { snapshots.push(s); }
 *   BoardSnapshot pop() { return snapshots.pop(); }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/memento/MementoExampleTest.java">MementoExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/MementoStructure.gif" alt="Structure of the Memento pattern
 * (MementoStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/memento.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/memento.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-08-09
 * @see org.jpatterns.gof.CommandPattern
 * @see org.jpatterns.gof.IteratorPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/memento.md">Memento
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.BEHAVIORAL,
    related = {CommandPattern.class, IteratorPattern.class})
public @interface MementoPattern {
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
   * <b>Originator</b> role of the {@link MementoPattern Memento} pattern: Creates mementos of its
   * current state and uses them to restore itself.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;MementoPattern.Originator
   * class TicTacToeBoard { ... }
   * </pre>
   * @see MementoPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Originator {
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
   * <b>Memento</b> role of the {@link MementoPattern Memento} pattern: The <em>narrow</em>
   * interface of the snapshot seen by the caretaker (it exposes nothing, or almost nothing).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;MementoPattern.Memento(comment = "Narrow interface: the caretaker cannot read or change the state")
   * interface BoardSnapshot { ... }
   * </pre>
   * @see MementoPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Memento {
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
   * <b>MementoImpl</b> role of the {@link MementoPattern Memento} pattern: The implementation of
   * the memento that stores the state; only the originator can access it (typically a private
   * nested class). <b>Not available in JPatterns 0.0.1</b> (the version in Maven Central): there,
   * annotate the implementation with <code>&#64;MementoPattern.Memento</code> as well and explain
   * it in <code>comment</code>, as the example does.
   * <p>Can be placed on: classes, interfaces and enums.
   * @see MementoPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface MementoImpl {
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
   * <b>Caretaker</b> role of the {@link MementoPattern Memento} pattern: Keeps the mementos (e.g.
   * an undo stack) but never operates on or examines their content.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;MementoPattern.Caretaker(comment = "Stores snapshots without looking inside them")
   * class UndoStack { ... }
   * </pre>
   * @see MementoPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Caretaker {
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
