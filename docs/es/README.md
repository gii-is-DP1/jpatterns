# JPatterns: documentación para estudiantes

[English](../en/README.md) · **Español** · [Volver al repositorio](../../README.md)

JPatterns es un conjunto de anotaciones Java para **documentar los patrones de diseño que aplicas en tu código**: qué
patrón es, qué papel (rol) desempeña cada clase y por qué. Las anotaciones no cambian el comportamiento del programa;
hacen explícito el diseño para tus compañeros, tus profesores y para ti mismo dentro de unos meses, y además las
pueden leer las herramientas.

> **Versión:** usa la versión original `org.jpatterns:jpatterns:0.0.1` de Maven Central (ver
> [instalación](instalacion.md)). Todo lo que hay en este sitio funciona con ella; la única anotación que no existe en
> la 0.0.1 está señalada.

## Por dónde empezar

1. [Instalación](instalacion.md): añadir la biblioteca a tu proyecto Maven o Gradle.
2. [Guía de uso](guia-de-uso.md): cómo funcionan las anotaciones, dónde ponerlas, buenas prácticas y errores típicos.
3. [Referencia rápida](referencia-rapida.md): todas las anotaciones, dónde se pueden poner y sus atributos.
4. Una página por patrón (abajo): intención, roles, diagrama de clases, un ejemplo completo que compila, su uso en
   Java y en Spring, y errores frecuentes.

## Ejemplo mínimo

```java
import org.jpatterns.gof.StrategyPattern;

@StrategyPattern.Strategy
interface MoveStrategy { int chooseColumn(List<Integer> freeColumns); }

@StrategyPattern.ConcreteStrategy(comment = "Bot fácil")
class FirstFreeColumn implements MoveStrategy { /* ... */ }

@StrategyPattern.Context
class Bot {
  @StrategyPattern.StrategyField
  private MoveStrategy strategy;
  /* ... */
}
```

## Los patrones

### Patrones creacionales

| Patrón | Anotación | Roles | Ejemplo |
|---|---|---|---|
| [Abstract Factory (Fábrica abstracta)](patrones/abstract-factory.md) | `@AbstractFactoryPattern` | `AbstractFactory`, `ConcreteFactory`, `AbstractProduct`, `ConcreteProduct`, `FactoryMethod` | [`AbstractFactoryExampleTest.java`](../../src/test/java/org/jpatterns/examples/abstractfactory/AbstractFactoryExampleTest.java) |
| [Builder (Constructor)](patrones/builder.md) | `@BuilderPattern` | `Director`, `Builder`, `ConcreteBuilder`, `Product` | [`BuilderExampleTest.java`](../../src/test/java/org/jpatterns/examples/builder/BuilderExampleTest.java) |
| [Factory Method (Método fábrica)](patrones/factory-method.md) | `@FactoryMethodPattern` | `Creator`, `ConcreteCreator`, `Product`, `ConcreteProduct` | [`FactoryMethodExampleTest.java`](../../src/test/java/org/jpatterns/examples/factorymethod/FactoryMethodExampleTest.java) |
| [Prototype (Prototipo)](patrones/prototype.md) | `@PrototypePattern` | `Prototype`, `ConcretePrototype`, `Operation` | [`PrototypeExampleTest.java`](../../src/test/java/org/jpatterns/examples/prototype/PrototypeExampleTest.java) |
| [Singleton (Instancia única)](patrones/singleton.md) | `@SingletonPattern` | `Singleton`, `SingletonMethod` | [`SingletonExampleTest.java`](../../src/test/java/org/jpatterns/examples/singleton/SingletonExampleTest.java) |

### Patrones estructurales

| Patrón | Anotación | Roles | Ejemplo |
|---|---|---|---|
| [Adapter (Adaptador)](patrones/adapter.md) | `@AdapterPattern` | `Adapter`, `Adaptee` | [`AdapterExampleTest.java`](../../src/test/java/org/jpatterns/examples/adapter/AdapterExampleTest.java) |
| [Bridge (Puente)](patrones/bridge.md) | `@BridgePattern` | `Abstraction`, `RefinedAbstraction`, `Implementor`, `ConcreteImplementor` | [`BridgeExampleTest.java`](../../src/test/java/org/jpatterns/examples/bridge/BridgeExampleTest.java) |
| [Composite (Compuesto)](patrones/composite.md) | `@CompositePattern` | `Component`, `Leaf`, `Composite` | [`CompositeExampleTest.java`](../../src/test/java/org/jpatterns/examples/composite/CompositeExampleTest.java) |
| [Decorator (Decorador)](patrones/decorator.md) | `@DecoratorPattern` | `Component`, `ConcreteComponent`, `Decorator`, `ConcreteDecorator` | [`DecoratorExampleTest.java`](../../src/test/java/org/jpatterns/examples/decorator/DecoratorExampleTest.java) |
| [Facade (Fachada)](patrones/facade.md) | `@FacadePattern` | – | [`FacadeExampleTest.java`](../../src/test/java/org/jpatterns/examples/facade/FacadeExampleTest.java) |
| [Flyweight (Peso ligero)](patrones/flyweight.md) | `@FlyweightPattern` | `Flyweight`, `ConcreteFlyweight`, `UnsharedConcreteFlyweight`, `FlyweightFactory` | [`FlyweightExampleTest.java`](../../src/test/java/org/jpatterns/examples/flyweight/FlyweightExampleTest.java) |
| [Proxy (Apoderado)](patrones/proxy.md) | `@ProxyPattern` | `Subject`, `RealSubject`, `Proxy`, `Client` | [`ProxyExampleTest.java`](../../src/test/java/org/jpatterns/examples/proxy/ProxyExampleTest.java) |

### Patrones de comportamiento

| Patrón | Anotación | Roles | Ejemplo |
|---|---|---|---|
| [Chain of Responsibility (Cadena de responsabilidad)](patrones/chain-of-responsibility.md) | `@ChainOfResponsibilityPattern` | `Handler`, `ConcreteHandler` | [`ChainOfResponsibilityExampleTest.java`](../../src/test/java/org/jpatterns/examples/chainofresponsibility/ChainOfResponsibilityExampleTest.java) |
| [Command (Orden)](patrones/command.md) | `@CommandPattern` | `Command`, `ConcreteCommand`, `Invoker`, `Receiver`, `Client` | [`CommandExampleTest.java`](../../src/test/java/org/jpatterns/examples/command/CommandExampleTest.java) |
| [Interpreter (Intérprete)](patrones/interpreter.md) | `@InterpreterPattern` | `AbstractExpression`, `TerminalExpression`, `NonterminalExpression`, `Context` | [`InterpreterExampleTest.java`](../../src/test/java/org/jpatterns/examples/interpreter/InterpreterExampleTest.java) |
| [Iterator (Iterador)](patrones/iterator.md) | `@IteratorPattern` | `Aggregate`, `ConcreteAggregate`, `Iterator`, `ConcreteIterator` | [`IteratorExampleTest.java`](../../src/test/java/org/jpatterns/examples/iterator/IteratorExampleTest.java) |
| [Mediator (Mediador)](patrones/mediator.md) | `@MediatorPattern` | `Mediator`, `ConcreteMediator`, `Colleague`, `ConcreteColleague` | [`MediatorExampleTest.java`](../../src/test/java/org/jpatterns/examples/mediator/MediatorExampleTest.java) |
| [Memento (Recuerdo)](patrones/memento.md) | `@MementoPattern` | `Originator`, `Memento`, `MementoImpl`, `Caretaker` | [`MementoExampleTest.java`](../../src/test/java/org/jpatterns/examples/memento/MementoExampleTest.java) |
| [Observer (Observador)](patrones/observer.md) | `@ObserverPattern` | `Subject`, `ConcreteSubject`, `Observer`, `ConcreteObserver` | [`ObserverExampleTest.java`](../../src/test/java/org/jpatterns/examples/observer/ObserverExampleTest.java) |
| [State (Estado)](patrones/state.md) | `@StatePattern` | `Context`, `State`, `ConcreteState` | [`StateExampleTest.java`](../../src/test/java/org/jpatterns/examples/state/StateExampleTest.java) |
| [Strategy (Estrategia)](patrones/strategy.md) | `@StrategyPattern` | `Context`, `Strategy`, `ConcreteStrategy`, `StrategyField` | [`StrategyExampleTest.java`](../../src/test/java/org/jpatterns/examples/strategy/StrategyExampleTest.java) |
| [Template Method (Método plantilla)](patrones/template-method.md) | `@TemplateMethodPattern` | `AbstractClass`, `ConcreteClass`, `TemplateMethod`, `PrimitiveOperation` | [`TemplateMethodExampleTest.java`](../../src/test/java/org/jpatterns/examples/templatemethod/TemplateMethodExampleTest.java) |
| [Visitor (Visitante)](patrones/visitor.md) | `@VisitorPattern` | `Visitor`, `ConcreteVisitor`, `Element`, `ConcreteElement`, `ObjectStructure` | [`VisitorExampleTest.java`](../../src/test/java/org/jpatterns/examples/visitor/VisitorExampleTest.java) |

### Patrones empresariales (Java EE)

| Patrón | Anotación | Roles | Ejemplo |
|---|---|---|---|
| [Business Delegate (Delegado de negocio)](patrones/business-delegate.md) | `@BusinessDelegatePattern` | `BusinessDelegate`, `BusinessService` | [`BusinessDelegateExampleTest.java`](../../src/test/java/org/jpatterns/examples/businessdelegate/BusinessDelegateExampleTest.java) |
| [Data Access Object (DAO, Objeto de acceso a datos)](patrones/data-access-object.md) | `@DataAccessObjectPattern` | `BusinessObject`, `Dao`, `DataSource`, `ValueObject` | [`DataAccessObjectExampleTest.java`](../../src/test/java/org/jpatterns/examples/dao/DataAccessObjectExampleTest.java) |
| [Modelo-Vista-Controlador (MVC)](patrones/model-view-controller.md) | `@ModelViewController` | `Model`, `View`, `Controller` | [`ModelViewControllerExampleTest.java`](../../src/test/java/org/jpatterns/examples/mvc/ModelViewControllerExampleTest.java) |

### Otros patrones

| Patrón | Anotación | Roles | Ejemplo |
|---|---|---|---|
| [Null Object (Objeto nulo)](patrones/null-object.md) | `@NullObjectPattern` | `AbstractObject`, `RealObject`, `NullObject`, `Client` | [`NullObjectExampleTest.java`](../../src/test/java/org/jpatterns/examples/nullobject/NullObjectExampleTest.java) |

## ¿Qué patrón necesito?

| Problema | Patrón |
|---|---|
| Crear familias de objetos que deben usarse juntos | [Abstract Factory](patrones/abstract-factory.md) |
| Construir un objeto complejo paso a paso / evitar constructores con muchos parámetros | [Builder](patrones/builder.md) |
| Dejar que las subclases decidan qué clase instanciar | [Factory Method](patrones/factory-method.md) |
| Crear objetos copiando una instancia ya configurada | [Prototype](patrones/prototype.md) |
| Garantizar una única instancia (fuera de Spring) | [Singleton](patrones/singleton.md) |
| Usar una clase cuya interfaz no encaja | [Adapter](patrones/adapter.md) |
| Evitar la explosión combinatoria de subclases (qué × cómo) | [Bridge](patrones/bridge.md) |
| Representar jerarquías parte-todo (árboles) | [Composite](patrones/composite.md) |
| Añadir responsabilidades a un objeto en tiempo de ejecución | [Decorator](patrones/decorator.md) |
| Ofrecer un punto de entrada sencillo a un subsistema complejo | [Facade](patrones/facade.md) |
| Compartir muchos objetos pequeños idénticos para ahorrar memoria | [Flyweight](patrones/flyweight.md) |
| Controlar el acceso a un objeto (creación perezosa, permisos, caché, remoto) | [Proxy](patrones/proxy.md) |
| Pasar una petición por una serie de manejadores | [Chain of Responsibility](patrones/chain-of-responsibility.md) |
| Convertir acciones en objetos (deshacer, colas, historial) | [Command](patrones/command.md) |
| Evaluar frases de un lenguaje pequeño | [Interpreter](patrones/interpreter.md) |
| Recorrer una colección sin exponer su estructura | [Iterator](patrones/iterator.md) |
| Desenredar la comunicación muchos-a-muchos entre objetos | [Mediator](patrones/mediator.md) |
| Guardar y restaurar el estado de un objeto | [Memento](patrones/memento.md), [Command](patrones/command.md) |
| Avisar a varios objetos cuando algo cambia | [Observer](patrones/observer.md) |
| Sustituir un `switch` sobre el estado de un objeto | [State](patrones/state.md) |
| Elegir entre algoritmos intercambiables | [Strategy](patrones/strategy.md) |
| Fijar el esqueleto de un algoritmo y variar algunos pasos | [Template Method](patrones/template-method.md) |
| Añadir operaciones a una jerarquía de clases estable | [Visitor](patrones/visitor.md) |
| Ocultar los detalles de invocar un servicio de negocio remoto | [Business Delegate](patrones/business-delegate.md) |
| Separar la lógica de negocio del acceso a datos | [Data Access Object (DAO)](patrones/data-access-object.md) |
| Separar presentación, control y dominio | [Model-View-Controller (MVC)](patrones/model-view-controller.md) |
| Evitar comprobaciones de `null` para colaboradores opcionales | [Null Object](patrones/null-object.md) |

Un patrón es una solución a un problema recurrente *en un contexto*: no lo apliques si no tienes el problema. Muchas parejas de patrones tienen casi el mismo diagrama de clases (State/Strategy, Decorator/Proxy, Bridge/Adapter...); lo que las distingue es la **intención**, que es precisamente lo que registran estas anotaciones.
