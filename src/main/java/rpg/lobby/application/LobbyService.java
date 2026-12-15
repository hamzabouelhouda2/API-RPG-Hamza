package rpg.lobby.application;

import java.util.List;
import java.util.ArrayList;
import rpg.lobby.domain.*;
import rpg.shared.Failure;
import static rpg.shared.Failure.Code.*;

public class LobbyService {
    private final LobbyRepository lobbies;
    private final HeroGateway heroes;

    public record Summary(String id, String hostId, int playerCount, int maxPlayers) {}
    public record Detail(String id, Lobby.State state, String hostId, List<Lobby.Member> players,
                         int availableSeats) {
        Detail(Lobby lobby) {
            this(lobby.id(), lobby.state(), lobby.hostId(), lobby.members(), lobby.availableSeats());
        }
    }

    public LobbyService(LobbyRepository lobbies, HeroGateway heroes) {
        this.lobbies = lobbies;
        this.heroes = heroes;
    }

    private Lobby find(String id) {
        return lobbies.byId(id).orElseThrow(() -> new Failure(LOBBY_NOT_FOUND, "Lobby introuvable."));
    }

    private void checkOtherLobbies(String actor, String targetId) {
        for (Lobby lobby : lobbies.all()) {
            // verifier si le joueur est deja dans un autre lobby ouvert
            if (lobby.state() == Lobby.State.OPEN && !lobby.id().equals(targetId) && lobby.contains(actor)) {
                throw new Failure(ALREADY_IN_LOBBY, "Déjà membre d’un autre lobby ouvert.");
            }
        }
    }

    public Detail create(String actor, String pseudonym) {
        checkOtherLobbies(actor, null);
        Lobby lobby = new Lobby(actor, pseudonym);
        lobbies.add(lobby);
        return new Detail(lobby);
    }

    public List<Summary> list() {
        // afficher juste les lobbys qu'on peut encore rejoindre
        List<Summary> available = new ArrayList<>();
        for (Lobby lobby : lobbies.all()) {
            if (lobby.state() == Lobby.State.OPEN && lobby.availableSeats() > 0) {
                available.add(new Summary(lobby.id(), lobby.hostId(), lobby.members().size(), Lobby.MAX_PLAYERS));
            }
        }
        return available;
    }

    public Detail detail(String id) {
        return new Detail(find(id));
    }

    public Detail join(String id, String actor, String pseudonym) {
        Lobby lobby = find(id);
        checkOtherLobbies(actor, id);
        lobby.join(actor, pseudonym);
        return new Detail(lobby);
    }

    public void leave(String id, String actor, String playerId) {
        Failure.checkOwner(playerId, actor);
        find(id).leave(actor);
    }

    public Detail select(String id, String actor, String playerId, String heroId) {
        Failure.checkOwner(playerId, actor);
        Lobby lobby = find(id);
        lobby.member(actor);
        var choice = heroes.ownedHero(actor, heroId);
        // pas prendre le meme hero pour deux parties en meme temps
        if (lobbies.inGame(heroId)) {
            throw new Failure(HERO_IN_GAME, "Ce héros participe déjà à une partie.");
        }
        lobby.select(actor, choice);
        return new Detail(lobby);
    }

    public Lobby.Game start(String id, String actor) {
        Lobby.Game game = find(id).start(actor);
        lobbies.saveGame(game);
        return game;
    }
}
