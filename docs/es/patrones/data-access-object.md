# Data Access Object (DAO, Objeto de acceso a datos)

**Español** · [English](../../en/patterns/data-access-object.md) · [Índice](../README.md) · [Guía de uso](../guia-de-uso.md) · [Referencia rápida](../referencia-rapida.md)

| | |
|---|---|
| **Categoría** | Empresarial (Java EE) |
| **Fuente** | Alur, Crupi y Malks, *Core J2EE Patterns*, 2.ª ed. (2003) |
| **Paquete** | `org.jpatterns.jee` |
| **Anotación del patrón** | `@DataAccessObjectPattern` |

## Intención

> Abstraer y encapsular todo el acceso a la fuente de datos; el DAO gestiona la conexión con la fuente para obtener y almacenar los datos.
>
> — Core J2EE Patterns, pág. 391 (traducción libre)

## En pocas palabras

Todo el acceso a una fuente de datos (base de datos, fichero, servicio externo) se encapsula en objetos DAO. Los objetos de negocio usan la interfaz del DAO e intercambian objetos de datos sencillos, sin saber cómo ni dónde se guardan los datos.

## Cuándo usarlo

- Quieres separar la lógica de negocio de la lógica de persistencia.
- La fuente de datos puede cambiar (fabricante de base de datos, fichero, servicio web) o hay que sustituirla en las pruebas.
- Varios objetos de negocio necesitan las mismas operaciones de acceso a datos.

## Anotaciones

| Anotación | Papel en el patrón | Se puede poner en | Atributos específicos |
|---|---|---|---|
| `@DataAccessObjectPattern` | El patrón en su conjunto (ver abajo) | clases, interfaces y enums | – |
| `@DataAccessObjectPattern.BusinessObject` | Cliente que necesita los datos y usa el DAO (en Spring, normalmente un `@Service`). | clases, interfaces y enums; atributos; variables locales; parámetros | – |
| `@DataAccessObjectPattern.Dao` | Encapsula el acceso a la fuente de datos (interfaz y/o implementación). | clases, interfaces y enums; atributos; variables locales; parámetros | – |
| `@DataAccessObjectPattern.DataSource` | La implementación de la fuente de datos (base de datos, fichero...). El atributo `dataSourceType` indica opcionalmente la tecnología. | clases, interfaces y enums; atributos; variables locales; parámetros | `dataSourceType` (`DataAccessObjectPattern.DataSourceType`) |
| `@DataAccessObjectPattern.ValueObject` | Objeto de datos que intercambian el DAO y sus clientes (en la terminología Core J2EE, un *Transfer Object*; en proyectos JPA, la entidad o un DTO). | clases, interfaces y enums; atributos; variables locales; parámetros | – |

Todas las anotaciones admiten además `participants` (`Class[]`) y `comment` (`String`); ver [atributos comunes](../guia-de-uso.md#atributos-comunes).

### Cuándo usar la propia `@DataAccessObjectPattern`

Las anotaciones de rol también pueden ir en atributos, parámetros y variables locales, p. ej. un parámetro `@DataAccessObjectPattern.ValueObject`.

### Atributos específicos

- **`dataSourceType`** en `@DataAccessObjectPattern.DataSource` — `DataAccessObjectPattern.DataSourceType`, por defecto `DataAccessObjectPattern.DataSourceType.UNDEFINED`. Tecnología opcional de la fuente de datos: `HIBERNATE`, `SPRING`, `ORACLE`, `DB2`, `MYSQL`, `SQLSERVER`, `SYBASE`, `BERKELEY` o `UNDEFINED` (por defecto). Para tecnologías que no aparecen (H2, PostgreSQL, MariaDB...) usa `UNDEFINED` e indícalo en `comment`.

## Estructura

Diagrama de clases del ejemplo de abajo. El estereotipo de cada clase («@Rol») es la anotación que lleva.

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

Diagrama de estructura original (notación del GoF):

![DaoStructure](../../../src/main/java/org/jpatterns/jee/doc-files/DaoStructure.gif)

## Ejemplo

Un ejemplo de juegos de mesa. Forma parte de los tests de este repositorio, así que compila y se ejecuta: [`DataAccessObjectExampleTest.java`](../../../src/test/java/org/jpatterns/examples/dao/DataAccessObjectExampleTest.java).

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

## En Java y en Spring

- Spring Data: cada interfaz `JpaRepository`/`CrudRepository` del proyecto de DP1 es un DAO; la entidad es el value object y el `javax.sql.DataSource` que configura Spring Boot es la fuente de datos.
- Los servicios (`@Service`) son los business objects: no deben acceder a la base de datos salvo a través de los repositorios.

## Errores frecuentes

- Lógica de negocio dentro del DAO (o SQL dentro del servicio).
- DAOs que filtran tipos propios de una tecnología (p. ej. `ResultSet`) a sus clientes.
- `DataSourceType` no tiene constantes para H2 ni PostgreSQL: usa `UNDEFINED` más `comment`.

## Patrones relacionados

No se declara ninguno.

## Ver también

- Código fuente y Javadoc (en inglés) de las anotaciones: [`DataAccessObjectPattern.java`](../../../src/main/java/org/jpatterns/jee/DataAccessObjectPattern.java)
- Tests originales de JPatterns que usan este patrón: [`DataAccessObjectTest.java`](../../../src/test/java/org/jpatterns/jee/DataAccessObjectTest.java)
- [Referencia rápida](../referencia-rapida.md#dataaccessobjectpattern)

---

← Anterior: [Business Delegate (Delegado de negocio)](business-delegate.md) · Siguiente: [Modelo-Vista-Controlador (MVC)](model-view-controller.md) →
