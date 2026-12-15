package rpg.hero.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;
import rpg.shared.Failure;

class HeroTest {
    private final Hero.Scores scores = new Hero.Scores(15, 12, 14, 3, 10, 10);

    @ParameterizedTest
    // premier chiffre le score, deuxieme le modificateur attendu
    @CsvSource({"3,-4", "9,-1", "10,0", "16,3", "18,4"})
    void modifierRoundsDown(int score, int expected) {
        assertEquals(expected, Ability.create(score, 0).modifier());
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 19})
    void rejectsInvalidBaseBeforeBonus(int base) {
        var error = assertThrows(Failure.class, () -> Ability.create(base, 1));
        assertEquals(Failure.Code.INVALID_ABILITY_SCORE, error.code);
    }

    @Test
    void dwarfBonusAppliesBeforeHitPoints() {
        Hero hero = Hero.create("p", "Thorin", Species.DWARF, HeroClass.WARRIOR, scores);

        assertEquals(16, hero.abilities().constitution().score());
        assertEquals(15, hero.hitPoints());
    }

    @Test
    void orcPenaltyCanReduceIntelligenceToTwo() {
        Hero hero = Hero.create("p", "Jean Pierre", Species.ORC, HeroClass.RANGER, scores);

        assertEquals(2, hero.abilities().intelligence().score());
    }

    @Test
    void elfGetsDexterityBonus() {
        Hero hero = Hero.create("p", "Éowyn", Species.ELF, HeroClass.RANGER, scores);

        assertEquals(14, hero.abilities().dexterity().score());
        assertEquals(12, hero.hitPoints());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A", " Mage", "Mage ", "Mage123", "Thorin!", "Abcdefghijklmnopqrstuvwxyzabcde"})
    void rejectsInvalidName(String name) {
        var error = assertThrows(Failure.class,
                () -> Hero.create("p", name, Species.HUMAN, HeroClass.RANGER, scores));
        assertEquals(Failure.Code.INVALID_HERO_NAME, error.code);
    }
}
