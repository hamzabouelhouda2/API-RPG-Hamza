package rpg.hero.domain;

public enum Species {
    HUMAN(1, 1, 1, 1, 1, 1),
    ELF(0, 2, 0, 1, 0, 0),
    DWARF(1, 0, 2, 0, 0, 0),
    ORC(2, 0, 1, -1, 0, 0);

    final int strength, dexterity, constitution, intelligence, wisdom, charisma;

    Species(int strength, int dexterity, int constitution, int intelligence, int wisdom, int charisma) {
        this.strength = strength;
        this.dexterity = dexterity;
        this.constitution = constitution;
        this.intelligence = intelligence;
        this.wisdom = wisdom;
        this.charisma = charisma;
    }
}
