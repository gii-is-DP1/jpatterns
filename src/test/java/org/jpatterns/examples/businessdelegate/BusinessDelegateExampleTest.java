package org.jpatterns.examples.businessdelegate;

import org.jpatterns.jee.BusinessDelegatePattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

// tag::example[]
@BusinessDelegatePattern.BusinessService(comment = "Remote service: may fail with technical exceptions")
interface RemoteRankingService {
  int position(String player) throws java.io.IOException;
}

// Exception of the presentation tier, free of technical details.
class RankingUnavailableException extends RuntimeException {
  RankingUnavailableException(Throwable cause) { super("Ranking temporarily unavailable", cause); }
}

@BusinessDelegatePattern.BusinessDelegate(
    participants = RemoteRankingService.class,
    comment = "Hides lookup, retries and technical exceptions from the UI")
class RankingDelegate {
  private final RemoteRankingService service;

  RankingDelegate(RemoteRankingService service) { this.service = service; }

  int position(String player) {
    for (int attempt = 1; ; attempt++) {
      try {
        return service.position(player);
      } catch (java.io.IOException e) {
        if (attempt == 3) {
          throw new RankingUnavailableException(e);
        }
      }
    }
  }
}
// end::example[]

public class BusinessDelegateExampleTest {
  @Test
  public void theDelegateRetriesAndTranslatesErrors() {
    final int[] calls = {0};
    RankingDelegate delegate = new RankingDelegate(new RemoteRankingService() {
      public int position(String player) throws java.io.IOException {
        if (++calls[0] < 3) {
          throw new java.io.IOException("timeout");
        }
        return 7;
      }
    });
    assertEquals(7, delegate.position("ana"));
    assertEquals(3, calls[0]);
  }
}
