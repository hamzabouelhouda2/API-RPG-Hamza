package rpg.lobby.application;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import rpg.lobby.domain.Lobby;
import rpg.lobby.infrastructure.InMemoryLobbyRepository;
import rpg.shared.Failure;

class LobbyServiceTest {
    private final LobbyService service = new LobbyService(new InMemoryLobbyRepository(),
            (playerId, heroId) -> new Lobby.Choice(heroId, "Thorin"));

    @Test
    void fullLobbyDisappearsUntilASeatOpens() {
        String id = service.create("a", "Aria").id();
        service.join(id, "b", "Bram");
        service.join(id, "c", "Cora");
        service.join(id, "d", "Dana");
        assertTrue(service.list().isEmpty());

        service.leave(id, "c", "c");

        assertEquals(3, service.list().getFirst().playerCount());
    }

    @Test
    void cannotJoinSecondOpenLobby() {
        service.create("a", "Aria");
        String other = service.create("b", "Bram").id();

        var error = assertThrows(Failure.class, () -> service.join(other, "a", "Aria"));

        assertEquals(Failure.Code.ALREADY_IN_LOBBY, error.code);
    }

    @Test
    void leavingRemovesTheSelection() {
        String id = service.create("a", "Aria").id();
        service.join(id, "b", "Bram");
        service.select(id, "b", "b", "h1");

        service.leave(id, "b", "b");
        var lobby = service.join(id, "b", "Bram");

        assertNull(lobby.players().getLast().hero());
    }
}
