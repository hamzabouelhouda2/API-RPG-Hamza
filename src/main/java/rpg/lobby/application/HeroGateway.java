package rpg.lobby.application;

import rpg.lobby.domain.Lobby.Choice;

public interface HeroGateway {
    Choice ownedHero(String playerId, String heroId);
}
