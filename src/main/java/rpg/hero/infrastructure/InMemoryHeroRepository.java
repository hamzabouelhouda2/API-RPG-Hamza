package rpg.hero.infrastructure;

import java.util.*;
import rpg.hero.domain.*;
import rpg.shared.Failure;

public class InMemoryHeroRepository implements HeroRepository {
    // garder les heros dans leur ordre de creation
    private final Map<String, Hero> heroes = new LinkedHashMap<>();

    public void add(Hero hero) {
        for (Hero existing : heroes.values()) {
            if (existing.name().equalsIgnoreCase(hero.name())) {
                throw new Failure(Failure.Code.HERO_NAME_TAKEN, "Nom de héros déjà utilisé.");
            }
        }
        heroes.put(hero.id(), hero);
    }

    public Optional<Hero> byId(String id) {
        return Optional.ofNullable(heroes.get(id));
    }

    public List<Hero> ownedBy(String playerId) {
        List<Hero> result = new ArrayList<>();
        for (Hero hero : heroes.values()) {
            // prendre seulement les heros de ce joueur
            if (hero.playerId().equals(playerId)) {
                result.add(hero);
            }
        }
        return result;
    }
}
