package rpg.player.application;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import rpg.player.domain.*;
import rpg.shared.Failure;
import static rpg.shared.Failure.Code.*;

public class PlayerService {
    private final PlayerRepository players;
    private final PasswordHasher hasher;
    private final ConcurrentHashMap<String, String> sessions = new ConcurrentHashMap<>();

    public record Profile(String id, String pseudonym, String email) {
        private Profile(Player player) {
            this(player.id(), player.pseudonym(), player.email());
        }
    }
    public record Session(String playerId, String token) {}

    public PlayerService(PlayerRepository players, PasswordHasher hasher) {
        this.players = players;
        this.hasher = hasher;
    }

    public Profile register(String pseudonym, String email, String password) {
        if (password.codePointCount(0, password.length()) < 8) {
            throw new Failure(PASSWORD_TOO_SHORT, "Le mot de passe doit contenir au moins 8 caractères.");
        }
        Player player = new Player("p-" + UUID.randomUUID(), pseudonym, email, hasher.hash(password));
        players.add(player);
        return new Profile(player);
    }

    public Session login(String email, String password) {
        var player = players.byEmail(email);
        // meme erreur si le courriel ou le mot de passe est incorrect
        if (player.isEmpty() || !hasher.verify(password, player.get().passwordHash())) {
            throw new Failure(INVALID_CREDENTIALS, "Courriel ou mot de passe incorrect.");
        }
        String token = UUID.randomUUID().toString();
        String id = player.get().id();
        // retrouver le joueur avec son token apres
        sessions.put(token, id);
        return new Session(id, token);
    }

    public String authenticatedId(String token) {
        String id = sessions.get(token);
        if (id == null) {
            throw new Failure(NOT_AUTHENTICATED, "Jeton absent ou invalide.");
        }
        return id;
    }

    public Profile profile(String actor, String id) {
        Player player = players.byId(id)
                .orElseThrow(() -> new Failure(PLAYER_NOT_FOUND, "Joueur introuvable."));
        // pas laisser le joueur voir le profil de quelqu'un d'autre
        Failure.checkOwner(id, actor);
        return new Profile(player);
    }
}
