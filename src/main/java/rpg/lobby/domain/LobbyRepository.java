package rpg.lobby.domain;

import java.util.*;

public interface LobbyRepository {
    void add(Lobby lobby);
    Optional<Lobby> byId(String id);
    List<Lobby> all();
    void saveGame(Lobby.Game game);
    boolean inGame(String heroId);
}
