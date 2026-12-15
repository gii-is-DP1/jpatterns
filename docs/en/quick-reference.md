# Quick reference

**English** · [Español](../es/referencia-rapida.md) · [Index](README.md) · [User guide](user-guide.md)

Every annotation of the library, where it can be placed and its attributes. This page is generated from the
compiled annotations, so it is exact. All the annotations are retained at runtime (`RetentionPolicy.RUNTIME`)
and none of them is inherited by subclasses. Annotations marked *(not in 0.0.1)* do not exist in the version
published in Maven Central.

Common attributes (present in every pattern and role annotation):

| Attribute | Type | Default | Meaning |
|---|---|---|---|
| `participants` | `Class[]` | `{}` | Other classes that take part in the same instance of the pattern. It is documentation: the compiler does not check that they really play a role. Default: none. |
| `comment` | `String` | `""` | Free text explaining how or why the pattern (or role) is applied here. Default: empty. |

## Creational patterns

### AbstractFactoryPattern

[Abstract Factory](patterns/abstract-factory.md) · `org.jpatterns.gof.AbstractFactoryPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@AbstractFactoryPattern` | classes, interfaces and enums | – |
| `@AbstractFactoryPattern.AbstractFactory` | classes, interfaces and enums | – |
| `@AbstractFactoryPattern.ConcreteFactory` | classes, interfaces and enums | – |
| `@AbstractFactoryPattern.AbstractProduct` | classes, interfaces and enums | – |
| `@AbstractFactoryPattern.ConcreteProduct` | classes, interfaces and enums | – |
| `@AbstractFactoryPattern.FactoryMethod` | methods | – |

### BuilderPattern

[Builder](patterns/builder.md) · `org.jpatterns.gof.BuilderPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@BuilderPattern` | classes, interfaces and enums | – |
| `@BuilderPattern.Director` | classes, interfaces and enums | – |
| `@BuilderPattern.Builder` | classes, interfaces and enums | – |
| `@BuilderPattern.ConcreteBuilder` | classes, interfaces and enums | – |
| `@BuilderPattern.Product` | classes, interfaces and enums | – |

### FactoryMethodPattern

[Factory Method](patterns/factory-method.md) · `org.jpatterns.gof.FactoryMethodPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@FactoryMethodPattern` | classes, interfaces and enums | – |
| `@FactoryMethodPattern.Creator` | classes, interfaces and enums | – |
| `@FactoryMethodPattern.ConcreteCreator` | classes, interfaces and enums | – |
| `@FactoryMethodPattern.Product` | classes, interfaces and enums | – |
| `@FactoryMethodPattern.ConcreteProduct` | classes, interfaces and enums | – |

### PrototypePattern

[Prototype](patterns/prototype.md) · `org.jpatterns.gof.PrototypePattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@PrototypePattern` | classes, interfaces and enums | – |
| `@PrototypePattern.Prototype` | classes, interfaces and enums | – |
| `@PrototypePattern.ConcretePrototype` | classes, interfaces and enums | – |
| `@PrototypePattern.Operation` | methods | – |

### SingletonPattern

[Singleton](patterns/singleton.md) · `org.jpatterns.gof.SingletonPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@SingletonPattern` | classes, interfaces and enums | – |
| `@SingletonPattern.Singleton` | classes, interfaces and enums | `variation` (`SingletonPattern.Variation` = `SingletonPattern.Variation.LAZY`) |
| `@SingletonPattern.SingletonMethod` | methods | – |

- `SingletonPattern.Variation`: `LAZY`, `EAGER`

## Structural patterns

### AdapterPattern

[Adapter](patterns/adapter.md) · `org.jpatterns.gof.AdapterPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@AdapterPattern` | classes, interfaces and enums | – |
| `@AdapterPattern.Adapter` | classes, interfaces and enums | `value` (`AdapterPattern.Variation` = `AdapterPattern.Variation.OBJECT`) |
| `@AdapterPattern.Adaptee` | classes, interfaces and enums | – |

- `AdapterPattern.Variation`: `OBJECT`, `CLASS`, `DYNAMIC`

### BridgePattern

[Bridge](patterns/bridge.md) · `org.jpatterns.gof.BridgePattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@BridgePattern` | classes, interfaces and enums | – |
| `@BridgePattern.Abstraction` | classes, interfaces and enums | – |
| `@BridgePattern.RefinedAbstraction` | classes, interfaces and enums | – |
| `@BridgePattern.Implementor` | classes, interfaces and enums | – |
| `@BridgePattern.ConcreteImplementor` | classes, interfaces and enums | – |

### CompositePattern

[Composite](patterns/composite.md) · `org.jpatterns.gof.CompositePattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@CompositePattern` | classes, interfaces and enums | – |
| `@CompositePattern.Component` | classes, interfaces and enums | – |
| `@CompositePattern.Leaf` | classes, interfaces and enums | – |
| `@CompositePattern.Composite` | classes, interfaces and enums | – |

### DecoratorPattern

[Decorator](patterns/decorator.md) · `org.jpatterns.gof.DecoratorPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@DecoratorPattern` | classes, interfaces and enums | – |
| `@DecoratorPattern.Component` | classes, interfaces and enums | – |
| `@DecoratorPattern.ConcreteComponent` | classes, interfaces and enums | – |
| `@DecoratorPattern.Decorator` | classes, interfaces and enums | – |
| `@DecoratorPattern.ConcreteDecorator` | classes, interfaces and enums | – |

### FacadePattern

[Facade](patterns/facade.md) · `org.jpatterns.gof.FacadePattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@FacadePattern` | classes, interfaces and enums | – |

### FlyweightPattern

[Flyweight](patterns/flyweight.md) · `org.jpatterns.gof.FlyweightPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@FlyweightPattern` | classes, interfaces and enums | – |
| `@FlyweightPattern.Flyweight` | classes, interfaces and enums | – |
| `@FlyweightPattern.ConcreteFlyweight` | classes, interfaces and enums | – |
| `@FlyweightPattern.UnsharedConcreteFlyweight` | classes, interfaces and enums | – |
| `@FlyweightPattern.FlyweightFactory` | classes, interfaces and enums | – |

### ProxyPattern

[Proxy](patterns/proxy.md) · `org.jpatterns.gof.ProxyPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@ProxyPattern` | classes, interfaces and enums; fields; local variables | `variation` (`ProxyPattern.Variation` = `ProxyPattern.Variation.STATIC_MANUAL`) |
| `@ProxyPattern.Subject` | classes, interfaces and enums | – |
| `@ProxyPattern.RealSubject` | classes, interfaces and enums | – |
| `@ProxyPattern.Proxy` | classes, interfaces and enums | `type` (`ProxyPattern.Type` = `ProxyPattern.Type.UNDEFINED`), `variation` (`ProxyPattern.Variation` = `ProxyPattern.Variation.STATIC_MANUAL`) |
| `@ProxyPattern.Client` | classes, interfaces and enums; fields; local variables | – |

- `ProxyPattern.Type`: `UNDEFINED`, `VIRTUAL`, `REMOTE`, `PROTECTION`
- `ProxyPattern.Variation`: `STATIC_MANUAL`, `STATIC_GENERATED`, `DYNAMIC`

## Behavioral patterns

### ChainOfResponsibilityPattern

[Chain of Responsibility](patterns/chain-of-responsibility.md) · `org.jpatterns.gof.ChainOfResponsibilityPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@ChainOfResponsibilityPattern` | classes, interfaces and enums | – |
| `@ChainOfResponsibilityPattern.Handler` | classes, interfaces and enums | – |
| `@ChainOfResponsibilityPattern.ConcreteHandler` | classes, interfaces and enums | `defaultHandler` (`boolean` = `false`) |

### CommandPattern

[Command](patterns/command.md) · `org.jpatterns.gof.CommandPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@CommandPattern` | classes, interfaces and enums | – |
| `@CommandPattern.Command` | classes, interfaces and enums | `undoable` (`boolean` = `false`) |
| `@CommandPattern.ConcreteCommand` | classes, interfaces and enums | – |
| `@CommandPattern.Invoker` | classes, interfaces and enums | – |
| `@CommandPattern.Receiver` | classes, interfaces and enums | – |
| `@CommandPattern.Client` | classes, interfaces and enums | – |

### InterpreterPattern

[Interpreter](patterns/interpreter.md) · `org.jpatterns.gof.InterpreterPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@InterpreterPattern` | classes, interfaces and enums | – |
| `@InterpreterPattern.AbstractExpression` | classes, interfaces and enums | – |
| `@InterpreterPattern.TerminalExpression` | classes, interfaces and enums | – |
| `@InterpreterPattern.NonterminalExpression` | classes, interfaces and enums | – |
| `@InterpreterPattern.Context` | classes, interfaces and enums | – |

### IteratorPattern

[Iterator](patterns/iterator.md) · `org.jpatterns.gof.IteratorPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@IteratorPattern` | classes, interfaces and enums | – |
| `@IteratorPattern.Aggregate` | classes, interfaces and enums | – |
| `@IteratorPattern.ConcreteAggregate` | classes, interfaces and enums | – |
| `@IteratorPattern.Iterator` | classes, interfaces and enums | – |
| `@IteratorPattern.ConcreteIterator` | classes, interfaces and enums | – |

### MediatorPattern

[Mediator](patterns/mediator.md) · `org.jpatterns.gof.MediatorPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@MediatorPattern` | classes, interfaces and enums | – |
| `@MediatorPattern.Mediator` | classes, interfaces and enums | – |
| `@MediatorPattern.ConcreteMediator` | classes, interfaces and enums | – |
| `@MediatorPattern.Colleague` | classes, interfaces and enums | – |
| `@MediatorPattern.ConcreteColleague` | classes, interfaces and enums | – |

### MementoPattern

[Memento](patterns/memento.md) · `org.jpatterns.gof.MementoPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@MementoPattern` | classes, interfaces and enums | – |
| `@MementoPattern.Originator` | classes, interfaces and enums | – |
| `@MementoPattern.Memento` | classes, interfaces and enums | – |
| `@MementoPattern.MementoImpl` **(not in 0.0.1)** | classes, interfaces and enums | – |
| `@MementoPattern.Caretaker` | classes, interfaces and enums | – |

### ObserverPattern

[Observer](patterns/observer.md) · `org.jpatterns.gof.ObserverPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@ObserverPattern` | classes, interfaces and enums | – |
| `@ObserverPattern.Subject` | classes, interfaces and enums | – |
| `@ObserverPattern.ConcreteSubject` | classes, interfaces and enums | – |
| `@ObserverPattern.Observer` | classes, interfaces and enums | – |
| `@ObserverPattern.ConcreteObserver` | classes, interfaces and enums | – |

### StatePattern

[State](patterns/state.md) · `org.jpatterns.gof.StatePattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@StatePattern` | classes, interfaces and enums | – |
| `@StatePattern.Context` | classes, interfaces and enums | – |
| `@StatePattern.State` | classes, interfaces and enums | – |
| `@StatePattern.ConcreteState` | classes, interfaces and enums | – |

### StrategyPattern

[Strategy](patterns/strategy.md) · `org.jpatterns.gof.StrategyPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@StrategyPattern` | classes, interfaces and enums | – |
| `@StrategyPattern.Context` | classes, interfaces and enums | – |
| `@StrategyPattern.Strategy` | classes, interfaces and enums | – |
| `@StrategyPattern.ConcreteStrategy` | classes, interfaces and enums | – |
| `@StrategyPattern.StrategyField` | fields | – |

### TemplateMethodPattern

[Template Method](patterns/template-method.md) · `org.jpatterns.gof.TemplateMethodPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@TemplateMethodPattern` | classes, interfaces and enums; methods | – |
| `@TemplateMethodPattern.AbstractClass` | classes, interfaces and enums | – |
| `@TemplateMethodPattern.ConcreteClass` | classes, interfaces and enums | – |
| `@TemplateMethodPattern.TemplateMethod` | methods | – |
| `@TemplateMethodPattern.PrimitiveOperation` | methods | – |
| `@TemplateMethodPattern.PrimitiveMethod` **(deprecated)** | methods | – |

### VisitorPattern

[Visitor](patterns/visitor.md) · `org.jpatterns.gof.VisitorPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@VisitorPattern` | classes, interfaces and enums | – |
| `@VisitorPattern.Visitor` | classes, interfaces and enums | – |
| `@VisitorPattern.ConcreteVisitor` | classes, interfaces and enums | – |
| `@VisitorPattern.Element` | classes, interfaces and enums | – |
| `@VisitorPattern.ConcreteElement` | classes, interfaces and enums | – |
| `@VisitorPattern.ObjectStructure` | classes, interfaces and enums | – |

## Enterprise patterns (Java EE)

### BusinessDelegatePattern

[Business Delegate](patterns/business-delegate.md) · `org.jpatterns.jee.BusinessDelegatePattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@BusinessDelegatePattern` | classes, interfaces and enums | – |
| `@BusinessDelegatePattern.BusinessDelegate` | classes, interfaces and enums; fields; local variables; parameters | – |
| `@BusinessDelegatePattern.BusinessService` | classes, interfaces and enums; fields; local variables; parameters | – |

### DataAccessObjectPattern

[Data Access Object (DAO)](patterns/data-access-object.md) · `org.jpatterns.jee.DataAccessObjectPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@DataAccessObjectPattern` | classes, interfaces and enums | – |
| `@DataAccessObjectPattern.BusinessObject` | classes, interfaces and enums; fields; local variables; parameters | – |
| `@DataAccessObjectPattern.Dao` | classes, interfaces and enums; fields; local variables; parameters | – |
| `@DataAccessObjectPattern.DataSource` | classes, interfaces and enums; fields; local variables; parameters | `dataSourceType` (`DataAccessObjectPattern.DataSourceType` = `DataAccessObjectPattern.DataSourceType.UNDEFINED`) |
| `@DataAccessObjectPattern.ValueObject` | classes, interfaces and enums; fields; local variables; parameters | – |

- `DataAccessObjectPattern.DataSourceType`: `HIBERNATE`, `SPRING`, `ORACLE`, `DB2`, `MYSQL`, `SQLSERVER`, `SYBASE`, `BERKELEY`, `UNDEFINED`

### ModelViewController

[Model-View-Controller (MVC)](patterns/model-view-controller.md) · `org.jpatterns.jee.ModelViewController`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@ModelViewController` | classes, interfaces and enums | – |
| `@ModelViewController.Model` | classes, interfaces and enums | – |
| `@ModelViewController.View` | classes, interfaces and enums | – |
| `@ModelViewController.Controller` | classes, interfaces and enums | – |

## Other patterns

### NullObjectPattern

[Null Object](patterns/null-object.md) · `org.jpatterns.plopd.NullObjectPattern`

| Annotation | Allowed on | Other attributes (type = default) |
|---|---|---|
| `@NullObjectPattern` | classes, interfaces and enums; fields; local variables | – |
| `@NullObjectPattern.AbstractObject` | classes, interfaces and enums | – |
| `@NullObjectPattern.RealObject` | classes, interfaces and enums | – |
| `@NullObjectPattern.NullObject` | classes, interfaces and enums | – |
| `@NullObjectPattern.Client` | classes, interfaces and enums; fields; local variables | – |

## Meta-annotation and deprecated annotations

- `@org.jpatterns.core.DesignPattern` (on annotation types) describes each pattern annotation: `source` (`Source`),
  `type` (`Type`), `urls` (`String[]`), `refactorings` (`Refactoring[]`) and `related` (`Class[]`). You never write it
  in your code, but you can read it with reflection (see the [user guide](user-guide.md#reading-the-annotations-with-reflection)).
- `Source`: `GoF`, `POSA`, `PoEAA`, `PLoPD3`, `CoreJ2EE`, `Other`, `Hophe`.
- `Type`: `CREATIONAL`, `STRUCTURAL`, `BEHAVIORAL`, `USER_INTERFACE`, `MESSAGING`, `ENTERPRISE`.
- `Refactoring`: `ExtractMethodObject`, `ExtractParameterObject`.
- `@org.jpatterns.doc.PatternComment` and `@org.jpatterns.doc.PatternParticipants` are **deprecated**: use the
  `comment` and `participants` attributes instead.
