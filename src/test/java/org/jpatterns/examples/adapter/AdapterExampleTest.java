package org.jpatterns.examples.adapter;

import org.jpatterns.gof.AdapterPattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

// tag::example[]
// Target: the interface our application expects.
interface RankingProvider {
  int eloOf(String username);
}

// Third-party / legacy class with an incompatible interface.
@AdapterPattern.Adaptee(comment = "Legacy service: works with numeric ids and returns a String")
class LegacyRatingService {
  private final Map<Long, String> ratings = new HashMap<Long, String>();

  LegacyRatingService() { ratings.put(42L, "1850"); }

  String fetchRating(long playerId) { return ratings.get(playerId); }

  long idFor(String username) { return "ana".equals(username) ? 42L : -1L; }
}

// Object adapter: wraps (composes) an instance of the adaptee.
@AdapterPattern.Adapter(
    value = AdapterPattern.Variation.OBJECT,
    participants = {RankingProvider.class, LegacyRatingService.class})
class LegacyRatingAdapter implements RankingProvider {
  private final LegacyRatingService legacy;

  LegacyRatingAdapter(LegacyRatingService legacy) { this.legacy = legacy; }

  public int eloOf(String username) {
    return Integer.parseInt(legacy.fetchRating(legacy.idFor(username)));
  }
}

// Class adapter: inherits from the adaptee and implements the target.
@AdapterPattern.Adapter(AdapterPattern.Variation.CLASS)
class LegacyRatingClassAdapter extends LegacyRatingService implements RankingProvider {
  public int eloOf(String username) {
    return Integer.parseInt(fetchRating(idFor(username)));
  }
}
// end::example[]

public class AdapterExampleTest {
  @Test
  public void bothAdaptersExposeTheTargetInterface() {
    RankingProvider objectAdapter = new LegacyRatingAdapter(new LegacyRatingService());
    RankingProvider classAdapter = new LegacyRatingClassAdapter();
    assertEquals(1850, objectAdapter.eloOf("ana"));
    assertEquals(1850, classAdapter.eloOf("ana"));
  }
}
