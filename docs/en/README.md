# JPatterns: student documentation

**English** · [Español](../es/README.md) · [Back to the repository](../../README.md)

JPatterns is a set of Java annotations to **document the design patterns you apply in your code**: which pattern
it is, which role each class plays and why. The annotations do not change how your program behaves; they make the
design explicit for your team-mates, your teachers and your future self, and they can be read by tools.

> **Version:** use the original release `org.jpatterns:jpatterns:0.0.1` from Maven Central (see
> [installation](installation.md)). Everything on this site works with it; the only annotation that does not exist in
> 0.0.1 is marked as such.

## Start here

1. [Installation](installation.md): add the library to your Maven or Gradle project.
2. [User guide](user-guide.md): how the annotations work, where to put them, best practices and common errors.
3. [Quick reference](quick-reference.md): every annotation, where it can be placed and its attributes.
4. One page per pattern (below): intent, roles, class diagram, a complete compiled example, its use in Java and
   Spring, and common mistakes.

## Minimal example

```java
import org.jpatterns.gof.StrategyPattern;

@StrategyPattern.Strategy
interface MoveStrategy { int chooseColumn(List<Integer> freeColumns); }

@StrategyPattern.ConcreteStrategy(comment = "Easy bot")
class FirstFreeColumn implements MoveStrategy { /* ... */ }

@StrategyPattern.Context
class Bot {
  @StrategyPattern.StrategyField
  private MoveStrategy strategy;
  /* ... */
}
```

## The patterns

### Creational patterns

| Pattern | Annotation | Roles | Example |
|---|---|---|---|
| [Abstract Factory](patterns/abstract-factory.md) | `@AbstractFactoryPattern` | `AbstractFactory`, `ConcreteFactory`, `AbstractProduct`, `ConcreteProduct`, `FactoryMethod` | [`AbstractFactoryExampleTest.java`](../../src/test/java/org/jpatterns/examples/abstractfactory/AbstractFactoryExampleTest.java) |
| [Builder](patterns/builder.md) | `@BuilderPattern` | `Director`, `Builder`, `ConcreteBuilder`, `Product` | [`BuilderExampleTest.java`](../../src/test/java/org/jpatterns/examples/builder/BuilderExampleTest.java) |
| [Factory Method](patterns/factory-method.md) | `@FactoryMethodPattern` | `Creator`, `ConcreteCreator`, `Product`, `ConcreteProduct` | [`FactoryMethodExampleTest.java`](../../src/test/java/org/jpatterns/examples/factorymethod/FactoryMethodExampleTest.java) |
| [Prototype](patterns/prototype.md) | `@PrototypePattern` | `Prototype`, `ConcretePrototype`, `Operation` | [`PrototypeExampleTest.java`](../../src/test/java/org/jpatterns/examples/prototype/PrototypeExampleTest.java) |
| [Singleton](patterns/singleton.md) | `@SingletonPattern` | `Singleton`, `SingletonMethod` | [`SingletonExampleTest.java`](../../src/test/java/org/jpatterns/examples/singleton/SingletonExampleTest.java) |

### Structural patterns

| Pattern | Annotation | Roles | Example |
|---|---|---|---|
| [Adapter](patterns/adapter.md) | `@AdapterPattern` | `Adapter`, `Adaptee` | [`AdapterExampleTest.java`](../../src/test/java/org/jpatterns/examples/adapter/AdapterExampleTest.java) |
| [Bridge](patterns/bridge.md) | `@BridgePattern` | `Abstraction`, `RefinedAbstraction`, `Implementor`, `ConcreteImplementor` | [`BridgeExampleTest.java`](../../src/test/java/org/jpatterns/examples/bridge/BridgeExampleTest.java) |
| [Composite](patterns/composite.md) | `@CompositePattern` | `Component`, `Leaf`, `Composite` | [`CompositeExampleTest.java`](../../src/test/java/org/jpatterns/examples/composite/CompositeExampleTest.java) |
| [Decorator](patterns/decorator.md) | `@DecoratorPattern` | `Component`, `ConcreteComponent`, `Decorator`, `ConcreteDecorator` | [`DecoratorExampleTest.java`](../../src/test/java/org/jpatterns/examples/decorator/DecoratorExampleTest.java) |
| [Facade](patterns/facade.md) | `@FacadePattern` | – | [`FacadeExampleTest.java`](../../src/test/java/org/jpatterns/examples/facade/FacadeExampleTest.java) |
| [Flyweight](patterns/flyweight.md) | `@FlyweightPattern` | `Flyweight`, `ConcreteFlyweight`, `UnsharedConcreteFlyweight`, `FlyweightFactory` | [`FlyweightExampleTest.java`](../../src/test/java/org/jpatterns/examples/flyweight/FlyweightExampleTest.java) |
| [Proxy](patterns/proxy.md) | `@ProxyPattern` | `Subject`, `RealSubject`, `Proxy`, `Client` | [`ProxyExampleTest.java`](../../src/test/java/org/jpatterns/examples/proxy/ProxyExampleTest.java) |

### Behavioral patterns

| Pattern | Annotation | Roles | Example |
|---|---|---|---|
| [Chain of Responsibility](patterns/chain-of-responsibility.md) | `@ChainOfResponsibilityPattern` | `Handler`, `ConcreteHandler` | [`ChainOfResponsibilityExampleTest.java`](../../src/test/java/org/jpatterns/examples/chainofresponsibility/ChainOfResponsibilityExampleTest.java) |
| [Command](patterns/command.md) | `@CommandPattern` | `Command`, `ConcreteCommand`, `Invoker`, `Receiver`, `Client` | [`CommandExampleTest.java`](../../src/test/java/org/jpatterns/examples/command/CommandExampleTest.java) |
| [Interpreter](patterns/interpreter.md) | `@InterpreterPattern` | `AbstractExpression`, `TerminalExpression`, `NonterminalExpression`, `Context` | [`InterpreterExampleTest.java`](../../src/test/java/org/jpatterns/examples/interpreter/InterpreterExampleTest.java) |
| [Iterator](patterns/iterator.md) | `@IteratorPattern` | `Aggregate`, `ConcreteAggregate`, `Iterator`, `ConcreteIterator` | [`IteratorExampleTest.java`](../../src/test/java/org/jpatterns/examples/iterator/IteratorExampleTest.java) |
| [Mediator](patterns/mediator.md) | `@MediatorPattern` | `Mediator`, `ConcreteMediator`, `Colleague`, `ConcreteColleague` | [`MediatorExampleTest.java`](../../src/test/java/org/jpatterns/examples/mediator/MediatorExampleTest.java) |
| [Memento](patterns/memento.md) | `@MementoPattern` | `Originator`, `Memento`, `MementoImpl`, `Caretaker` | [`MementoExampleTest.java`](../../src/test/java/org/jpatterns/examples/memento/MementoExampleTest.java) |
| [Observer](patterns/observer.md) | `@ObserverPattern` | `Subject`, `ConcreteSubject`, `Observer`, `ConcreteObserver` | [`ObserverExampleTest.java`](../../src/test/java/org/jpatterns/examples/observer/ObserverExampleTest.java) |
| [State](patterns/state.md) | `@StatePattern` | `Context`, `State`, `ConcreteState` | [`StateExampleTest.java`](../../src/test/java/org/jpatterns/examples/state/StateExampleTest.java) |
| [Strategy](patterns/strategy.md) | `@StrategyPattern` | `Context`, `Strategy`, `ConcreteStrategy`, `StrategyField` | [`StrategyExampleTest.java`](../../src/test/java/org/jpatterns/examples/strategy/StrategyExampleTest.java) |
| [Template Method](patterns/template-method.md) | `@TemplateMethodPattern` | `AbstractClass`, `ConcreteClass`, `TemplateMethod`, `PrimitiveOperation` | [`TemplateMethodExampleTest.java`](../../src/test/java/org/jpatterns/examples/templatemethod/TemplateMethodExampleTest.java) |
| [Visitor](patterns/visitor.md) | `@VisitorPattern` | `Visitor`, `ConcreteVisitor`, `Element`, `ConcreteElement`, `ObjectStructure` | [`VisitorExampleTest.java`](../../src/test/java/org/jpatterns/examples/visitor/VisitorExampleTest.java) |

### Enterprise patterns (Java EE)

| Pattern | Annotation | Roles | Example |
|---|---|---|---|
| [Business Delegate](patterns/business-delegate.md) | `@BusinessDelegatePattern` | `BusinessDelegate`, `BusinessService` | [`BusinessDelegateExampleTest.java`](../../src/test/java/org/jpatterns/examples/businessdelegate/BusinessDelegateExampleTest.java) |
| [Data Access Object (DAO)](patterns/data-access-object.md) | `@DataAccessObjectPattern` | `BusinessObject`, `Dao`, `DataSource`, `ValueObject` | [`DataAccessObjectExampleTest.java`](../../src/test/java/org/jpatterns/examples/dao/DataAccessObjectExampleTest.java) |
| [Model-View-Controller (MVC)](patterns/model-view-controller.md) | `@ModelViewController` | `Model`, `View`, `Controller` | [`ModelViewControllerExampleTest.java`](../../src/test/java/org/jpatterns/examples/mvc/ModelViewControllerExampleTest.java) |

### Other patterns

| Pattern | Annotation | Roles | Example |
|---|---|---|---|
| [Null Object](patterns/null-object.md) | `@NullObjectPattern` | `AbstractObject`, `RealObject`, `NullObject`, `Client` | [`NullObjectExampleTest.java`](../../src/test/java/org/jpatterns/examples/nullobject/NullObjectExampleTest.java) |

## Which pattern do I need?

| Problem | Pattern |
|---|---|
| Create families of objects that must be used together | [Abstract Factory](patterns/abstract-factory.md) |
| Build a complex object step by step / avoid constructors with many parameters | [Builder](patterns/builder.md) |
| Let subclasses decide which class to instantiate | [Factory Method](patterns/factory-method.md) |
| Create objects by copying a configured instance | [Prototype](patterns/prototype.md) |
| Guarantee a single instance (outside Spring) | [Singleton](patterns/singleton.md) |
| Use a class whose interface does not fit | [Adapter](patterns/adapter.md) |
| Avoid a combinatorial explosion of subclasses (what × how) | [Bridge](patterns/bridge.md) |
| Represent part-whole hierarchies (trees) | [Composite](patterns/composite.md) |
| Add responsibilities to an object at runtime | [Decorator](patterns/decorator.md) |
| Offer a simple entry point to a complex subsystem | [Facade](patterns/facade.md) |
| Share many small identical objects to save memory | [Flyweight](patterns/flyweight.md) |
| Control access to an object (lazy creation, permissions, cache, remote) | [Proxy](patterns/proxy.md) |
| Pass a request along a series of handlers | [Chain of Responsibility](patterns/chain-of-responsibility.md) |
| Turn actions into objects (undo, queues, history) | [Command](patterns/command.md) |
| Evaluate sentences of a small language | [Interpreter](patterns/interpreter.md) |
| Traverse a collection without exposing its structure | [Iterator](patterns/iterator.md) |
| Untangle many-to-many communication between objects | [Mediator](patterns/mediator.md) |
| Save and restore the state of an object | [Memento](patterns/memento.md), [Command](patterns/command.md) |
| Notify several objects when something changes | [Observer](patterns/observer.md) |
| Replace a `switch` on the state of an object | [State](patterns/state.md) |
| Choose between interchangeable algorithms | [Strategy](patterns/strategy.md) |
| Fix the skeleton of an algorithm and vary some steps | [Template Method](patterns/template-method.md) |
| Add operations to a stable class hierarchy | [Visitor](patterns/visitor.md) |
| Hide the details of calling a remote business service | [Business Delegate](patterns/business-delegate.md) |
| Separate business logic from data access | [Data Access Object (DAO)](patterns/data-access-object.md) |
| Separate presentation, control and domain | [Model-View-Controller (MVC)](patterns/model-view-controller.md) |
| Avoid `null` checks for optional collaborators | [Null Object](patterns/null-object.md) |

A pattern is a solution to a recurring problem *in a context*: do not apply it unless you have the problem. Many pairs of patterns have almost the same class diagram (State/Strategy, Decorator/Proxy, Bridge/Adapter...); what distinguishes them is the **intent**, which is precisely what these annotations record.
