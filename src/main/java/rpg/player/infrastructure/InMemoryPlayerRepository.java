package rpg.player.infrastructure;

import java.util.*;
import rpg.player.domain.*;
import rpg.shared.Failure;
import static rpg.shared.Failure.Code.*;

public class InMemoryPlayerRepository implements PlayerRepository {
    private final Map<String, Player> players = new HashMap<>();

    public Optional<Player> byEmail(String email) {
        for (Player player : players.values()) {
            if (player.email().equalsIgnoreCase(email)) {
                return Optional.of(player);
            }
        }
        return Optional.empty();
    }

    public Optional<Player> byId(String id) {
        return Optional.ofNullable(players.get(id));
    }

    public void add(Player player) {
        for (Player existing : players.values()) {
            // Aria et aria comptent comme le meme pseudo
            if (existing.pseudonym().equalsIgnoreCase(player.pseudonym())) {
                throw new Failure(PSEUDONYM_TAKEN, "Pseudonyme déjà utilisé.");
            }
        }
        if (byEmail(player.email()).isPresent()) {
            throw new Failure(EMAIL_TAKEN, "Courriel déjà utilisé.");
        }
        players.put(player.id(), player);
    }
}
