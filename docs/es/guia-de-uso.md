# Guía de uso

[English](../en/user-guide.md) · **Español** · [Índice](README.md) · [Instalación](instalacion.md) · [Referencia rápida](referencia-rapida.md)

Esta guía explica cómo funcionan las anotaciones de JPatterns y cómo usarlas correctamente en tus proyectos. Para
los detalles de cada patrón (roles, diagrama, ejemplo completo), ve a su página desde el [índice](README.md).

**Contenido**

1. [¿Por qué anotar los patrones de diseño?](#por-qué-anotar-los-patrones-de-diseño)
2. [Anatomía de las anotaciones](#anatomía-de-las-anotaciones)
3. [Dónde se puede poner cada anotación](#dónde-se-puede-poner-cada-anotación)
4. [Atributos comunes](#atributos-comunes)
5. [Atributos específicos](#atributos-específicos)
6. [Paso a paso: anotar un patrón](#paso-a-paso-anotar-un-patrón)
7. [Reglas y buenas prácticas](#reglas-y-buenas-prácticas)
8. [JPatterns en un proyecto Spring Boot](#jpatterns-en-un-proyecto-spring-boot)
9. [Errores de compilación frecuentes](#errores-de-compilación-frecuentes)
10. [Leer las anotaciones por reflexión](#leer-las-anotaciones-por-reflexión)
11. [Anotaciones obsoletas](#anotaciones-obsoletas)
12. [Preguntas frecuentes](#preguntas-frecuentes)

---

## ¿Por qué anotar los patrones de diseño?

Un patrón de diseño vive en la cabeza de quien lo aplicó. El diagrama de clases no basta para reconocerlo: State y
Strategy, Decorator y Proxy, o Bridge y Adapter tienen casi la misma estructura, y lo que los distingue es la
**intención**. Si esa intención no se escribe, se pierde:

- tus compañeros no saben que `ScoreBonus` siempre tiene que envolver a otra `ScoreRule`;
- quien revisa o corrige el código no puede saber si una clase con una lista de hijos es un Composite o solo una
  clase con una lista;
- tú mismo, tres meses después, refactorizas la clase y rompes el patrón sin darte cuenta.

JPatterns hace explícita la intención con anotaciones Java normales:

```java
@CompositePattern.Composite(comment = "Un torneo está formado por rondas, y las rondas por partidas")
class Tournament implements Competition { ... }
```

Las anotaciones **no cambian el comportamiento** del programa: no generan código ni se procesan en tiempo de
ejecución. Son documentación que comprueba el compilador (una anotación en un sitio incorrecto no compila), que
muestra el IDE (pasa el ratón por encima para leer el Javadoc) y que las herramientas pueden leer por reflexión.

## Anatomía de las anotaciones

Cada patrón se representa con **una anotación de primer nivel**, la *anotación del patrón*, que contiene **una
anotación anidada por cada rol** del patrón (los *participantes*, en la terminología del GoF):

```text
org.jpatterns.gof.CompositePattern            <- anotación del patrón   @CompositePattern
org.jpatterns.gof.CompositePattern.Component  <- anotación de rol       @CompositePattern.Component
org.jpatterns.gof.CompositePattern.Leaf       <- anotación de rol       @CompositePattern.Leaf
org.jpatterns.gof.CompositePattern.Composite  <- anotación de rol       @CompositePattern.Composite
```

- Las **anotaciones de rol** son las que más usarás: cada clase (o método, o atributo) que desempeña un rol en el
  patrón lleva la anotación de ese rol.
- La **anotación del patrón** se usa cuando una clase representa el patrón completo, cuando el patrón no tiene
  roles (`@FacadePattern`), o para marcar una clase que participa en el patrón sin tener un rol propio (el cliente
  que monta una cadena, un registro de prototipos...). La página de cada patrón explica cuándo usarla.

Las anotaciones se organizan en paquetes según su fuente:

| Paquete | Contenido |
|---|---|
| `org.jpatterns.gof` | Los 23 patrones del libro de la *Banda de los Cuatro* (GoF) |
| `org.jpatterns.jee` | Business Delegate, Data Access Object (Core J2EE Patterns) y Modelo-Vista-Controlador |
| `org.jpatterns.plopd` | Null Object (*Pattern Languages of Program Design 3*) |
| `org.jpatterns.core` | La meta-anotación `@DesignPattern` y sus enums (no se usan directamente) |
| `org.jpatterns.doc` | Anotaciones obsoletas, mantenidas por compatibilidad |

### Usa siempre el nombre calificado `Patrón.Rol`

Muchos nombres de rol existen en varios patrones: `Component` (Composite y Decorator), `Context` (State, Strategy e
Interpreter), `Client` (Command, Proxy, Null Object), `Subject` (Observer y Proxy), `Product` (Builder y Factory
Method)... y algunos chocan con tipos del JDK (`Iterator`, `Observer`, `Proxy`). Por eso, importa la **anotación del
patrón** y escribe el rol calificado con ella:

```java
import org.jpatterns.gof.DecoratorPattern;          // recomendado

@DecoratorPattern.Component
interface ScoreRule { ... }
```

```java
import org.jpatterns.gof.DecoratorPattern.Component; // evítalo: "@Component" es ambiguo para quien lee
                                                    // (¡y choca con el @Component de Spring!)
@Component
interface ScoreRule { ... }
```

## Dónde se puede poner cada anotación

Cada anotación declara con `@Target` sobre qué tipo de declaraciones se puede poner; si la pones en otro sitio,
**el código no compila**. La mayoría de las anotaciones van sobre **tipos** (clases, clases abstractas, interfaces,
enums, records). Estas son las excepciones:

| Anotación | Se puede poner en |
|---|---|
| `@AbstractFactoryPattern.FactoryMethod` | solo métodos |
| `@PrototypePattern.Operation` | solo métodos |
| `@SingletonPattern.SingletonMethod` | solo métodos |
| `@TemplateMethodPattern.TemplateMethod` | solo métodos |
| `@TemplateMethodPattern.PrimitiveOperation` | solo métodos |
| `@TemplateMethodPattern` | tipos y métodos |
| `@StrategyPattern.StrategyField` | solo atributos |
| `@ProxyPattern`, `@ProxyPattern.Client` | tipos, atributos y variables locales |
| `@NullObjectPattern`, `@NullObjectPattern.Client` | tipos, atributos y variables locales |
| `@BusinessDelegatePattern.BusinessDelegate`, `.BusinessService` | tipos, atributos, variables locales y parámetros |
| `@DataAccessObjectPattern.BusinessObject`, `.Dao`, `.DataSource`, `.ValueObject` | tipos, atributos, variables locales y parámetros |

La [referencia rápida](referencia-rapida.md) recoge dónde se puede poner cada anotación.

Lo que **no** se puede anotar: expresiones lambda, referencias a métodos y clases anónimas (Java no permite
anotarlas), y clases que no están en tu código fuente (JDK, Spring, bibliotecas). En esos casos, anota la interfaz
que implementan y menciónalas en `participants` o en `comment`.

## Atributos comunes

Todas las anotaciones de patrón y de rol tienen estos dos atributos opcionales:

| Atributo | Tipo | Por defecto | Significado |
|---|---|---|---|
| `participants` | `Class[]` | `{}` | Otras clases que participan en la misma instancia del patrón. |
| `comment` | `String` | `""` | Texto libre: cómo o por qué se aplica aquí el patrón (o el rol). |

```java
@CompositePattern.Component(
    participants = {SingleMatch.class, Tournament.class},
    comment = "Interfaz común para que la clasificación trate igual partidas y torneos")
interface Competition { int pointsOf(String player); }
```

- `participants` es **documentación**: el compilador solo comprueba que las clases existen, no que desempeñen
  ningún rol. Úsalo en el rol principal (la abstracción) para enumerar a los demás participantes, de forma que quien
  lea esa clase pueda navegar al resto del patrón. No hace falta repetir los enlaces en ambos sentidos.
- `comment` es el lugar para el **porqué**: qué problema resuelve aquí el patrón, qué variante has elegido, qué
  compromiso has aceptado. Un buen comentario vale más que la propia anotación.

## Atributos específicos

Algunas anotaciones tienen atributos adicionales para registrar la variante del patrón:

| Anotación | Atributo | Valores (**por defecto**) |
|---|---|---|
| `@AdapterPattern.Adapter` | `value` | **`OBJECT`**, `CLASS`, `DYNAMIC` |
| `@ChainOfResponsibilityPattern.ConcreteHandler` | `defaultHandler` | `true`, **`false`** |
| `@CommandPattern.Command` | `undoable` | `true`, **`false`** |
| `@ProxyPattern` y `@ProxyPattern.Proxy` | `variation` | **`STATIC_MANUAL`**, `STATIC_GENERATED`, `DYNAMIC` |
| `@ProxyPattern.Proxy` | `type` | **`UNDEFINED`**, `VIRTUAL`, `REMOTE`, `PROTECTION` |
| `@SingletonPattern.Singleton` | `variation` | **`LAZY`**, `EAGER` |
| `@DataAccessObjectPattern.DataSource` | `dataSourceType` | `HIBERNATE`, `SPRING`, `ORACLE`, `DB2`, `MYSQL`, `SQLSERVER`, `SYBASE`, `BERKELEY`, **`UNDEFINED`** |

Como `value` es el atributo de `@AdapterPattern.Adapter`, se puede omitir su nombre:
`@AdapterPattern.Adapter(AdapterPattern.Variation.CLASS)`. Los valores son enums anidados, así que se escriben
calificados: `SingletonPattern.Variation.EAGER`, `ProxyPattern.Type.PROTECTION`...

### La meta-anotación `@DesignPattern`

Cada anotación de patrón lleva la meta-anotación `org.jpatterns.core.DesignPattern`, que la describe:

| Atributo | Significado | Ejemplo (`@CommandPattern`) |
|---|---|---|
| `source` | Libro o catálogo (`Source`) | `GoF` |
| `type` | Categoría (`Type`) | `BEHAVIORAL` |
| `urls` | Enlaces con más información | Wikipedia, refactoring.guru |
| `refactorings` | Refactorizaciones relacionadas (`Refactoring`) | `ExtractParameterObject`, `ExtractMethodObject` |
| `related` | Patrones relacionados | `CompositePattern`, `MementoPattern`, `PrototypePattern` |

`@DesignPattern` nunca se escribe en tu código; está ahí para que las herramientas (y tú, mediante
[reflexión](#leer-las-anotaciones-por-reflexión)) puedan conocer la categoría de un patrón y sus relaciones.

## Paso a paso: anotar un patrón

1. **Identifica el patrón y sus roles.** Lee la página del patrón y haz corresponder cada rol con tus clases. Que un
   rol no exista en tu diseño, o que una clase desempeñe dos roles, no es un problema; pero si no encuentras los
   roles esenciales, quizá no estés aplicando ese patrón.
2. **Añade la dependencia** a tu proyecto (ver [instalación](instalacion.md)).
3. **Anota la abstracción principal** (la interfaz o clase abstracta del patrón) con su rol, enumerando a los demás
   participantes en `participants` y explicando la decisión en `comment`.
4. **Anota una a una todas las clases que desempeñan un rol.** Las anotaciones **no se heredan**: si `ScoreBonus` es
   `@DecoratorPattern.Decorator`, sus subclases no son automáticamente `ConcreteDecorator`.
5. **Anota los métodos y atributos** que tienen rol propio (métodos fábrica, métodos plantilla, el atributo de la
   estrategia...).
6. **Compila y ejecuta los tests.** Si una anotación está en un sitio incorrecto, el compilador te avisa.
7. **Revísalo como lector**: ¿alguien que no conoce tu código entendería el diseño leyendo las anotaciones y sus
   comentarios?

Ejemplo completo (el patrón **Decorator** en un juego de mesa):

```java
import org.jpatterns.gof.DecoratorPattern;

@DecoratorPattern.Component
interface ScoreRule {
  int score(int capturedPieces);
}

@DecoratorPattern.ConcreteComponent
class BaseScore implements ScoreRule {
  public int score(int capturedPieces) { return capturedPieces * 10; }
}

@DecoratorPattern.Decorator(
    participants = ScoreRule.class,
    comment = "Es una ScoreRule y tiene una ScoreRule (la envuelta)")
abstract class ScoreBonus implements ScoreRule {
  protected final ScoreRule wrapped;
  protected ScoreBonus(ScoreRule wrapped) { this.wrapped = wrapped; }
}

@DecoratorPattern.ConcreteDecorator
class DoubleWeekendBonus extends ScoreBonus {
  DoubleWeekendBonus(ScoreRule wrapped) { super(wrapped); }
  public int score(int captured) { return wrapped.score(captured) * 2; }
}
```

## Reglas y buenas prácticas

1. **Anota solo los patrones que realmente has aplicado.** Una anotación es una afirmación sobre el diseño; una
   anotación equivocada es peor que ninguna, porque confunde.
2. **Anota tu propio código**, no los patrones que un framework aplica por ti (los proxies de Spring, la carga
   perezosa de JPA...). Si tu diseño se apoya en ellos, dilo en un `comment`.
3. **Usa la forma calificada** `@Patrón.Rol` (ver [arriba](#usa-siempre-el-nombre-calificado-patrónrol)).
4. **Anota explícitamente cada participante**: las anotaciones no se heredan.
5. **Varios roles, pero cada anotación una sola vez.** Una clase puede desempeñar roles en varios patrones (puede
   llevar a la vez `@CompositePattern.Composite` y `@ObserverPattern.ConcreteSubject`), pero no puede llevar dos veces
   la misma anotación (no son repetibles). Si una clase es, por ejemplo, `ConcreteDecorator` en dos jerarquías de
   decoradores distintas, anótala una vez y explícalo en `comment`.
6. **Escribe en `comment` el porqué**, no el qué: que es un "Decorator" ya lo dice la anotación; "las bonificaciones
   se pueden combinar y su orden importa" es lo que necesita quien lee.
7. **Usa `participants` en el rol principal** para que la instancia del patrón se pueda recorrer desde un único sitio.
8. **Si tu variante no encaja exactamente en los roles**, anota los roles que sí encajan, usa la anotación del patrón
   para el resto y explica la variante en `comment`.
9. **Mantén las anotaciones al día.** Cuando refactorices y el patrón desaparezca, elimínalas.
10. No uses las [anotaciones obsoletas](#anotaciones-obsoletas).

## JPatterns en un proyecto Spring Boot

- Las anotaciones de JPatterns conviven con las de Spring: una clase puede ser a la vez `@Service` y `@FacadePattern`.
  No interfieren con el escaneo de componentes ni con la inyección de dependencias.
- **Choque de nombres con `@Component`:** Spring tiene `org.springframework.stereotype.Component` y JPatterns tiene
  `CompositePattern.Component` y `DecoratorPattern.Component`. Con la forma calificada no hay problema.
- **Singleton:** los beans de Spring son singletons por defecto (una instancia por contexto de aplicación). No
  escribas el Singleton del GoF (`getInstance()`) en una aplicación Spring, ni anotes cada bean como
  `@SingletonPattern.Singleton`: la clase no impone la unicidad, la impone el contenedor.
- **Strategy:** un patrón muy natural en Spring: cada `ConcreteStrategy` es un bean y el contexto recibe por
  inyección una `List<Strategy>` o un `Map<String, Strategy>`.
- **DAO:** los repositorios de Spring Data (`JpaRepository`) son DAOs, las entidades son los value objects y los
  servicios son los business objects.
- **Proxies de Spring y reflexión:** Spring envuelve muchos beans en proxies (subclases CGLIB). Como las anotaciones
  de JPatterns no se heredan, `bean.getClass().getAnnotation(...)` sobre un bean con proxy devuelve `null`. Usa
  `AopUtils.getTargetClass(bean)` o `AnnotationUtils.findAnnotation(tipo, anotación)` de Spring.
- **Lombok:** las clases que genera Lombok (`@Builder`) no existen en tu código fuente y no se pueden anotar; anota
  el producto y explícalo en `comment`.

## Errores de compilación frecuentes

Los mensajes son los del JDK en inglés; con un JDK configurado en español aparecen traducidos.

| Mensaje | Causa | Solución |
|---|---|---|
| `annotation interface not applicable to this kind of declaration` | La anotación está en un sitio que su `@Target` no permite, p. ej. `@StrategyPattern.StrategyField` en una clase o `@SingletonPattern.Singleton` en un método. | Comprueba dónde se puede poner en la [tabla](#dónde-se-puede-poner-cada-anotación) o en la página del patrón. |
| `Leaf is not a repeatable annotation interface` | La misma anotación aparece dos veces en el mismo elemento. | Deja una y usa `comment`. |
| `reference to Iterator is ambiguous` | Has importado un rol (`import ...IteratorPattern.*`) cuyo nombre choca con una clase del JDK. | Importa la anotación del patrón y usa `@IteratorPattern.Iterator`. |
| `package CompositePattern does not exist` / `cannot find symbol` | Falta el import, o la dependencia no está en el proyecto. | Añade `import org.jpatterns.gof.CompositePattern;` y revisa la [instalación](instalacion.md). |
| `cannot find symbol ... variable VIRTUAL` | Se usa `org.jpatterns.core.Type` donde se espera `ProxyPattern.Type` (o algo parecido con `Variation`). | Califica el enum anidado: `ProxyPattern.Type.VIRTUAL`. |
| `[deprecation] ... has been deprecated` (aviso) | Uso de `@PatternComment`, `@PatternParticipants` o `@TemplateMethodPattern.PrimitiveMethod`. | Ver [anotaciones obsoletas](#anotaciones-obsoletas). |

## Leer las anotaciones por reflexión

Todas las anotaciones tienen `RetentionPolicy.RUNTIME`, así que se pueden leer mientras el programa se ejecuta. Esto
permite, por ejemplo, generar un informe de los patrones de tu proyecto o escribir un test que compruebe una regla
de diseño.

```java
Class<?> type = Tournament.class;

CompositePattern.Composite role = type.getAnnotation(CompositePattern.Composite.class);
if (role != null) {
  System.out.println(role.comment());        // "A tournament (or a round) is made of other competitions"
}

DesignPattern meta = CompositePattern.class.getAnnotation(DesignPattern.class);
System.out.println(meta.type());             // STRUCTURAL
System.out.println(meta.related().length);   // 5
```

Para saber si una anotación cualquiera pertenece a JPatterns: una **anotación de patrón** lleva `@DesignPattern`, y
una **anotación de rol** está anidada dentro de una anotación de patrón (`annotationType().getEnclosingClass()`).

Este repositorio incluye [`PatternReport`](../../src/test/java/org/jpatterns/examples/report/PatternReport.java), una
pequeña clase (solo usa el JDK) que recorre un directorio de clases compiladas y enumera todas las anotaciones de
patrón de clases, atributos y métodos. Cópiala en tu proyecto y ejecútala sobre `target/classes`:

```text
org.jpatterns.examples.composite.Competition -> CompositePattern / Component
org.jpatterns.examples.composite.SingleMatch -> CompositePattern / Leaf
org.jpatterns.examples.composite.Tournament -> CompositePattern / Composite  // A tournament (or a round) is made of other competitions
org.jpatterns.examples.strategy.Bot -> StrategyPattern / Context
org.jpatterns.examples.strategy.Bot#strategy -> StrategyPattern / StrategyField  // Can be replaced at runtime
```

## Anotaciones obsoletas

Se mantienen para que el código antiguo siga compilando, pero no deberías usarlas:

| Obsoleta | Usa en su lugar |
|---|---|
| `@org.jpatterns.doc.PatternComment("...")` | el atributo `comment` de la anotación de patrón o de rol |
| `@org.jpatterns.doc.PatternParticipants({...})` | el atributo `participants` |
| `@TemplateMethodPattern.PrimitiveMethod` | `@TemplateMethodPattern.PrimitiveOperation` |

## Preguntas frecuentes

**¿Las anotaciones cambian el funcionamiento de mi programa o lo ralentizan?**
No. Son metadatos: nada en la biblioteca las lee, salvo que lo hagas tú mediante reflexión.

**¿Tiene que estar la biblioteca presente en tiempo de ejecución?**
Tiene que estar en el classpath para compilar. En ejecución la JVM ignora las anotaciones cuyas clases no
encuentra, pero lo habitual y más sencillo es dejar el ámbito `compile` por defecto (es un jar diminuto y sin
dependencias).

**¿Puedo anotar interfaces, clases abstractas, enums y records?**
Sí: todos son *tipos*. Un record (Java 16+) o un enum pueden llevar, por ejemplo, `@StrategyPattern.ConcreteStrategy`.

**¿Puede una clase desempeñar varios roles?**
Sí. Puede llevar varias anotaciones de rol, de patrones distintos o incluso del mismo patrón (por ejemplo
`@ObserverPattern.Subject` y `@ObserverPattern.ConcreteSubject` cuando no hay un sujeto abstracto aparte). Lo que no
puede es llevar dos veces la misma anotación.

**El patrón que he aplicado no está en la biblioteca (Repository, Inyección de dependencias, Service Locator, Specification...).**
JPatterns incluye los patrones del GoF, tres patrones empresariales y Null Object. Para otros patrones, usa el
Javadoc de tu clase. No fuerces la anotación de un patrón distinto.

**¿Cómo anoto un patrón que el JDK o Spring implementan por mí?**
No hace falta: has *usado* un patrón, no lo has aplicado. Si tu diseño depende de él, menciónalo en el `comment` de
tu propia clase (por ejemplo, un `@Service` cuyos métodos `@Transactional` dependen de los proxies de Spring).

**¿Dónde está el Javadoc?**
En el IDE: pasa el ratón por encima de una anotación para leerlo. El Javadoc de la versión 0.0.1 es breve (sobre todo
la intención de cada patrón); la documentación completa está en este sitio y en el código fuente de este repositorio.

---

JPatterns fue creado por Michael Hunger y Heinz Kabutz ([jexp/jpatterns](https://github.com/jexp/jpatterns)) y se
distribuye con la licencia Apache 2.0. Este fork, con la documentación y los ejemplos ampliados, lo mantiene el
profesorado de *Diseño y Pruebas 1* (Universidad de Sevilla).
