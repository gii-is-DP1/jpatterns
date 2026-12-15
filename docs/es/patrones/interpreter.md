# Interpreter (Intérprete)

**Español** · [English](../../en/patterns/interpreter.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | De comportamiento |
| **Fuente** | GoF: Gamma, Helm, Johnson y Vlissides, *Design Patterns* (1994) |
| **Paquete** | `org.jpatterns.gof` |
| **Anotación del patrón** | `@InterpreterPattern` |

## Intención

> Dado un lenguaje, definir una representación de su gramática junto con un intérprete que usa dicha representación para interpretar las frases del lenguaje.
>
> — GoF, pág. 243 (traducción libre)

## En pocas palabras

Cada regla de una pequeña gramática se convierte en una clase; una frase del lenguaje se representa como un árbol de esos objetos (árbol de sintaxis abstracta) que se evalúa a sí mismo de forma recursiva.

## Cuándo usarlo

- Hay un lenguaje sencillo que interpretar (reglas, filtros, fórmulas, consultas) y sus frases se pueden representar como árboles.
- La gramática es pequeña; para gramáticas grandes usa un generador de analizadores.
- La eficiencia no es la preocupación principal.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@InterpreterPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@InterpreterPattern.AbstractExpression` | Declara la operación `interpret(contexto)` común a todos los nodos del árbol. | clases, interfaces y enums | – |
| `@InterpreterPattern.TerminalExpression` | Nodo para un símbolo terminal de la gramática (números, variables, literales). | clases, interfaces y enums | – |
| `@InterpreterPattern.NonterminalExpression` | Nodo para una regla de la gramática; contiene otras expresiones y las interpreta recursivamente. | clases, interfaces y enums | – |
| `@InterpreterPattern.Context` | Información global necesaria durante la interpretación (valores de variables, entrada...). | clases, interfaces y enums | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@InterpreterPattern`

`@InterpreterPattern` puede marcar al analizador o cliente que construye el árbol sintáctico (no hay rol para él).

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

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

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`InterpreterExampleTest.java`](../../../src/test/java/org/jpatterns/examples/interpreter/InterpreterExampleTest.java).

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

## En Java y en Spring

- `java.util.regex.Pattern` compila una expresión regular en un árbol de nodos que después se interpreta.
- Spring Expression Language (SpEL), usado por ejemplo en `@PreAuthorize("hasRole('ADMIN')")` y `@Value("#{...}")`.

## Errores frecuentes

- Mezclar el análisis sintáctico con la interpretación: el patrón no dice cómo se construye el árbol.
- Usarlo para una gramática compleja: el número de clases se dispara.

## Patrones relacionados

- [Composite (Compuesto)](composite.md) (`@CompositePattern`)
- [Flyweight (Peso ligero)](flyweight.md) (`@FlyweightPattern`)
- [Iterator (Iterador)](iterator.md) (`@IteratorPattern`)
- [Visitor (Visitante)](visitor.md) (`@VisitorPattern`)

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`InterpreterPattern.java`](../../../src/main/java/org/jpatterns/gof/InterpreterPattern.java)
- [Referencia rápida](../referencia-rapida.md#interpreterpattern)

---

← Anterior: [Command (Orden)](command.md) · Siguiente: [Iterator (Iterador)](iterator.md) →
