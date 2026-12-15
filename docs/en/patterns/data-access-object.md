# Data Access Object (DAO)

**English** · [Español](../../es/patrones/data-access-object.md) · [Index](../README.md) · [User guide](../user-guide.md) · [Quick reference](../quick-reference.md)

| | |
|---|---|
| **Category** | Enterprise (Java EE) |
| **Source** | Alur, Crupi & Malks, *Core J2EE Patterns*, 2nd ed. (2003) |
| **Package** | `org.jpatterns.jee` |
| **Pattern annotation** | `@DataAccessObjectPattern` |

## Intent

> Abstract and encapsulate all access to the data source. The DAO manages the connection with the data source to obtain and store data
>
> — Core J2EE Patterns, pg 391

## In a nutshell

All access to a data source (database, file, external service) is encapsulated in DAO objects. Business objects use the DAO interface and exchange simple data objects, without knowing how or where data is stored.

## When to use it

- You want to separate business logic from persistence logic.
- The data source may change (database vendor, file, web service) or must be replaced in tests.
- Several business objects need the same data access operations.

## Annotations

| Annotation | Role in the pattern | Allowed on | Specific attributes |
|---|---|---|---|
| `@DataAccessObjectPattern` | The pattern as a whole (see below) | classes, interfaces and enums | – |
| `@DataAccessObjectPattern.BusinessObject` | Client that needs the data and uses the DAO (in Spring, typically a `@Service`). | classes, interfaces and enums; fields; local variables; parameters | – |
| `@DataAccessObjectPattern.Dao` | Encapsulates the access to the data source (interface and/or implementation). | classes, interfaces and enums; fields; local variables; parameters | – |
| `@DataAccessObjectPattern.DataSource` | The data source implementation (database, file...). Attribute `dataSourceType` optionally tells which technology. | classes, interfaces and enums; fields; local variables; parameters | `dataSourceType` (`DataAccessObjectPattern.DataSourceType`) |
| `@DataAccessObjectPattern.ValueObject` | Data carrier exchanged between the DAO and its clients (in Core J2EE terminology, a *Transfer Object*; in JPA projects, the entity or a DTO). | classes, interfaces and enums; fields; local variables; parameters | – |

All the annotations also accept `participants` (`Class[]`) and `comment` (`String`); see [common attributes](../user-guide.md#common-attributes).

### When to use `@DataAccessObjectPattern` itself

Role annotations can also go on fields, parameters and local variables, e.g. a `@DataAccessObjectPattern.ValueObject` parameter.

### Specific attributes

- **`dataSourceType`** in `@DataAccessObjectPattern.DataSource` — `DataAccessObjectPattern.DataSourceType`, default `DataAccessObjectPattern.DataSourceType.UNDEFINED`. Optional technology of the data source: `HIBERNATE`, `SPRING`, `ORACLE`, `DB2`, `MYSQL`, `SQLSERVER`, `SYBASE`, `BERKELEY` or `UNDEFINED` (default). For technologies not listed (H2, PostgreSQL, MariaDB...) use `UNDEFINED` and say it in `comment`.

## Structure

Class diagram of the example below. The stereotype of each class («@Role») is the annotation it carries.

```mermaid
classDiagram
  direction LR
  class RatingService { <<@BusinessObject>> }
  class PlayerDao {
    <<@Dao>>
    +findByUsername(u) PlayerData
    +save(p)
  }
  class InMemoryPlayerDao { <<@Dao>> }
  class InMemoryPlayerTable { <<@DataSource>> }
  class PlayerData { <<@ValueObject>> }
  RatingService --> PlayerDao
  PlayerDao <|.. InMemoryPlayerDao
  InMemoryPlayerDao --> InMemoryPlayerTable
  PlayerDao ..> PlayerData
```

Original structure diagram (GoF notation):

![DaoStructure](../../../src/main/java/org/jpatterns/jee/doc-files/DaoStructure.gif)

## Example

A board-game example. It is part of the test suite of this repository, so it compiles and runs: [`DataAccessObjectExampleTest.java`](../../../src/test/java/org/jpatterns/examples/dao/DataAccessObjectExampleTest.java).

```java
package org.jpatterns.examples.dao;

import org.jpatterns.jee.DataAccessObjectPattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

@DataAccessObjectPattern.ValueObject(comment = "Data transferred between the DAO and its clients")
class PlayerData {
  final String username;
  final int elo;

  PlayerData(String username, int elo) {
    this.username = username;
    this.elo = elo;
  }
}

@DataAccessObjectPattern.DataSource(
    dataSourceType = DataAccessObjectPattern.DataSourceType.UNDEFINED,
    comment = "In-memory table; in a real project, the database")
class InMemoryPlayerTable {
  final Map<String, Integer> rows = new HashMap<String, Integer>();
}

@DataAccessObjectPattern.Dao(participants = {InMemoryPlayerTable.class, PlayerData.class})
interface PlayerDao {
  PlayerData findByUsername(String username);
  void save(PlayerData player);
}

@DataAccessObjectPattern.Dao(comment = "The only class that knows how the data is stored")
class InMemoryPlayerDao implements PlayerDao {
  private final InMemoryPlayerTable table;

  InMemoryPlayerDao(InMemoryPlayerTable table) { this.table = table; }

  public PlayerData findByUsername(String username) {
    Integer elo = table.rows.get(username);
    return elo == null ? null : new PlayerData(username, elo);
  }

  public void save(PlayerData player) { table.rows.put(player.username, player.elo); }
}

@DataAccessObjectPattern.BusinessObject(comment = "Business logic; uses the DAO, never the data source")
class RatingService {
  private final PlayerDao dao;

  RatingService(PlayerDao dao) { this.dao = dao; }

  void recordWin(String username) {
    PlayerData p = dao.findByUsername(username);
    dao.save(new PlayerData(username, p.elo + 15));
  }
}

public class DataAccessObjectExampleTest {
  @Test
  public void businessObjectsAccessDataOnlyThroughTheDao() {
    PlayerDao dao = new InMemoryPlayerDao(new InMemoryPlayerTable());
    dao.save(new PlayerData("ana", 1500));
    new RatingService(dao).recordWin("ana");
    assertEquals(1515, dao.findByUsername("ana").elo);
  }
}
```

## In Java and Spring

- Spring Data: every `JpaRepository`/`CrudRepository` interface of the DP1 project is a DAO; the entity is the value object and the `javax.sql.DataSource` configured by Spring Boot is the data source.
- Services (`@Service`) are the business objects: they must not access the database except through repositories.

## Common mistakes

- Business logic inside the DAO (or SQL inside the service).
- DAOs that leak technology-specific types (e.g. `ResultSet`) to their clients.
- `DataSourceType` has no constants for H2 or PostgreSQL: use `UNDEFINED` plus `comment`.

## Related patterns

None declared.

## See also

- Source code and Javadoc of the annotations: [`DataAccessObjectPattern.java`](../../../src/main/java/org/jpatterns/jee/DataAccessObjectPattern.java)
- Original JPatterns tests using this pattern: [`DataAccessObjectTest.java`](../../../src/test/java/org/jpatterns/jee/DataAccessObjectTest.java)
- [Quick reference](../quick-reference.md#dataaccessobjectpattern)

---

← Previous: [Business Delegate](business-delegate.md) · Next: [Model-View-Controller (MVC)](model-view-controller.md) →
