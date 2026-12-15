package rpg.hero.api;

import java.util.List;
import rpg.hero.domain.*;
import rpg.hero.domain.HeroClass.Item;

public class HeroMapper {
    public record Summary(String id, String name, Species species, HeroClass heroClass, int level) {}
    public record Stat(int score, int modifier) {
        Stat(Ability a) {
            this(a.score(), a.modifier());
        }
    }
    public record Stats(Stat strength, Stat dexterity, Stat constitution,
                        Stat intelligence, Stat wisdom, Stat charisma) {}
    public record Hp(int current, int max) {}
    public record Sheet(String id, String playerId, String name, Species species, HeroClass heroClass,
                        int level, int experience, Stats abilities, Hp hitPoints,
                        Item weapon, Item armor, List<Item> inventory) {}

    public static Summary summary(Hero h) {
        return new Summary(h.id(), h.name(), h.species(), h.heroClass(), h.level());
    }

    public static Sheet initialSheet(Hero h) {
        var a = h.abilities();
        Stats stats = new Stats(new Stat(a.strength()), new Stat(a.dexterity()), new Stat(a.constitution()),
                new Stat(a.intelligence()), new Stat(a.wisdom()), new Stat(a.charisma()));
        return new Sheet(h.id(), h.playerId(), h.name(), h.species(), h.heroClass(), h.level(),
                h.experience(), stats, new Hp(h.hitPoints(), h.maxHitPoints()), h.weapon(), h.armor(), h.inventory());
    }
}
