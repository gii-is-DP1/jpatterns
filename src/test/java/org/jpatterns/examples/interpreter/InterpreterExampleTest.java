package org.jpatterns.examples.interpreter;

import org.jpatterns.gof.InterpreterPattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

// tag::example[]
// Grammar of a tiny scoring language:
//   expr ::= number | variable | expr '+' expr | expr '*' expr
@InterpreterPattern.Context(comment = "Global information: values of the variables")
class ScoreContext {
  private final Map<String, Integer> variables = new HashMap<String, Integer>();

  ScoreContext set(String name, int value) {
    variables.put(name, value);
    return this;
  }

  int get(String name) { return variables.get(name); }
}

@InterpreterPattern.AbstractExpression
interface Expression {
  int interpret(ScoreContext context);
}

@InterpreterPattern.TerminalExpression
class NumberExpression implements Expression {
  private final int value;
  NumberExpression(int value) { this.value = value; }
  public int interpret(ScoreContext ctx) { return value; }
}

@InterpreterPattern.TerminalExpression
class VariableExpression implements Expression {
  private final String name;
  VariableExpression(String name) { this.name = name; }
  public int interpret(ScoreContext ctx) { return ctx.get(name); }
}

@InterpreterPattern.NonterminalExpression
class PlusExpression implements Expression {
  private final Expression left, right;
  PlusExpression(Expression l, Expression r) { left = l; right = r; }
  public int interpret(ScoreContext ctx) { return left.interpret(ctx) + right.interpret(ctx); }
}

@InterpreterPattern.NonterminalExpression
class TimesExpression implements Expression {
  private final Expression left, right;
  TimesExpression(Expression l, Expression r) { left = l; right = r; }
  public int interpret(ScoreContext ctx) { return left.interpret(ctx) * right.interpret(ctx); }
}
// end::example[]

public class InterpreterExampleTest {
  @Test
  public void interpretsTheAbstractSyntaxTree() {
    // score = wins * 3 + draws
    Expression score = new PlusExpression(
        new TimesExpression(new VariableExpression("wins"), new NumberExpression(3)),
        new VariableExpression("draws"));
    ScoreContext ctx = new ScoreContext().set("wins", 4).set("draws", 2);
    assertEquals(14, score.interpret(ctx));
  }
}
