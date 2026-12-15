package rpg.hero.domain;

public enum HeroClass {
    WARRIOR(12, new Item("longsword", "Épée longue"), new Item("chain-mail", "Armure de mailles")),
    RANGER(10, new Item("bow", "Arc"), new Item("leather-armor", "Armure de cuir"));

    public record Item(String id, String name) {}

    private final int baseHp;
    public final Item weapon;
    public final Item armor;

    HeroClass(int baseHp, Item weapon, Item armor) {
        this.baseHp = baseHp;
        this.weapon = weapon;
        this.armor = armor;
    }

    public int initialHp(Ability constitution) {
        // garder au moins 1 pv
        return Math.max(1, baseHp + constitution.modifier());
    }
}
