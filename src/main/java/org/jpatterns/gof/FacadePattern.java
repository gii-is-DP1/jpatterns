package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 185]:</b> Provide a unified interface to a set of interfaces in a subsystem.
 * Facade defines a higher-level interface that makes the subsystem easier to use.
 * <p>
 * A facade offers a simple, high-level entry point to a subsystem made of several classes. Clients
 * use the facade; the subsystem classes do not know it exists.
 * <ul>
 * <li><b>Category:</b> Structural</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>You want to provide a simple interface to a complex subsystem.</li>
 * <li>You want to reduce the dependencies between clients and the classes of a subsystem.</li>
 * <li>You want to layer your system: each layer is accessed through a facade.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <p>This pattern has no role annotations.
 * <h2>How to annotate</h2>
 * <p>Put <code>&#64;FacadePattern</code> on the class that plays the pattern and list the other
 * classes in <code>participants</code>. Use <code>comment</code> to explain the design decision.
 * <p>Facade has <b>no role annotations</b>: put <code>&#64;FacadePattern</code> on the facade
 * class and list the subsystem classes in <code>participants</code>. Subsystem classes are not
 * annotated.
 * <h2>Example</h2>
 * <pre>
 * // Subsystem classes: they do NOT know the facade and need no annotation.
 * class PlayerRegistry {
 *   boolean exists(String player) { return !player.isEmpty(); }
 * }
 *
 * class BoardFactory {
 *   String newBoard(String game) { return game + "-board"; }
 * }
 *
 * class MatchRepository {
 *   final List&lt;String&gt; saved = new ArrayList&lt;String&gt;();
 *   void save(String match) { saved.add(match); }
 * }
 *
 * &#64;FacadePattern(
 *     participants = {PlayerRegistry.class, BoardFactory.class, MatchRepository.class},
 *     comment = "Single entry point to start a match; hides the order of the calls")
 * class MatchSetupFacade {
 *   private final PlayerRegistry players;
 *   private final BoardFactory boards;
 *   private final MatchRepository matches;
 *
 *   MatchSetupFacade(PlayerRegistry p, BoardFactory b, MatchRepository m) {
 *     this.players = p;
 *     this.boards = b;
 *     this.matches = m;
 *   }
 *
 *   String startMatch(String game, String host, String guest) {
 *     if (!players.exists(host) || !players.exists(guest)) {
 *       throw new IllegalArgumentException("Unknown player");
 *     }
 *     String match = host + " vs " + guest + " &#64; " + boards.newBoard(game);
 *     matches.save(match);
 *     return match;
 *   }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/facade/FacadeExampleTest.java">FacadeExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/FacadeStructure.gif" alt="Structure of the Facade pattern
 * (FacadeStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/facade.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/facade.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-07-28
 * @see org.jpatterns.gof.AbstractFactoryPattern
 * @see org.jpatterns.gof.MediatorPattern
 * @see org.jpatterns.gof.SingletonPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/facade.md">Facade
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.STRUCTURAL,
    related = {AbstractFactoryPattern.class, MediatorPattern.class,
        SingletonPattern.class})
public @interface FacadePattern {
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
