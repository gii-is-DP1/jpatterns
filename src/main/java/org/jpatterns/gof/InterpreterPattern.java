package org.jpatterns.gof;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [GoF, pg 243]:</b> Given a language, define a represention for its grammar along with
 * an interpreter that uses the representation to interpret sentences in the language.
 * <p>
 * Each rule of a small grammar becomes a class; a sentence of the language is represented as a
 * tree of those objects (abstract syntax tree) that evaluates itself recursively.
 * <ul>
 * <li><b>Category:</b> Behavioral</li>
 * <li><b>Source:</b> GoF: Gamma, Helm, Johnson &amp; Vlissides, <em>Design Patterns</em>
 * (1994)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>There is a simple language to interpret (rules, filters, formulas, queries) and its
 * sentences can be represented as trees.</li>
 * <li>The grammar is small; for big grammars use a parser generator.</li>
 * <li>Efficiency is not the main concern.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link AbstractExpression} (on classes, interfaces and enums): Declares the
 * <code>interpret(context)</code> operation common to all the nodes of the tree.</li>
 * <li>{@link TerminalExpression} (on classes, interfaces and enums): Node for a terminal symbol of
 * the grammar (numbers, variables, literals).</li>
 * <li>{@link NonterminalExpression} (on classes, interfaces and enums): Node for a grammar rule;
 * contains other expressions and interprets them recursively.</li>
 * <li>{@link Context} (on classes, interfaces and enums): Global information needed during
 * interpretation (values of variables, input...).</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;InterpreterPattern.AbstractExpression</code>. Always use the
 * qualified form <code>Pattern.Role</code>: many role names (<code>Client</code>,
 * <code>Context</code>, <code>Component</code>...) exist in several patterns. These annotations
 * are not inherited, so annotate every concrete class explicitly. Every annotation has the
 * optional attributes <code>participants</code> and <code>comment</code>.
 * <p><code>&#64;InterpreterPattern</code> can mark the parser or client that builds the syntax
 * tree (there is no role for it).
 * <h2>Example</h2>
 * <pre>
 * // Grammar of a tiny scoring language:
 * //   expr ::= number | variable | expr '+' expr | expr '*' expr
 * &#64;InterpreterPattern.Context(comment = "Global information: values of the variables")
 * class ScoreContext {
 *   private final Map&lt;String, Integer&gt; variables = new HashMap&lt;String, Integer&gt;();
 *
 *   ScoreContext set(String name, int value) {
 *     variables.put(name, value);
 *     return this;
 *   }
 *
 *   int get(String name) { return variables.get(name); }
 * }
 *
 * &#64;InterpreterPattern.AbstractExpression
 * interface Expression {
 *   int interpret(ScoreContext context);
 * }
 *
 * &#64;InterpreterPattern.TerminalExpression
 * class NumberExpression implements Expression {
 *   private final int value;
 *   NumberExpression(int value) { this.value = value; }
 *   public int interpret(ScoreContext ctx) { return value; }
 * }
 *
 * &#64;InterpreterPattern.TerminalExpression
 * class VariableExpression implements Expression {
 *   private final String name;
 *   VariableExpression(String name) { this.name = name; }
 *   public int interpret(ScoreContext ctx) { return ctx.get(name); }
 * }
 *
 * &#64;InterpreterPattern.NonterminalExpression
 * class PlusExpression implements Expression {
 *   private final Expression left, right;
 *   PlusExpression(Expression l, Expression r) { left = l; right = r; }
 *   public int interpret(ScoreContext ctx) { return left.interpret(ctx) + right.interpret(ctx); }
 * }
 *
 * &#64;InterpreterPattern.NonterminalExpression
 * class TimesExpression implements Expression {
 *   private final Expression left, right;
 *   TimesExpression(Expression l, Expression r) { left = l; right = r; }
 *   public int interpret(ScoreContext ctx) { return left.interpret(ctx) * right.interpret(ctx); }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/interpreter/InterpreterExampleTest.java">InterpreterExampleTest.java</a>.
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/interpreter.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/interpreter.md">Espa&ntilde;ol</a>
 *
 * @author Heinz Kabutz
 * @since 2010-08-09
 * @see org.jpatterns.gof.CompositePattern
 * @see org.jpatterns.gof.FlyweightPattern
 * @see org.jpatterns.gof.IteratorPattern
 * @see org.jpatterns.gof.VisitorPattern
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/interpreter.md">Interpreter
 * user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(type = Type.BEHAVIORAL,
    related = {CompositePattern.class, FlyweightPattern.class,
        IteratorPattern.class, VisitorPattern.class})
public @interface InterpreterPattern {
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
   * <b>Context</b> role of the {@link InterpreterPattern Interpreter} pattern: Global information
   * needed during interpretation (values of variables, input...).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;InterpreterPattern.Context(comment = "Global information: values of the variables")
   * class ScoreContext { ... }
   * </pre>
   * @see InterpreterPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface Context {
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
   * <b>AbstractExpression</b> role of the {@link InterpreterPattern Interpreter} pattern: Declares
   * the <code>interpret(context)</code> operation common to all the nodes of the tree.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;InterpreterPattern.AbstractExpression
   * interface Expression { ... }
   * </pre>
   * @see InterpreterPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface AbstractExpression {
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
   * <b>TerminalExpression</b> role of the {@link InterpreterPattern Interpreter} pattern: Node for
   * a terminal symbol of the grammar (numbers, variables, literals).
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;InterpreterPattern.TerminalExpression
   * class NumberExpression implements Expression { ... }
   * </pre>
   * @see InterpreterPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface TerminalExpression {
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
   * <b>NonterminalExpression</b> role of the {@link InterpreterPattern Interpreter} pattern: Node
   * for a grammar rule; contains other expressions and interprets them recursively.
   * <p>Can be placed on: classes, interfaces and enums.
   * <p>Example:
   * <pre>
   * &#64;InterpreterPattern.NonterminalExpression
   * class PlusExpression implements Expression { ... }
   * </pre>
   * @see InterpreterPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.TYPE)
  @Documented
  public @interface NonterminalExpression {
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
