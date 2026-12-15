package org.jpatterns.examples.mediator;

import org.jpatterns.gof.MediatorPattern;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

// tag::example[]
@MediatorPattern.Mediator
interface Lobby {
  void join(LobbyMember member);
  void broadcast(LobbyMember from, String message);
}

@MediatorPattern.Colleague(comment = "Members only know the lobby, never each other")
abstract class LobbyMember {
  protected final Lobby lobby;
  final String name;
  final List<String> inbox = new ArrayList<String>();

  LobbyMember(Lobby lobby, String name) {
    this.lobby = lobby;
    this.name = name;
    lobby.join(this);
  }

  void say(String message) { lobby.broadcast(this, message); }

  abstract void receive(String from, String message);
}

@MediatorPattern.ConcreteColleague
class Player extends LobbyMember {
  Player(Lobby lobby, String name) { super(lobby, name); }
  void receive(String from, String message) { inbox.add(from + ": " + message); }
}

@MediatorPattern.ConcreteColleague
class Spectator extends LobbyMember {
  Spectator(Lobby lobby, String name) { super(lobby, name); }
  void receive(String from, String message) { inbox.add("(watching) " + from + ": " + message); }
}

@MediatorPattern.ConcreteMediator(
    participants = {Player.class, Spectator.class},
    comment = "Encapsulates the interaction rules: spectators cannot talk to players")
class GameLobby implements Lobby {
  private final List<LobbyMember> members = new ArrayList<LobbyMember>();

  public void join(LobbyMember member) { members.add(member); }

  public void broadcast(LobbyMember from, String message) {
    for (LobbyMember m : members) {
      boolean allowed = !(from instanceof Spectator) || m instanceof Spectator;
      if (m != from && allowed) {
        m.receive(from.name, message);
      }
    }
  }
}
// end::example[]

public class MediatorExampleTest {
  @Test
  public void theMediatorDecidesWhoReceivesEachMessage() {
    Lobby lobby = new GameLobby();
    Player ana = new Player(lobby, "ana");
    Player luis = new Player(lobby, "luis");
    Spectator eva = new Spectator(lobby, "eva");
    ana.say("ready?");
    eva.say("go ana!");
    assertEquals("ana: ready?", luis.inbox.get(0));
    assertEquals(1, luis.inbox.size());
    assertTrue(eva.inbox.contains("(watching) ana: ready?"));
  }
}
