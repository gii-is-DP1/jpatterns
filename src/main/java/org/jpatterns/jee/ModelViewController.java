package org.jpatterns.jee;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent:</b> divide an application in three components: the <em>view</em> presents data to
 * clients; the <em>controller</em> handles the requests, uses the <em>model</em> to get things
 * done and dispatches a response to the appropriate view; the <em>model</em> wraps the domain
 * logic.
 * <p>
 * The application is divided into three responsibilities: the <em>model</em> (domain data and
 * logic), the <em>view</em> (presentation) and the <em>controller</em> (handles requests, updates
 * the model and selects the view).
 * <ul>
 * <li><b>Category:</b> Enterprise (Java EE)</li>
 * <li><b>Source:</b> Other: MVC comes from Smalltalk-80 (Reenskaug, 1979)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>Interactive applications whose presentation must evolve independently of the domain
 * logic.</li>
 * <li>The same data must be presented in several ways (HTML, JSON, mobile...).</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link Model} (on classes, interfaces and enums): Domain data and logic; independent of the
 * presentation.</li>
 * <li>{@link View} (on classes, interfaces and enums): Presents the model to the user.</li>
 * <li>{@link Controller} (on classes, interfaces and enums): Receives the requests, invokes the
 * model and selects/produces the response.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;ModelViewController.Model</code>. Always use the qualified form
 * <code>Pattern.Role</code>: many role names (<code>Client</code>, <code>Context</code>,
 * <code>Component</code>...) exist in several patterns. These annotations are not inherited, so
 * annotate every concrete class explicitly. Every annotation has the optional attributes
 * <code>participants</code> and <code>comment</code>.
 * <p>Note the name: the pattern annotation is <code>&#64;ModelViewController</code> (without the
 * <em>Pattern</em> suffix). It is an architectural pattern; its <code>source</code> is
 * <code>Other</code>.
 * <h2>Example</h2>
 * <pre>
 * &#64;ModelViewController.Model(comment = "Domain state and logic; knows nothing about views")
 * class Scoreboard {
 *   private final List&lt;String&gt; entries = new ArrayList&lt;String&gt;();
 *
 *   void addResult(String player, int points) { entries.add(player + "=" + points); }
 *   List&lt;String&gt; entries() { return entries; }
 * }
 *
 * &#64;ModelViewController.View(comment = "Presents the model; no business logic")
 * class ScoreboardTextView {
 *   String render(List&lt;String&gt; entries) { return "Scores: " + String.join(", ", entries); }
 * }
 *
 * &#64;ModelViewController.Controller(
 *     participants = {Scoreboard.class, ScoreboardTextView.class},
 *     comment = "Handles the request, updates the model and picks the view")
 * class ScoreboardController {
 *   private final Scoreboard model;
 *   private final ScoreboardTextView view;
 *
 *   ScoreboardController(Scoreboard model, ScoreboardTextView view) {
 *     this.model = model;
 *     this.view = view;
 *   }
 *
 *   String postResult(String player, int points) {
 *     if (points &lt; 0) {
 *       return "Error: negative points";
 *     }
 *     model.addResult(player, points);
 *     return view.render(model.entries());
 *   }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/mvc/ModelViewControllerExampleTest.java">ModelViewControllerExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/MVCStructure.gif" alt="Structure of the Model-View-Controller (MVC)
 * pattern (MVCStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/model-view-controller.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/model-view-controller.md">Espa&ntilde;ol</a>
 *
 * @author Marco Tedone
 * @since 2010-08-21
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/model-view-controller.md">Model-View-Controller
 * (MVC) user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
@Documented
@DesignPattern(source = Source.Other,
    type = Type.ENTERPRISE)
public @interface ModelViewController {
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
   * <b>View</b> role of the {@link ModelViewController Model-View-Controller (MVC)} pattern:
   * Presents the model to the user.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;ModelViewController.View(comment = "Presents the model; no business logic")
   * class ScoreboardTextView { ... }
   * </pre>
   * @see ModelViewController
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface View {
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
   * <b>Controller</b> role of the {@link ModelViewController Model-View-Controller (MVC)} pattern:
   * Receives the requests, invokes the model and selects/produces the response.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;ModelViewController.Controller(
   *     participants = {Scoreboard.class, ScoreboardTextView.class},
   *     comment = "Handles the request, updates the model and picks the view")
   * class ScoreboardController { ... }
   * </pre>
   * @see ModelViewController
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Controller {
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
   * <b>Model</b> role of the {@link ModelViewController Model-View-Controller (MVC)} pattern:
   * Domain data and logic; independent of the presentation.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;ModelViewController.Model(comment = "Domain state and logic; knows nothing about views")
   * class Scoreboard { ... }
   * </pre>
   * @see ModelViewController
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Model {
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
