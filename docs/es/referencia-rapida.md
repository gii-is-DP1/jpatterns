# Referencia rápida

[English](../en/quick-reference.md) · **Español** · [Índice](README.md) · [Guía de uso](guia-de-uso.md)

Todas las anotaciones de la biblioteca, dónde se pueden poner y sus atributos. Esta página se genera a partir de las
anotaciones compiladas, así que es exacta. Todas las anotaciones se conservan en tiempo de ejecución
(`RetentionPolicy.RUNTIME`) y ninguna la heredan las subclases. Las anotaciones marcadas *(no existe en 0.0.1)* no
están en la versión publicada en Maven Central.

Atributos comunes (presentes en todas las anotaciones de patrón y de rol):

| Atributo | Tipo | Por defecto | Significado |
|---|---|---|---|
| `participants` | `Class[]` | `{}` | Otras clases que participan en la misma instancia del patrón. Es documentación: el compilador no comprueba que realmente desempeñen un rol. Por defecto: ninguna. |
| `comment` | `String` | `""` | Texto libre que explica cómo o por qué se aplica aquí el patrón (o el rol). Por defecto: vacío. |

## Patrones creacionales

### AbstractFactoryPattern

[Abstract Factory (Fábrica abstracta)](patrones/abstract-factory.md) · `org.jpatterns.gof.AbstractFactoryPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@AbstractFactoryPattern` | clases, interfaces y enums | – |
| `@AbstractFactoryPattern.AbstractFactory` | clases, interfaces y enums | – |
| `@AbstractFactoryPattern.ConcreteFactory` | clases, interfaces y enums | – |
| `@AbstractFactoryPattern.AbstractProduct` | clases, interfaces y enums | – |
| `@AbstractFactoryPattern.ConcreteProduct` | clases, interfaces y enums | – |
| `@AbstractFactoryPattern.FactoryMethod` | métodos | – |

### BuilderPattern

[Builder (Constructor)](patrones/builder.md) · `org.jpatterns.gof.BuilderPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@BuilderPattern` | clases, interfaces y enums | – |
| `@BuilderPattern.Director` | clases, interfaces y enums | – |
| `@BuilderPattern.Builder` | clases, interfaces y enums | – |
| `@BuilderPattern.ConcreteBuilder` | clases, interfaces y enums | – |
| `@BuilderPattern.Product` | clases, interfaces y enums | – |

### FactoryMethodPattern

[Factory Method (Método fábrica)](patrones/factory-method.md) · `org.jpatterns.gof.FactoryMethodPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@FactoryMethodPattern` | clases, interfaces y enums | – |
| `@FactoryMethodPattern.Creator` | clases, interfaces y enums | – |
| `@FactoryMethodPattern.ConcreteCreator` | clases, interfaces y enums | – |
| `@FactoryMethodPattern.Product` | clases, interfaces y enums | – |
| `@FactoryMethodPattern.ConcreteProduct` | clases, interfaces y enums | – |

### PrototypePattern

[Prototype (Prototipo)](patrones/prototype.md) · `org.jpatterns.gof.PrototypePattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@PrototypePattern` | clases, interfaces y enums | – |
| `@PrototypePattern.Prototype` | clases, interfaces y enums | – |
| `@PrototypePattern.ConcretePrototype` | clases, interfaces y enums | – |
| `@PrototypePattern.Operation` | métodos | – |

### SingletonPattern

[Singleton (Instancia única)](patrones/singleton.md) · `org.jpatterns.gof.SingletonPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@SingletonPattern` | clases, interfaces y enums | – |
| `@SingletonPattern.Singleton` | clases, interfaces y enums | `variation` (`SingletonPattern.Variation` = `SingletonPattern.Variation.LAZY`) |
| `@SingletonPattern.SingletonMethod` | métodos | – |

- `SingletonPattern.Variation`: `LAZY`, `EAGER`

## Patrones estructurales

### AdapterPattern

[Adapter (Adaptador)](patrones/adapter.md) · `org.jpatterns.gof.AdapterPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@AdapterPattern` | clases, interfaces y enums | – |
| `@AdapterPattern.Adapter` | clases, interfaces y enums | `value` (`AdapterPattern.Variation` = `AdapterPattern.Variation.OBJECT`) |
| `@AdapterPattern.Adaptee` | clases, interfaces y enums | – |

- `AdapterPattern.Variation`: `OBJECT`, `CLASS`, `DYNAMIC`

### BridgePattern

[Bridge (Puente)](patrones/bridge.md) · `org.jpatterns.gof.BridgePattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@BridgePattern` | clases, interfaces y enums | – |
| `@BridgePattern.Abstraction` | clases, interfaces y enums | – |
| `@BridgePattern.RefinedAbstraction` | clases, interfaces y enums | – |
| `@BridgePattern.Implementor` | clases, interfaces y enums | – |
| `@BridgePattern.ConcreteImplementor` | clases, interfaces y enums | – |

### CompositePattern

[Composite (Compuesto)](patrones/composite.md) · `org.jpatterns.gof.CompositePattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@CompositePattern` | clases, interfaces y enums | – |
| `@CompositePattern.Component` | clases, interfaces y enums | – |
| `@CompositePattern.Leaf` | clases, interfaces y enums | – |
| `@CompositePattern.Composite` | clases, interfaces y enums | – |

### DecoratorPattern

[Decorator (Decorador)](patrones/decorator.md) · `org.jpatterns.gof.DecoratorPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@DecoratorPattern` | clases, interfaces y enums | – |
| `@DecoratorPattern.Component` | clases, interfaces y enums | – |
| `@DecoratorPattern.ConcreteComponent` | clases, interfaces y enums | – |
| `@DecoratorPattern.Decorator` | clases, interfaces y enums | – |
| `@DecoratorPattern.ConcreteDecorator` | clases, interfaces y enums | – |

### FacadePattern

[Facade (Fachada)](patrones/facade.md) · `org.jpatterns.gof.FacadePattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@FacadePattern` | clases, interfaces y enums | – |

### FlyweightPattern

[Flyweight (Peso ligero)](patrones/flyweight.md) · `org.jpatterns.gof.FlyweightPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@FlyweightPattern` | clases, interfaces y enums | – |
| `@FlyweightPattern.Flyweight` | clases, interfaces y enums | – |
| `@FlyweightPattern.ConcreteFlyweight` | clases, interfaces y enums | – |
| `@FlyweightPattern.UnsharedConcreteFlyweight` | clases, interfaces y enums | – |
| `@FlyweightPattern.FlyweightFactory` | clases, interfaces y enums | – |

### ProxyPattern

[Proxy (Apoderado)](patrones/proxy.md) · `org.jpatterns.gof.ProxyPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@ProxyPattern` | clases, interfaces y enums; atributos; variables locales | `variation` (`ProxyPattern.Variation` = `ProxyPattern.Variation.STATIC_MANUAL`) |
| `@ProxyPattern.Subject` | clases, interfaces y enums | – |
| `@ProxyPattern.RealSubject` | clases, interfaces y enums | – |
| `@ProxyPattern.Proxy` | clases, interfaces y enums | `type` (`ProxyPattern.Type` = `ProxyPattern.Type.UNDEFINED`), `variation` (`ProxyPattern.Variation` = `ProxyPattern.Variation.STATIC_MANUAL`) |
| `@ProxyPattern.Client` | clases, interfaces y enums; atributos; variables locales | – |

- `ProxyPattern.Type`: `UNDEFINED`, `VIRTUAL`, `REMOTE`, `PROTECTION`
- `ProxyPattern.Variation`: `STATIC_MANUAL`, `STATIC_GENERATED`, `DYNAMIC`

## Patrones de comportamiento

### ChainOfResponsibilityPattern

[Chain of Responsibility (Cadena de responsabilidad)](patrones/chain-of-responsibility.md) · `org.jpatterns.gof.ChainOfResponsibilityPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@ChainOfResponsibilityPattern` | clases, interfaces y enums | – |
| `@ChainOfResponsibilityPattern.Handler` | clases, interfaces y enums | – |
| `@ChainOfResponsibilityPattern.ConcreteHandler` | clases, interfaces y enums | `defaultHandler` (`boolean` = `false`) |

### CommandPattern

[Command (Orden)](patrones/command.md) · `org.jpatterns.gof.CommandPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@CommandPattern` | clases, interfaces y enums | – |
| `@CommandPattern.Command` | clases, interfaces y enums | `undoable` (`boolean` = `false`) |
| `@CommandPattern.ConcreteCommand` | clases, interfaces y enums | – |
| `@CommandPattern.Invoker` | clases, interfaces y enums | – |
| `@CommandPattern.Receiver` | clases, interfaces y enums | – |
| `@CommandPattern.Client` | clases, interfaces y enums | – |

### InterpreterPattern

[Interpreter (Intérprete)](patrones/interpreter.md) · `org.jpatterns.gof.InterpreterPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@InterpreterPattern` | clases, interfaces y enums | – |
| `@InterpreterPattern.AbstractExpression` | clases, interfaces y enums | – |
| `@InterpreterPattern.TerminalExpression` | clases, interfaces y enums | – |
| `@InterpreterPattern.NonterminalExpression` | clases, interfaces y enums | – |
| `@InterpreterPattern.Context` | clases, interfaces y enums | – |

### IteratorPattern

[Iterator (Iterador)](patrones/iterator.md) · `org.jpatterns.gof.IteratorPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@IteratorPattern` | clases, interfaces y enums | – |
| `@IteratorPattern.Aggregate` | clases, interfaces y enums | – |
| `@IteratorPattern.ConcreteAggregate` | clases, interfaces y enums | – |
| `@IteratorPattern.Iterator` | clases, interfaces y enums | – |
| `@IteratorPattern.ConcreteIterator` | clases, interfaces y enums | – |

### MediatorPattern

[Mediator (Mediador)](patrones/mediator.md) · `org.jpatterns.gof.MediatorPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@MediatorPattern` | clases, interfaces y enums | – |
| `@MediatorPattern.Mediator` | clases, interfaces y enums | – |
| `@MediatorPattern.ConcreteMediator` | clases, interfaces y enums | – |
| `@MediatorPattern.Colleague` | clases, interfaces y enums | – |
| `@MediatorPattern.ConcreteColleague` | clases, interfaces y enums | – |

### MementoPattern

[Memento (Recuerdo)](patrones/memento.md) · `org.jpatterns.gof.MementoPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@MementoPattern` | clases, interfaces y enums | – |
| `@MementoPattern.Originator` | clases, interfaces y enums | – |
| `@MementoPattern.Memento` | clases, interfaces y enums | – |
| `@MementoPattern.MementoImpl` **(no existe en 0.0.1)** | clases, interfaces y enums | – |
| `@MementoPattern.Caretaker` | clases, interfaces y enums | – |

### ObserverPattern

[Observer (Observador)](patrones/observer.md) · `org.jpatterns.gof.ObserverPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@ObserverPattern` | clases, interfaces y enums | – |
| `@ObserverPattern.Subject` | clases, interfaces y enums | – |
| `@ObserverPattern.ConcreteSubject` | clases, interfaces y enums | – |
| `@ObserverPattern.Observer` | clases, interfaces y enums | – |
| `@ObserverPattern.ConcreteObserver` | clases, interfaces y enums | – |

### StatePattern

[State (Estado)](patrones/state.md) · `org.jpatterns.gof.StatePattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@StatePattern` | clases, interfaces y enums | – |
| `@StatePattern.Context` | clases, interfaces y enums | – |
| `@StatePattern.State` | clases, interfaces y enums | – |
| `@StatePattern.ConcreteState` | clases, interfaces y enums | – |

### StrategyPattern

[Strategy (Estrategia)](patrones/strategy.md) · `org.jpatterns.gof.StrategyPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@StrategyPattern` | clases, interfaces y enums | – |
| `@StrategyPattern.Context` | clases, interfaces y enums | – |
| `@StrategyPattern.Strategy` | clases, interfaces y enums | – |
| `@StrategyPattern.ConcreteStrategy` | clases, interfaces y enums | – |
| `@StrategyPattern.StrategyField` | atributos | – |

### TemplateMethodPattern

[Template Method (Método plantilla)](patrones/template-method.md) · `org.jpatterns.gof.TemplateMethodPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@TemplateMethodPattern` | clases, interfaces y enums; métodos | – |
| `@TemplateMethodPattern.AbstractClass` | clases, interfaces y enums | – |
| `@TemplateMethodPattern.ConcreteClass` | clases, interfaces y enums | – |
| `@TemplateMethodPattern.TemplateMethod` | métodos | – |
| `@TemplateMethodPattern.PrimitiveOperation` | métodos | – |
| `@TemplateMethodPattern.PrimitiveMethod` **(obsoleta)** | métodos | – |

### VisitorPattern

[Visitor (Visitante)](patrones/visitor.md) · `org.jpatterns.gof.VisitorPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@VisitorPattern` | clases, interfaces y enums | – |
| `@VisitorPattern.Visitor` | clases, interfaces y enums | – |
| `@VisitorPattern.ConcreteVisitor` | clases, interfaces y enums | – |
| `@VisitorPattern.Element` | clases, interfaces y enums | – |
| `@VisitorPattern.ConcreteElement` | clases, interfaces y enums | – |
| `@VisitorPattern.ObjectStructure` | clases, interfaces y enums | – |

## Patrones empresariales (Java EE)

### BusinessDelegatePattern

[Business Delegate (Delegado de negocio)](patrones/business-delegate.md) · `org.jpatterns.jee.BusinessDelegatePattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@BusinessDelegatePattern` | clases, interfaces y enums | – |
| `@BusinessDelegatePattern.BusinessDelegate` | clases, interfaces y enums; atributos; variables locales; parámetros | – |
| `@BusinessDelegatePattern.BusinessService` | clases, interfaces y enums; atributos; variables locales; parámetros | – |

### DataAccessObjectPattern

[Data Access Object (DAO, Objeto de acceso a datos)](patrones/data-access-object.md) · `org.jpatterns.jee.DataAccessObjectPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@DataAccessObjectPattern` | clases, interfaces y enums | – |
| `@DataAccessObjectPattern.BusinessObject` | clases, interfaces y enums; atributos; variables locales; parámetros | – |
| `@DataAccessObjectPattern.Dao` | clases, interfaces y enums; atributos; variables locales; parámetros | – |
| `@DataAccessObjectPattern.DataSource` | clases, interfaces y enums; atributos; variables locales; parámetros | `dataSourceType` (`DataAccessObjectPattern.DataSourceType` = `DataAccessObjectPattern.DataSourceType.UNDEFINED`) |
| `@DataAccessObjectPattern.ValueObject` | clases, interfaces y enums; atributos; variables locales; parámetros | – |

- `DataAccessObjectPattern.DataSourceType`: `HIBERNATE`, `SPRING`, `ORACLE`, `DB2`, `MYSQL`, `SQLSERVER`, `SYBASE`, `BERKELEY`, `UNDEFINED`

### ModelViewController

[Modelo-Vista-Controlador (MVC)](patrones/model-view-controller.md) · `org.jpatterns.jee.ModelViewController`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@ModelViewController` | clases, interfaces y enums | – |
| `@ModelViewController.Model` | clases, interfaces y enums | – |
| `@ModelViewController.View` | clases, interfaces y enums | – |
| `@ModelViewController.Controller` | clases, interfaces y enums | – |

## Otros patrones

### NullObjectPattern

[Null Object (Objeto nulo)](patrones/null-object.md) · `org.jpatterns.plopd.NullObjectPattern`

| Anotación | Se puede poner en | Otros atributos (tipo = por defecto) |
|---|---|---|
| `@NullObjectPattern` | clases, interfaces y enums; atributos; variables locales | – |
| `@NullObjectPattern.AbstractObject` | clases, interfaces y enums | – |
| `@NullObjectPattern.RealObject` | clases, interfaces y enums | – |
| `@NullObjectPattern.NullObject` | clases, interfaces y enums | – |
| `@NullObjectPattern.Client` | clases, interfaces y enums; atributos; variables locales | – |

## Meta-anotación y anotaciones obsoletas

- `@org.jpatterns.core.DesignPattern` (sobre tipos de anotación) describe cada anotación de patrón: `source` (`Source`),
  `type` (`Type`), `urls` (`String[]`), `refactorings` (`Refactoring[]`) y `related` (`Class[]`). Nunca la escribes en
  tu código, pero puedes leerla por reflexión (ver la [guía de uso](guia-de-uso.md#leer-las-anotaciones-por-reflexión)).
- `Source`: `GoF`, `POSA`, `PoEAA`, `PLoPD3`, `CoreJ2EE`, `Other`, `Hophe`.
- `Type`: `CREATIONAL`, `STRUCTURAL`, `BEHAVIORAL`, `USER_INTERFACE`, `MESSAGING`, `ENTERPRISE`.
- `Refactoring`: `ExtractMethodObject`, `ExtractParameterObject`.
- `@org.jpatterns.doc.PatternComment` y `@org.jpatterns.doc.PatternParticipants` están **obsoletas**: usa los
  atributos `comment` y `participants` en su lugar.
