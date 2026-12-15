package org.jpatterns.examples.proxy;

import org.jpatterns.gof.ProxyPattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

// tag::example[]
@ProxyPattern.Subject
interface StatisticsService {
  String statsOf(String player);
}

@ProxyPattern.RealSubject(comment = "Expensive: aggregates every finished match")
class DatabaseStatisticsService implements StatisticsService {
  int calls;

  public String statsOf(String player) {
    calls++;
    return player + ": 12 wins";
  }
}

@ProxyPattern.Proxy(
    type = ProxyPattern.Type.VIRTUAL,
    variation = ProxyPattern.Variation.STATIC_MANUAL,
    participants = DatabaseStatisticsService.class,
    comment = "Creates the real service lazily and caches the last answer")
class CachingStatisticsProxy implements StatisticsService {
  private DatabaseStatisticsService real; // created on first use
  private String lastPlayer;
  private String lastAnswer;

  public String statsOf(String player) {
    if (player.equals(lastPlayer)) {
      return lastAnswer;
    }
    if (real == null) {
      real = new DatabaseStatisticsService();
    }
    lastPlayer = player;
    lastAnswer = real.statsOf(player);
    return lastAnswer;
  }

  int realCalls() { return real == null ? 0 : real.calls; }
}

@ProxyPattern.Proxy(type = ProxyPattern.Type.PROTECTION)
class AdminOnlyStatisticsProxy implements StatisticsService {
  private final StatisticsService target;
  private final boolean admin;

  AdminOnlyStatisticsProxy(StatisticsService target, boolean admin) {
    this.target = target;
    this.admin = admin;
  }

  public String statsOf(String player) {
    if (!admin) {
      throw new SecurityException("Only admins can see statistics");
    }
    return target.statsOf(player);
  }
}

@ProxyPattern.Client
class ProfilePage {
  // Role annotations of Proxy can also mark fields and local variables.
  @ProxyPattern.Client(comment = "Does not know whether it talks to a proxy")
  private final StatisticsService stats;

  ProfilePage(StatisticsService stats) { this.stats = stats; }

  String show(String player) { return stats.statsOf(player); }
}
// end::example[]

public class ProxyExampleTest {
  @Test
  public void proxyControlsAccessToTheRealSubject() {
    CachingStatisticsProxy proxy = new CachingStatisticsProxy();
    ProfilePage page = new ProfilePage(proxy);
    assertEquals(0, proxy.realCalls());
    page.show("ana");
    page.show("ana");
    assertEquals(1, proxy.realCalls());
  }

  @Test(expected = SecurityException.class)
  public void protectionProxyRejectsNonAdmins() {
    new AdminOnlyStatisticsProxy(new DatabaseStatisticsService(), false).statsOf("ana");
  }
}
