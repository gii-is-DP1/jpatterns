package org.jpatterns.jee;

import org.jpatterns.core.*;

import java.lang.annotation.*;

/**
 * <b>Intent [Core J2EE Patterns, pg 391]:</b> Abstract and encapsulate all access to the data
 * source. The DAO manages the connection with the data source to obtain and store data
 * <p>
 * All access to a data source (database, file, external service) is encapsulated in DAO objects.
 * Business objects use the DAO interface and exchange simple data objects, without knowing how or
 * where data is stored.
 * <ul>
 * <li><b>Category:</b> Enterprise (Java EE)</li>
 * <li><b>Source:</b> Alur, Crupi &amp; Malks, <em>Core J2EE Patterns</em>, 2nd ed. (2003)</li>
 * <li><b>This annotation can be placed on:</b> classes, interfaces and enums</li>
 * </ul>
 * <h2>Applicability</h2>
 * <ul>
 * <li>You want to separate business logic from persistence logic.</li>
 * <li>The data source may change (database vendor, file, web service) or must be replaced in
 * tests.</li>
 * <li>Several business objects need the same data access operations.</li>
 * </ul>
 * <h2>Participants (role annotations)</h2>
 * <ul>
 * <li>{@link BusinessObject} (on classes, interfaces and enums, fields, local variables,
 * parameters): Client that needs the data and uses the DAO (in Spring, typically a
 * <code>&#64;Service</code>).</li>
 * <li>{@link Dao} (on classes, interfaces and enums, fields, local variables, parameters):
 * Encapsulates the access to the data source (interface and/or implementation).</li>
 * <li>{@link DataSource} (on classes, interfaces and enums, fields, local variables, parameters):
 * The data source implementation (database, file...). Attribute <code>dataSourceType</code>
 * optionally tells which technology.</li>
 * <li>{@link ValueObject} (on classes, interfaces and enums, fields, local variables, parameters):
 * Data carrier exchanged between the DAO and its clients (in Core J2EE terminology, a <em>Transfer
 * Object</em>; in JPA projects, the entity or a DTO).</li>
 * </ul>
 * <h2>How to annotate</h2>
 * <p>Put the nested annotation of each role on the class, interface, method or field that plays
 * it, for example <code>&#64;DataAccessObjectPattern.BusinessObject</code>. Always use the
 * qualified form <code>Pattern.Role</code>: many role names (<code>Client</code>,
 * <code>Context</code>, <code>Component</code>...) exist in several patterns. These annotations
 * are not inherited, so annotate every concrete class explicitly. Every annotation has the
 * optional attributes <code>participants</code> and <code>comment</code>.
 * <p>Role annotations can also go on fields, parameters and local variables, e.g. a
 * <code>&#64;DataAccessObjectPattern.ValueObject</code> parameter.
 * <h2>Example</h2>
 * <pre>
 * &#64;DataAccessObjectPattern.ValueObject(comment = "Data transferred between the DAO and its clients")
 * class PlayerData {
 *   final String username;
 *   final int elo;
 *
 *   PlayerData(String username, int elo) {
 *     this.username = username;
 *     this.elo = elo;
 *   }
 * }
 *
 * &#64;DataAccessObjectPattern.DataSource(
 *     dataSourceType = DataAccessObjectPattern.DataSourceType.UNDEFINED,
 *     comment = "In-memory table; in a real project, the database")
 * class InMemoryPlayerTable {
 *   final Map&lt;String, Integer&gt; rows = new HashMap&lt;String, Integer&gt;();
 * }
 *
 * &#64;DataAccessObjectPattern.Dao(participants = {InMemoryPlayerTable.class, PlayerData.class})
 * interface PlayerDao {
 *   PlayerData findByUsername(String username);
 *   void save(PlayerData player);
 * }
 *
 * &#64;DataAccessObjectPattern.Dao(comment = "The only class that knows how the data is stored")
 * class InMemoryPlayerDao implements PlayerDao {
 *   private final InMemoryPlayerTable table;
 *
 *   InMemoryPlayerDao(InMemoryPlayerTable table) { this.table = table; }
 *
 *   public PlayerData findByUsername(String username) {
 *     Integer elo = table.rows.get(username);
 *     return elo == null ? null : new PlayerData(username, elo);
 *   }
 *
 *   public void save(PlayerData player) { table.rows.put(player.username, player.elo); }
 * }
 *
 * &#64;DataAccessObjectPattern.BusinessObject(comment = "Business logic; uses the DAO, never the data source")
 * class RatingService {
 *   private final PlayerDao dao;
 *
 *   RatingService(PlayerDao dao) { this.dao = dao; }
 *
 *   void recordWin(String username) {
 *     PlayerData p = dao.findByUsername(username);
 *     dao.save(new PlayerData(username, p.elo + 15));
 *   }
 * }
 * </pre>
 * <p>Complete, runnable example: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/src/test/java/org/jpatterns/examples/dao/DataAccessObjectExampleTest.java">DataAccessObjectExampleTest.java</a>.
 * <h2>Structure</h2>
 * <p><img src="doc-files/DaoStructure.gif" alt="Structure of the Data Access Object (DAO) pattern
 * (DaoStructure)"></p>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/data-access-object.md">English</a>
 * | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/patrones/data-access-object.md">Espa&ntilde;ol</a>
 *
 * @author Marco Tedone
 * @since 2010-08-19
 * @see <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/patterns/data-access-object.md">Data
 * Access Object (DAO) user guide</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@DesignPattern(source = Source.CoreJ2EE,
    type = Type.ENTERPRISE)
public @interface DataAccessObjectPattern {
  /**
   * Other classes that take part in the same instance of the pattern. It is documentation: the
   * compiler does not check that they really play a role. Default: none.
   * @return the other classes that take part in the pattern
   */
  Class[] participants() default {};

  /**
   * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
   * @return the explanatory comment
   */
  String comment() default "";

  /**
   * <b>BusinessObject</b> role of the {@link DataAccessObjectPattern Data Access Object (DAO)}
   * pattern: Client that needs the data and uses the DAO (in Spring, typically a
   * <code>&#64;Service</code>).
   * <p>Can be placed on: classes, interfaces and enums, fields, local variables, parameters.
   * <p>Example:
   * <pre>
   * &#64;DataAccessObjectPattern.BusinessObject(comment = "Business logic; uses the DAO, never the data source")
   * class RatingService { ... }
   * </pre>
   * @see DataAccessObjectPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target({ElementType.TYPE, ElementType.FIELD,
      ElementType.LOCAL_VARIABLE, ElementType.PARAMETER})
  @Documented
  public @interface BusinessObject {
    /**
     * Other classes that take part in the same instance of the pattern. It is documentation: the
     * compiler does not check that they really play a role. Default: none.
     * @return the other classes that take part in the pattern
     */
    Class[] participants() default {};

    /**
     * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
     * @return the explanatory comment
     */
    String comment() default "";
  }

  /**
   * <b>Dao</b> role of the {@link DataAccessObjectPattern Data Access Object (DAO)} pattern:
   * Encapsulates the access to the data source (interface and/or implementation).
   * <p>Can be placed on: classes, interfaces and enums, fields, local variables, parameters.
   * <p>Example:
   * <pre>
   * &#64;DataAccessObjectPattern.Dao(participants = {InMemoryPlayerTable.class, PlayerData.class})
   * interface PlayerDao { ... }
   * </pre>
   * @see DataAccessObjectPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target({ElementType.TYPE, ElementType.FIELD,
      ElementType.LOCAL_VARIABLE, ElementType.PARAMETER})
  @Documented
  public @interface Dao {
    /**
     * Other classes that take part in the same instance of the pattern. It is documentation: the
     * compiler does not check that they really play a role. Default: none.
     * @return the other classes that take part in the pattern
     */
    Class[] participants() default {};

    /**
     * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
     * @return the explanatory comment
     */
    String comment() default "";
  }

  /**
   * <b>DataSource</b> role of the {@link DataAccessObjectPattern Data Access Object (DAO)}
   * pattern: The data source implementation (database, file...). Attribute
   * <code>dataSourceType</code> optionally tells which technology.
   * <p>Can be placed on: classes, interfaces and enums, fields, local variables, parameters.
   * <p>Example:
   * <pre>
   * &#64;DataAccessObjectPattern.DataSource(
   *     dataSourceType = DataAccessObjectPattern.DataSourceType.UNDEFINED,
   *     comment = "In-memory table; in a real project, the database")
   * class InMemoryPlayerTable { ... }
   * </pre>
   * @see DataAccessObjectPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target({ElementType.TYPE, ElementType.FIELD,
      ElementType.LOCAL_VARIABLE, ElementType.PARAMETER})
  @Documented
  public @interface DataSource {
    /**
     * Other classes that take part in the same instance of the pattern. It is documentation: the
     * compiler does not check that they really play a role. Default: none.
     * @return the other classes that take part in the pattern
     */
    Class[] participants() default {};

    /**
     * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
     * @return the explanatory comment
     */
    String comment() default "";

    /**
     * Optional technology of the data source: <code>HIBERNATE</code>, <code>SPRING</code>,
     * <code>ORACLE</code>, <code>DB2</code>, <code>MYSQL</code>, <code>SQLSERVER</code>,
     * <code>SYBASE</code>, <code>BERKELEY</code> or <code>UNDEFINED</code> (default). For
     * technologies not listed (H2, PostgreSQL, MariaDB...) use <code>UNDEFINED</code> and say it
     * in <code>comment</code>.
     * @return the technology of the data source
     */
    DataSourceType dataSourceType() default DataSourceType.UNDEFINED;
  }

  /**
   * <b>ValueObject</b> role of the {@link DataAccessObjectPattern Data Access Object (DAO)}
   * pattern: Data carrier exchanged between the DAO and its clients (in Core J2EE terminology, a
   * <em>Transfer Object</em>; in JPA projects, the entity or a DTO).
   * <p>Can be placed on: classes, interfaces and enums, fields, local variables, parameters.
   * <p>Example:
   * <pre>
   * &#64;DataAccessObjectPattern.ValueObject(comment = "Data transferred between the DAO and its clients")
   * class PlayerData { ... }
   * </pre>
   * @see DataAccessObjectPattern
   */
  @Retention(RetentionPolicy.RUNTIME)
  @Target({ElementType.TYPE, ElementType.FIELD,
      ElementType.LOCAL_VARIABLE, ElementType.PARAMETER})
  @Documented
  public @interface ValueObject {
    /**
     * Other classes that take part in the same instance of the pattern. It is documentation: the
     * compiler does not check that they really play a role. Default: none.
     * @return the other classes that take part in the pattern
     */
    Class[] participants() default {};

    /**
     * Free text explaining how or why the pattern (or role) is applied here. Default: empty.
     * @return the explanatory comment
     */
    String comment() default "";
  }

  /**
   * Optional technology of a data source. For technologies not listed (H2, PostgreSQL, MariaDB...)
   * use {@link #UNDEFINED} and explain it in the <code>comment</code>.
   */
  public enum DataSourceType {
    /**
     * Hibernate.
     */
    HIBERNATE,
    /**
     * Spring (e.g. a Spring-managed <code>DataSource</code>).
     */
    SPRING,
    /**
     * Oracle Database.
     */
    ORACLE,
    /**
     * IBM Db2.
     */
    DB2,
    /**
     * MySQL.
     */
    MYSQL,
    /**
     * Microsoft SQL Server.
     */
    SQLSERVER,
    /**
     * Sybase.
     */
    SYBASE,
    /**
     * Berkeley DB.
     */
    BERKELEY,
    /**
     * Not specified. This is the default.
     */
    UNDEFINED
  }

}
