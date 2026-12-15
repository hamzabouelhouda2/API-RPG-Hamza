package rpg.hero.domain;

import java.util.UUID;
import java.util.List;
import rpg.hero.domain.HeroClass.Item;
import rpg.shared.Failure;

public record Hero(String id, String playerId, String name, Species species, HeroClass heroClass,
                   Abilities abilities, int hitPoints, int maxHitPoints, int level, int experience,
                   Item weapon, Item armor, List<Item> inventory) {

    public record Abilities(Ability strength, Ability dexterity, Ability constitution,
                            Ability intelligence, Ability wisdom, Ability charisma) {}

    public record Scores(int strength, int dexterity, int constitution,
                         int intelligence, int wisdom, int charisma) {
        Abilities apply(Species species) {
            return new Abilities(
                    Ability.create(strength, species.strength),
                    Ability.create(dexterity, species.dexterity),
                    Ability.create(constitution, species.constitution),
                    Ability.create(intelligence, species.intelligence),
                    Ability.create(wisdom, species.wisdom),
                    Ability.create(charisma, species.charisma));
        }
    }

    public static Hero create(String owner, String name, Species species, HeroClass heroClass, Scores scores) {
        // pas d'espace au debut ou a la fin du nom
        if (!name.matches("\\p{L}[\\p{L} ]{0,28}\\p{L}")) {
            throw new Failure(Failure.Code.INVALID_HERO_NAME,
                    "Utilise 2 à 30 lettres ou espaces, sans espace au début ni à la fin.");
        }
        Abilities abilities = scores.apply(species);
        int hp = heroClass.initialHp(abilities.constitution());
        return new Hero("h-" + UUID.randomUUID(), owner, name, species, heroClass, abilities,
                hp, hp, 1, 0, heroClass.weapon, heroClass.armor, List.of(heroClass.weapon, heroClass.armor));
    }
}
