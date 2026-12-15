package rpg.lobby.infrastructure;

import java.util.*;
import rpg.lobby.domain.*;

public class InMemoryLobbyRepository implements LobbyRepository {
    private final Map<String, Lobby> lobbies = new LinkedHashMap<>();
    private final Map<String, Lobby.Game> games = new HashMap<>();

    public void add(Lobby lobby) {
        lobbies.put(lobby.id(), lobby);
    }

    public Optional<Lobby> byId(String id) {
        return Optional.ofNullable(lobbies.get(id));
    }

    public List<Lobby> all() {
        return List.copyOf(lobbies.values());
    }

    public void saveGame(Lobby.Game game) {
        games.put(game.id(), game);
    }

    public boolean inGame(String heroId) {
        for (Lobby.Game game : games.values()) {
            for (Lobby.Participant hero : game.heroes()) {
                if (hero.id().equals(heroId)) {
                    return true;
                }
            }
        }
        return false;
    }
}
