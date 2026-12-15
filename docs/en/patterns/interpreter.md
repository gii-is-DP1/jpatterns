# Interpreter

**English** · [Español](../../es/patrones/interpreter.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Behavioral |
| **Source** | GoF: Gamma, Helm, Johnson & Vlissides, *Design Patterns* (1994) |
| **Package** | `org.jpatterns.gof` |
| **Pattern annotation** | `@InterpreterPattern` |

## Intent

> Given a language, define a represention for its grammar along with an interpreter that uses the representation to interpret sentences in the language.
>
> — GoF, pg 243

## In a nutshell

Each rule of a small grammar becomes a class; a sentence of the language is represented as a tree of those objects (abstract syntax tree) that evaluates itself recursively.

## When to use it

- There is a simple language to interpret (rules, filters, formulas, queries) and its sentences can be represented as trees.
- The grammar is small; for big grammars use a parser generator.
- Efficiency is not the main concern.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@InterpreterPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@InterpreterPattern.AbstractExpression` | Declares the `interpret(context)` operation common to all the nodes of the tree. | classes, interfaces and enums | – |
| `@InterpreterPattern.TerminalExpression` | Node for a terminal symbol of the grammar (numbers, variables, literals). | classes, interfaces and enums | – |
| `@InterpreterPattern.NonterminalExpression` | Node for a grammar rule; contains other expressions and interprets them recursively. | classes, interfaces and enums | – |
| `@InterpreterPattern.Context` | Global information needed during interpretation (values of variables, input...). | classes, interfaces and enums | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@InterpreterPattern` itself

`@InterpreterPattern` can mark the parser or client that builds the syntax tree (there is no role for it).

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class Expression {
    <<@AbstractExpression>>
    +interpret(ctx) int
  }
  class NumberExpression { <<@TerminalExpression>> }
  class VariableExpression { <<@TerminalExpression>> }
  class PlusExpression { <<@NonterminalExpression>> }
  class TimesExpression { <<@NonterminalExpression>> }
  class ScoreContext { <<@Context>> }
  Expression <|.. NumberExpression
  Expression <|.. VariableExpression
  Expression <|.. PlusExpression
  Expression <|.. TimesExpression
  PlusExpression o--> "2" Expression
  TimesExpression o--> "2" Expression
  Expression ..> ScoreContext
```

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`InterpreterExampleTest.java`](../../../src/test/java/org/jpatterns/examples/interpreter/InterpreterExampleTest.java).

```java
package org.jpatterns.examples.interpreter;

import org.jpatterns.gof.InterpreterPattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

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
```

## In Java and Spring

- `java.util.regex.Pattern` compiles a regular expression into a tree of nodes that is then interpreted.
- Spring Expression Language (SpEL), used for instance in `@PreAuthorize("hasRole('ADMIN')")` and `@Value("#{...}")`.

## Common mistakes

- Mixing parsing and interpretation: the pattern does not say how the tree is built.
- Using it for a complex grammar: the number of classes explodes.

## Related patterns

- [Composite](composite.md) (`@CompositePattern`)
- [Flyweight](flyweight.md) (`@FlyweightPattern`)
- [Iterator](iterator.md) (`@IteratorPattern`)
- [Visitor](visitor.md) (`@VisitorPattern`)

## See also

- Source code and Javadoc of the annotations: [`InterpreterPattern.java`](../../../src/main/java/org/jpatterns/gof/InterpreterPattern.java)
- [Quick reference](../quick-reference.md#interpreterpattern)

---

← Previous: [Command](command.md) · Next: [Iterator](iterator.md) →
