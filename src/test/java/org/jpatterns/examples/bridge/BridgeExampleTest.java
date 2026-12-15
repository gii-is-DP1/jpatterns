package org.jpatterns.examples.bridge;

import org.jpatterns.gof.BridgePattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

// tag::example[]
@BridgePattern.Implementor(comment = "HOW a message is delivered")
interface MessageChannel {
  void deliver(String to, String text);
}

@BridgePattern.ConcreteImplementor
class EmailChannel implements MessageChannel {
  final List<String> sent = new ArrayList<String>();
  public void deliver(String to, String text) { sent.add("mail:" + to + ":" + text); }
}

@BridgePattern.ConcreteImplementor
class InAppChannel implements MessageChannel {
  final List<String> sent = new ArrayList<String>();
  public void deliver(String to, String text) { sent.add("app:" + to + ":" + text); }
}

@BridgePattern.Abstraction(
    participants = MessageChannel.class,
    comment = "WHAT is notified; holds the bridge to the implementor")
abstract class Notification {
  protected final MessageChannel channel; // the "bridge"

  protected Notification(MessageChannel channel) { this.channel = channel; }

  abstract void send(String player);
}

@BridgePattern.RefinedAbstraction
class YourTurnNotification extends Notification {
  YourTurnNotification(MessageChannel channel) { super(channel); }
  void send(String player) { channel.deliver(player, "It is your turn"); }
}

@BridgePattern.RefinedAbstraction
class AchievementNotification extends Notification {
  private final String achievement;

  AchievementNotification(MessageChannel channel, String achievement) {
    super(channel);
    this.achievement = achievement;
  }

  void send(String player) { channel.deliver(player, "Unlocked: " + achievement); }
}
// end::example[]

public class BridgeExampleTest {
  @Test
  public void abstractionsAndImplementorsVaryIndependently() {
    EmailChannel email = new EmailChannel();
    InAppChannel app = new InAppChannel();
    new YourTurnNotification(app).send("ana");
    new AchievementNotification(email, "First win").send("luis");
    assertEquals("app:ana:It is your turn", app.sent.get(0));
    assertEquals("mail:luis:Unlocked: First win", email.sent.get(0));
  }
}
