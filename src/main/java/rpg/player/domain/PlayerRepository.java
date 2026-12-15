package rpg.player.domain;

import java.util.Optional;

public interface PlayerRepository {
    Optional<Player> byEmail(String email);
    Optional<Player> byId(String id);
    void add(Player player);
}
