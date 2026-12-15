package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 233]:</b> Encapsulate a request as an object, thereby letting you
 * parameterize clients with different requests, queue or log requests, and support undoable
 * operations.
 * <p>
 * A request becomes an object with an <code>execute()</code> method. Because it is an object, it
 * can be stored, queued, logged, sent elsewhere and, if it knows how, undone.
 * <ul>
 * <li><b>Category:</b> Behavioral</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>Also known as:</b> Action, Transaction</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>Parameterise objects with an action to perform (buttons, menu items, scheduled tasks).</li>
 * <li>Specify, queue and execute requests at different times.</li>
 * <li>Support undo/redo, or log changes so they can be reapplied.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Command} (on classes, interfaces and enums): Interface with the execution operation.
 * Set <code>undoable = true</code> when commands can be undone.</li>
 * <li>{@link ConcreteCommand} (on classes, interfaces and enums): Binds a receiver with an action;
 * stores what is needed to undo it.</li>
 * <li>{@link Invoker} (on classes, interfaces and enums): Asks the command to carry out the
 * request (button, scheduler, history manager).</li>
 * <li>{@link Receiver} (on classes, interfaces and enums): Knows how to perform the actual
 * work.</li>
 * <li>{@link Client} (on classes, interfaces and enums): Creates the concrete commands and sets
 * their receivers.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;CommandPattern.Command</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p>Use the role annotations; the pattern annotation carries metadata about related refactorings
 * (<em>Extract Method Object</em>, <em>Extract Parameter Object</em>).
 * <h2>Example</h2>
 * <pre>
 * &#64;CommandPattern.Command(undoable = true)
 * interface GameCommand {
 *   void execute();
 *   void undo();
 * }
 *
 * &#64;CommandPattern.Receiver(comment = "Knows how to actually perform the operations")
 * class Board {
 *   private final String[][] cells = new String[8][8];
 *
 *   void put(String piece, int r, int c) { cells[r][c] = piece; }
 *   String remove(int r, int c) { String p = cells[r][c]; cells[r][c] = null; return p; }
 *   String at(int r, int c) { return cells[r][c]; }
 * }
 *
 * &#64;CommandPattern.ConcreteCommand(participants = Board.class)
 * class MovePieceCommand implements GameCommand {
 *   private final Board board;
 *   private final int fromR, fromC, toR, toC;
 *   private String captured;
 *
 *   MovePieceCommand(Board board, int fromR, int fromC, int toR, int toC) {
 *     this.board = board;
 *     this.fromR = fromR;
 *     this.fromC = fromC;
 *     this.toR = toR;
 *     this.toC = toC;
 *   }
 *
 *   public void execute() {
 *     captured = board.remove(toR, toC);
 *     board.put(board.remove(fromR, fromC), toR, toC);
 *   }
 *
 *   public void undo() {
 *     board.put(board.remove(toR, toC), fromR, fromC);
 *     if (captured != null) {
 *       board.put(captured, toR, toC);
 *     }
 *   }
 * }
 *
 * &#64;CommandPattern.Invoker(comment = "Executes commands and keeps the history for undo")
 * class TurnManager {
 *   private final Deque&lt;GameCommand&gt; history = new ArrayDeque&lt;GameCommand&gt;();
 *
 *   void play(GameCommand command) {
 *     command.execute();
 *     history.push(command);
 *   }
 *
 *   void undoLast() {
 *     if (!history.isEmpty()) {
 *       history.pop().undo();
 *     }
 *   }
 * }
 *
 * &#64;CommandPattern.Client(comment = "Creates the concrete commands and configures their receiver")
 * class MatchSession {
 *   final Board board = new Board();
 *   final TurnManager turns = new TurnManager();
 *
 *   void move(int fromR, int fromC, int toR, int toC) {
 *     turns.play(new MovePieceCommand(board, fromR, fromC, toR, toC));
 *   }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/command/CommandExampleTest.java">CommandExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/CommandStructure.gif" alt="Structure of the Command pattern
 * (CommandStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/command.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/command.md">Espa&ntilde;ol</a>
 *
 * @author Michael Hunger
 * @since 2010-08-08
 * @see org.jpatterns.gof.CompositePattern
 * @see org.jpatterns.gof.MementoPattern
 * @see org.jpatterns.gof.PrototypePattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/command.md">Command
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(source = Source.GoF,
    type = Type.BEHAVIORAL,
    urls = {"https://en.wikipedia.org/wiki/Command_pattern",
        "https://refactoring.guru/design-patterns/command"},
    refactorings = {
        Refactoring.ExtractParameterObject,
        Refactoring.ExtractMethodObject},
    related = {CompositePattern.class, MementoPattern.class,
        PrototypePattern.class})

public @interface CommandPattern {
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
   * <b>Command</b> role of the {@link CommandPattern Command} pattern: Interface with the
   * execution operation. Set <code>undoable = true</code> when commands can be undone.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;CommandPattern.Command(undoable = true)
   * interface GameCommand { ... }
   * </pre>
   * @see CommandPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Command {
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
     * <code>true</code> if the commands of this hierarchy support undo. Default
     * <code>false</code>.
     * @return whether the commands can be undone
     */
    boolean undoable() default false;
  }

  /**
   * <b>ConcreteCommand</b> role of the {@link CommandPattern Command} pattern: Binds a receiver
   * with an action; stores what is needed to undo it.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;CommandPattern.ConcreteCommand(participants = Board.class)
   * class MovePieceCommand implements GameCommand { ... }
   * </pre>
   * @see CommandPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteCommand {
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
   * <b>Invoker</b> role of the {@link CommandPattern Command} pattern: Asks the command to carry
   * out the request (button, scheduler, history manager).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;CommandPattern.Invoker(comment = "Executes commands and keeps the history for undo")
   * class TurnManager { ... }
   * </pre>
   * @see CommandPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Invoker {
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
   * <b>Receiver</b> role of the {@link CommandPattern Command} pattern: Knows how to perform the
   * actual work.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;CommandPattern.Receiver(comment = "Knows how to actually perform the operations")
   * class Board { ... }
   * </pre>
   * @see CommandPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Receiver {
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
   * <b>Client</b> role of the {@link CommandPattern Command} pattern: Creates the concrete
   * commands and sets their receivers.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;CommandPattern.Client(comment = "Creates the concrete commands and configures their receiver")
   * class MatchSession { ... }
   * </pre>
   * @see CommandPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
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
}
