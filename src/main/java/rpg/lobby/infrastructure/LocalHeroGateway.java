package rpg.lobby.infrastructure;

import rpg.hero.domain.*;
import rpg.lobby.application.HeroGateway;
import rpg.lobby.domain.Lobby.Choice;
import rpg.shared.Failure;

public class LocalHeroGateway implements HeroGateway {
    private final HeroRepository heroes;

    public LocalHeroGateway(HeroRepository heroes) {
        this.heroes = heroes;
    }

    public Choice ownedHero(String playerId, String heroId) {
        Hero hero = heroes.byId(heroId)
                .orElseThrow(() -> new Failure(Failure.Code.HERO_NOT_FOUND, "Héros introuvable."));
        // verifier que le hero appartient bien au joueur
        Failure.checkOwner(hero.playerId(), playerId);
        return new Choice(hero.id(), hero.name());
    }
}
