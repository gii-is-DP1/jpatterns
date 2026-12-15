package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 223]:</b> Avoid coupling the sender of a request to its receiver by giving
 * more than one object a chance to handle the request. Chain the receiving objects and pass the
 * request along the chain until an object handles it.
 * <p>
 * Handlers are linked in a chain; a request travels along it until one handler deals with it (or
 * every handler gets a chance to act). The sender does not know which handler will process the
 * request.
 * <ul>
 * <li><b>Category:</b> Behavioral</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>More than one object may handle a request and the handler is not known a priori.</li>
 * <li>You want to issue a request to one of several objects without specifying the receiver
 * explicitly.</li>
 * <li>The set of handlers (and their order) should be configurable.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Handler} (on classes, interfaces and enums): Interface or abstract class that handles
 * requests and (optionally) knows its successor.</li>
 * <li>{@link ConcreteHandler} (on classes, interfaces and enums): Handles the requests it is
 * responsible for and forwards the rest. Set <code>defaultHandler = true</code> on the handler
 * that ends the chain.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;ChainOfResponsibilityPattern.Handler</code>. Always use the qualified
 * form <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p><code>&#64;ChainOfResponsibilityPattern</code> can mark the client that assembles the chain.
 * <h2>Example</h2>
 * <pre>
 * class Move {
 *   final String player;
 *   final int row;
 *   final int column;
 *
 *   Move(String player, int row, int column) {
 *     this.player = player;
 *     this.row = row;
 *     this.column = column;
 *   }
 * }
 *
 * &#64;ChainOfResponsibilityPattern.Handler(comment = "Each validator either rejects the move or passes it on")
 * abstract class MoveValidator {
 *   private MoveValidator next;
 *
 *   MoveValidator linkWith(MoveValidator next) {
 *     this.next = next;
 *     return next;
 *   }
 *
 *   String validate(Move move) {
 *     return next == null ? "OK" : next.validate(move);
 *   }
 * }
 *
 * &#64;ChainOfResponsibilityPattern.ConcreteHandler
 * class InsideBoardValidator extends MoveValidator {
 *   String validate(Move m) {
 *     if (m.row &lt; 0 || m.row &gt; 7 || m.column &lt; 0 || m.column &gt; 7) {
 *       return "Outside the board";
 *     }
 *     return super.validate(m);
 *   }
 * }
 *
 * &#64;ChainOfResponsibilityPattern.ConcreteHandler
 * class TurnValidator extends MoveValidator {
 *   private final String playerInTurn;
 *
 *   TurnValidator(String playerInTurn) { this.playerInTurn = playerInTurn; }
 *
 *   String validate(Move m) {
 *     if (!m.player.equals(playerInTurn)) {
 *       return "Not your turn";
 *     }
 *     return super.validate(m);
 *   }
 * }
 *
 * &#64;ChainOfResponsibilityPattern.ConcreteHandler(
 *     defaultHandler = true,
 *     comment = "Last link: accepts whatever reached the end of the chain")
 * class AcceptAllValidator extends MoveValidator {
 *   String validate(Move m) { return "OK"; }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/chainofresponsibility/ChainOfResponsibilityExampleTest.java">ChainOfResponsibilityExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/ChainOfResponsibilityStructure.gif" alt="Structure of the Chain of
 * Responsibility pattern (ChainOfResponsibilityStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/chain-of-responsibility.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/chain-of-responsibility.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-07-28
 * @see org.jpatterns.gof.CompositePattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/chain-of-responsibility.md">Chain
 * of Responsibility user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.BEHAVIORAL,
    related = {CompositePattern.class})
public @interface ChainOfResponsibilityPattern {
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
   * <b>Handler</b> role of the {@link ChainOfResponsibilityPattern Chain of Responsibility}
   * pattern: Interface or abstract class that handles requests and (optionally) knows its
   * successor.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;ChainOfResponsibilityPattern.Handler(comment = "Each validator either rejects the move or passes it on")
   * abstract class MoveValidator { ... }
   * </pre>
   * @see ChainOfResponsibilityPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Handler {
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
   * <b>ConcreteHandler</b> role of the {@link ChainOfResponsibilityPattern Chain of
   * Responsibility} pattern: Handles the requests it is responsible for and forwards the rest. Set
   * <code>defaultHandler = true</code> on the handler that ends the chain.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;ChainOfResponsibilityPattern.ConcreteHandler
   * class InsideBoardValidator extends MoveValidator { ... }
   * </pre>
   * @see ChainOfResponsibilityPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface ConcreteHandler {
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
     * <code>true</code> for the handler that is used when no other handler deals with the request
     * (usually the last one in the chain). Default <code>false</code>.
     * @return whether this is the default handler of the chain
     */
    boolean defaultHandler() default false;
  }
}
