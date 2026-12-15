package rpg.lobby.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import rpg.shared.Failure;
import static rpg.shared.Failure.Code.*;

class LobbyTest {
    private final Lobby lobby = new Lobby("a", "Aria");

    @Test
    void fifthPlayerIsRefused() {
        lobby.join("b", "Bram");
        lobby.join("c", "Cora");
        lobby.join("d", "Dana");

        var failure = assertThrows(Failure.class, () -> lobby.join("e", "Enzo"));

        assertEquals(LOBBY_FULL, failure.code);
        assertEquals(4, lobby.members().size());
    }

    @Test
    void earliestRemainingPlayerBecomesHost() {
        lobby.join("b", "Bram");
        lobby.join("c", "Cora");
        lobby.select("b", new Lobby.Choice("h", "Thorin"));

        lobby.leave("a");

        // b devient l'hote apres le depart de a
        assertEquals("b", lobby.hostId());
        assertEquals(2, lobby.availableSeats());
    }

    @Test
    void lastDepartureClosesLobby() {
        lobby.leave("a");

        assertEquals(Lobby.State.CLOSED, lobby.state());
        assertThrows(Failure.class, () -> lobby.join("b", "Bram"));
    }

    @Test
    void secondSelectionReplacesFirst() {
        lobby.select("a", new Lobby.Choice("h1", "Thorin"));

        lobby.select("a", new Lobby.Choice("h2", "Éowyn"));

        assertEquals("h2", lobby.start("a").heroes().getFirst().id());
    }

    @Test
    void missingSelectionKeepsLobbyOpen() {
        lobby.join("b", "Bram");
        lobby.select("a", new Lobby.Choice("h1", "Thorin"));

        var failure = assertThrows(Failure.class, () -> lobby.start("a"));

        assertEquals(PLAYERS_NOT_READY, failure.code);
        assertEquals(Lobby.State.OPEN, lobby.state());
    }

    @Test
    void startedLobbyIsLocked() {
        var hero = new Lobby.Choice("h1", "Thorin");
        lobby.select("a", hero);
        lobby.start("a");

        assertEquals(GAME_ALREADY_STARTED, assertThrows(Failure.class, () -> lobby.leave("a")).code);
        assertEquals(GAME_ALREADY_STARTED, assertThrows(Failure.class, () -> lobby.join("b", "Bram")).code);
        assertEquals(GAME_ALREADY_STARTED, assertThrows(Failure.class, () -> lobby.select("a", hero)).code);
        assertEquals(GAME_ALREADY_STARTED, assertThrows(Failure.class, () -> lobby.start("a")).code);
    }
}
