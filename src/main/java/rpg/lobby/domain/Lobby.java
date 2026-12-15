package rpg.lobby.domain;

import java.util.*;
import rpg.shared.Failure;
import static rpg.shared.Failure.Code.*;

public class Lobby {
    public static final int MAX_PLAYERS = 4;
    public enum State { OPEN, STARTED, CLOSED }
    public record Choice(String id, String name) {}
    public record Member(String playerId, String pseudonym, Choice hero) {}
    public record Participant(String id, String name, String playerId) {}
    public record Game(String id, String lobbyId, List<Participant> heroes) {}

    private final String id = "l-" + UUID.randomUUID();
    private final List<Member> members = new ArrayList<>();
    private State state = State.OPEN;

    public Lobby(String hostId, String pseudonym) {
        join(hostId, pseudonym);
    }

    public String id() { return id; }
    public State state() { return state; }
    public List<Member> members() { return List.copyOf(members); }
    public int availableSeats() { return MAX_PLAYERS - members.size(); }

    public String hostId() {
        // si l'hote quitte le prochain dans la liste prend sa place
        return members.isEmpty() ? null : members.getFirst().playerId();
    }

    public boolean contains(String playerId) {
        for (Member member : members) {
            if (member.playerId().equals(playerId)) {
                return true;
            }
        }
        return false;
    }

    private void requireOpen() {
        if (state == State.STARTED) {
            throw new Failure(GAME_ALREADY_STARTED, "La partie a déjà commencé.");
        }
        if (state == State.CLOSED) {
            throw new Failure(LOBBY_NOT_FOUND, "Ce lobby est fermé.");
        }
    }

    public void join(String playerId, String pseudonym) {
        requireOpen();
        // pas laisser le joueur rejoindre deux fois
        if (contains(playerId)) {
            throw new Failure(ALREADY_MEMBER, "Déjà membre de ce lobby.");
        }
        if (availableSeats() == 0) {
            throw new Failure(LOBBY_FULL, "Le lobby est plein.");
        }
        members.add(new Member(playerId, pseudonym, null));
    }

    public Member member(String id) {
        requireOpen();
        for (Member member : members) {
            if (member.playerId().equals(id)) {
                return member;
            }
        }
        throw new Failure(PLAYER_NOT_IN_LOBBY, "Joueur absent du lobby.");
    }

    public void leave(String playerId) {
        members.remove(member(playerId));
        if (members.isEmpty()) {
            state = State.CLOSED;
        }
    }

    public void select(String playerId, Choice hero) {
        Member current = member(playerId);
        // changer le hero sans deplacer le joueur dans la liste
        members.set(members.indexOf(current), new Member(playerId, current.pseudonym(), hero));
    }

    public Game start(String actor) {
        requireOpen();
        if (!hostId().equals(actor)) {
            throw new Failure(NOT_HOST, "Seul l’hôte peut lancer la partie.");
        }
        List<Participant> group = new ArrayList<>();
        for (Member member : members) {
            Choice hero = member.hero();
            // tout le monde doit avoir choisi son hero avant de commencer
            if (hero == null) {
                throw new Failure(PLAYERS_NOT_READY, "Chaque membre doit choisir un héros.");
            }
            group.add(new Participant(hero.id(), hero.name(), member.playerId()));
        }
        state = State.STARTED;
        return new Game("g-" + UUID.randomUUID(), id, List.copyOf(group));
    }
}
