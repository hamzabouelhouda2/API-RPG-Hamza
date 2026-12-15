package rpg.api;

import rpg.player.application.PlayerService;

public class Auth {
    private final PlayerService players;

    public Auth(PlayerService players) {
        this.players = players;
    }

    public String actor(String header) {
        // enlever le Bearer pour garder juste le token
        String token = header != null && header.regionMatches(true, 0, "Bearer ", 0, 7)
                ? header.substring(7).trim() : "";
        return players.authenticatedId(token);
    }

    public String pseudonym(String actor) {
        return players.profile(actor, actor).pseudonym();
    }
}
