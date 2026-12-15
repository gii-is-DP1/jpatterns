# JPatterns: design pattern annotations

**[English](#english)** · **[Español](#español)**

Fork of [jexp/jpatterns](https://github.com/jexp/jpatterns) maintained by the teaching staff of
*Diseño y Pruebas 1* (DP1), Universidad de Sevilla, with exhaustive documentation and examples for students.

```java
@StrategyPattern.Strategy
interface MoveStrategy { int chooseColumn(List<Integer> freeColumns); }

@StrategyPattern.ConcreteStrategy(comment = "Medium bot: prefers the centre of the board")
class CentreFirst implements MoveStrategy { /* ... */ }
```

---

## English

JPatterns is a collection of Java annotations to **document the design patterns used in your code**: which pattern,
which role each class plays and why. Design patterns are usually encoded in an ad-hoc fashion (class names,
comments), and it is impossible to determine a pattern accurately from the class structure alone without knowing
the intent of the author. These annotations make that intent explicit, are checked by the compiler, shown by the
IDE and readable by tools.

- 📘 **[Student documentation](docs/en/README.md)**: index of patterns and "which pattern do I need?" table.
- 🛠️ [Installation](docs/en/installation.md) (Maven / Gradle, via JitPack).
- 📖 [User guide](docs/en/user-guide.md): how the annotations work, best practices, common errors, reflection.
- 🔎 [Quick reference](docs/en/quick-reference.md): every annotation, where it can be placed and its attributes.
- 🧩 One page per pattern with intent, roles, class diagram, a complete example that compiles and runs, its use in
  Java/Spring and common mistakes.

**Patterns covered (27):** the 23 GoF patterns (Abstract Factory, Builder, Factory Method, Prototype, Singleton,
Adapter, Bridge, Composite, Decorator, Facade, Flyweight, Proxy, Chain of Responsibility, Command, Interpreter,
Iterator, Mediator, Memento, Observer, State, Strategy, Template Method, Visitor), Business Delegate, Data Access
Object, Model-View-Controller and Null Object.

**Quick start** (Maven, through [JitPack](https://jitpack.io)):

```xml
<repositories>
  <repository><id>jitpack.io</id><url>https://jitpack.io</url></repository>
</repositories>

<dependency>
  <groupId>com.github.gii-is-DP1</groupId>
  <artifactId>jpatterns</artifactId>
  <version>v0.1.0</version>
</dependency>
```

---

## Español

JPatterns es una colección de anotaciones Java para **documentar los patrones de diseño que usas en tu código**: qué
patrón, qué rol desempeña cada clase y por qué. Los patrones de diseño suelen quedar codificados de forma
improvisada (en nombres de clases, en comentarios), y es imposible reconocerlos con precisión solo a partir de la
estructura de clases sin conocer la intención de quien los aplicó. Estas anotaciones hacen explícita esa intención;
las comprueba el compilador, las muestra el IDE y las pueden leer las herramientas.

- 📘 **[Documentación para estudiantes](docs/es/README.md)**: índice de patrones y tabla "¿qué patrón necesito?".
- 🛠️ [Instalación](docs/es/instalacion.md) (Maven / Gradle, mediante JitPack).
- 📖 [Guía de uso](docs/es/guia-de-uso.md): cómo funcionan las anotaciones, buenas prácticas, errores típicos, reflexión.
- 🔎 [Referencia rápida](docs/es/referencia-rapida.md): todas las anotaciones, dónde se pueden poner y sus atributos.
- 🧩 Una página por patrón con la intención, los roles, el diagrama de clases, un ejemplo completo que compila y se
  ejecuta, su uso en Java/Spring y errores frecuentes.

**Patrones incluidos (27):** los 23 patrones del GoF (Abstract Factory, Builder, Factory Method, Prototype,
Singleton, Adapter, Bridge, Composite, Decorator, Facade, Flyweight, Proxy, Chain of Responsibility, Command,
Interpreter, Iterator, Mediator, Memento, Observer, State, Strategy, Template Method, Visitor), Business Delegate,
Data Access Object, Modelo-Vista-Controlador y Null Object.

**Inicio rápido** (Maven, mediante [JitPack](https://jitpack.io)):

```xml
<repositories>
  <repository><id>jitpack.io</id><url>https://jitpack.io</url></repository>
</repositories>

<dependency>
  <groupId>com.github.gii-is-DP1</groupId>
  <artifactId>jpatterns</artifactId>
  <version>v0.1.0</version>
</dependency>
```

---

## Repository layout / Estructura del repositorio

| Path / Ruta | Contents / Contenido |
|---|---|
| [`src/main/java/org/jpatterns`](src/main/java/org/jpatterns) | The annotations, with full Javadoc (English) / Las anotaciones, con Javadoc completo (en inglés) |
| [`src/test/java/org/jpatterns/examples`](src/test/java/org/jpatterns/examples) | One complete example per pattern (run as tests) / Un ejemplo completo por patrón (se ejecutan como tests) |
| [`src/test/java/org/jpatterns`](src/test/java/org/jpatterns) | Original JPatterns tests / Tests originales de JPatterns |
| [`docs/en`](docs/en/README.md) · [`docs/es`](docs/es/README.md) | Student documentation / Documentación para estudiantes |

Build / Compilar: `mvn verify` (Java 8+; the tests run every example / los tests ejecutan todos los ejemplos).
Javadoc: `mvn javadoc:javadoc` → `target/site/apidocs`.

## Credits and license / Créditos y licencia

JPatterns was conceived during one of the Java Specialists Club design patterns sessions; the original project is
led by Michael Hunger and Heinz Kabutz, with contributions by Alex Gout, Marco Tedone and others. This fork keeps
the original API and adds documentation, examples and a modern build (see [CHANGES.md](CHANGES.md)).

Apache License 2.0, see [LICENSE.txt](LICENSE.txt).
