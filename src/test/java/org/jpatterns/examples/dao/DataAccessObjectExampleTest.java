package org.jpatterns.examples.dao;

import org.jpatterns.jee.DataAccessObjectPattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

// tag::example[]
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
// end::example[]

public class DataAccessObjectExampleTest {
  @Test
  public void businessObjectsAccessDataOnlyThroughTheDao() {
    PlayerDao dao = new InMemoryPlayerDao(new InMemoryPlayerTable());
    dao.save(new PlayerData("ana", 1500));
    new RatingService(dao).recordWin("ana");
    assertEquals(1515, dao.findByUsername("ana").elo);
  }
}
