package rpg.shared;

public class Failure extends RuntimeException {
    public enum Code {
        INVALID_REQUEST, INVALID_CREDENTIALS, NOT_AUTHENTICATED, FORBIDDEN, NOT_HOST,
        PLAYER_NOT_FOUND, HERO_NOT_FOUND, LOBBY_NOT_FOUND, PLAYER_NOT_IN_LOBBY,
        PASSWORD_TOO_SHORT, INVALID_HERO_NAME, INVALID_ABILITY_SCORE,
        EMAIL_TAKEN, PSEUDONYM_TAKEN, HERO_NAME_TAKEN, HERO_IN_GAME,
        ALREADY_MEMBER, ALREADY_IN_LOBBY, LOBBY_FULL, GAME_ALREADY_STARTED, PLAYERS_NOT_READY
    }

    public final Code code;

    public Failure(Code code, String message) {
        super(message);
        this.code = code;
    }

    public static Failure invalid(String message) {
        return new Failure(Code.INVALID_REQUEST, message);
    }

    public static void checkOwner(String owner, String actor) {
        if (!owner.equals(actor)) {
            throw new Failure(Code.FORBIDDEN, "Action réservée au propriétaire.");
        }
    }
}
