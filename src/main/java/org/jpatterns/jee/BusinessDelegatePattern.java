package org.jpatterns.jee;

import org.jpatterns.core.*;
import org.jpatterns.gof.AdapterPattern;
import org.jpatterns.gof.FacadePattern;
import org.jpatterns.gof.ProxyPattern;

import java.lang.annotation.*;

/**
 * <b>Intent [Core J2EE Patterns, pg 249]:</b> use a BusinessDelegate to reduce coupling between
 * presentation-tier clients and business services. The BusinessDelegate hides the underlying
 * implementation details of the business service [...].
 * <p>
 * A client-side object hides from the presentation tier the details of calling a (usually remote)
 * business service: lookup, connection, retries, caching and translation of technical exceptions.
 * <ul>
 * <li><b>Category:</b> Enterprise (Java EE)</li>
 * <li><b>Source:</b> Alur, Crupi &amp; Malks, <em>Core J2EE Patterns</em>, 2nd ed. (2003)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>The presentation tier calls business services that may be remote or change technology.</li>
 * <li>You want to translate technical exceptions (network, timeouts) into business-level
 * errors.</li>
 * <li>You want to add retries or caching transparently.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link BusinessDelegate} (on classes, interfaces and enums, fields, local variables,
 * parameters): Client-side abstraction of the business service used by the presentation tier.</li>
 * <li>{@link BusinessService} (on classes, interfaces and enums, fields, local variables,
 * parameters): The (remote) business service hidden by the delegate.</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;BusinessDelegatePattern.BusinessDelegate</code>. Always use the
 * qualified form <code>Pattern.Role</code>: many role names (<code>Client</code>,
 * <code>Context</code>, <code>Component</code>...) exist in several patterns. These annotations
 * are not inherited, so annotate every concrete class explicitly. Every annotation has the
 * optional attributes <code>participants</code> and <code>comment</code>.
 * <p><code>&#64;BusinessDelegatePattern</code> can mark the presentation-tier client. Role
 * annotations can also be placed on fields, parameters and local variables.
 * <h2>Example</h2>
 * <pre>
 * &#64;BusinessDelegatePattern.BusinessService(comment = "Remote service: may fail with technical exceptions")
 * interface RemoteRankingService {
 *   int position(String player) throws java.io.IOException;
 * }
 *
 * // Exception of the presentation tier, free of technical details.
 * class RankingUnavailableException extends RuntimeException {
 *   RankingUnavailableException(Throwable cause) { super("Ranking temporarily unavailable", cause); }
 * }
 *
 * &#64;BusinessDelegatePattern.BusinessDelegate(
 *     participants = RemoteRankingService.class,
 *     comment = "Hides lookup, retries and technical exceptions from the UI")
 * class RankingDelegate {
 *   private final RemoteRankingService service;
 *
 *   RankingDelegate(RemoteRankingService service) { this.service = service; }
 *
 *   int position(String player) {
 *     for (int attempt = 1; ; attempt++) {
 *       try {
 *         return service.position(player);
 *       } catch (java.io.IOException e) {
 *         if (attempt == 3) {
 *           throw new RankingUnavailableException(e);
 *         }
 *       }
 *     }
 *   }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/businessdelegate/BusinessDelegateExampleTest.java">BusinessDelegateExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/BusinessDelegateStructure.gif" alt="Structure of the Business Delegate
 * pattern (BusinessDelegateStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/business-delegate.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/business-delegate.md">Espa&ntilde;ol</a>
 *
 * @author Marco Tedone
 * @since 2010-08-21
 * @see org.jpatterns.gof.AdapterPattern
 * @see org.jpatterns.gof.FacadePattern
 * @see org.jpatterns.gof.ProxyPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/business-delegate.md">Business
 * Delegate user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
@Documented
@DesignPattern(source = Source.CoreJ2EE, type = Type.ENTERPRISE,
    related = {AdapterPattern.class, FacadePattern.class, ProxyPattern.class})
public @interface BusinessDelegatePattern {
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
   * <b>BusinessDelegate</b> role of the {@link BusinessDelegatePattern Business Delegate} pattern:
   * Client-side abstraction of the business service used by the presentation tier.
   * <p>Can be placed on: classes, interfaces and enums, fields, local variables, parameters.
   * <p>Example:
   * <pre>
   * &#64;BusinessDelegatePattern.BusinessDelegate(
   *     participants = RemoteRankingService.class,
   *     comment = "Hides lookup, retries and technical exceptions from the UI")
   * class RankingDelegate { ... }
   * </pre>
   * @see BusinessDelegatePattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target({ElementType.TYPE, ElementType.FIELD, ElementType.LOCAL_VARIABLE,
      ElementType.PARAMETER})
  @Documented
  public @interface BusinessDelegate {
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
   * <b>BusinessService</b> role of the {@link BusinessDelegatePattern Business Delegate} pattern:
   * The (remote) business service hidden by the delegate.
   * <p>Can be placed on: classes, interfaces and enums, fields, local variables, parameters.
   * <p>Example:
   * <pre>
   * &#64;BusinessDelegatePattern.BusinessService(comment = "Remote service: may fail with technical exceptions")
   * interface RemoteRankingService { ... }
   * </pre>
   * @see BusinessDelegatePattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target({ElementType.TYPE, ElementType.FIELD, ElementType.LOCAL_VARIABLE,
      ElementType.PARAMETER})
  @Documented
  public @interface BusinessService {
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
