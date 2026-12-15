package rpg.hero.domain;

import rpg.shared.Failure;

public record Ability(int score) {
    public static Ability create(int base, int bonus) {
        if (base < 3 || base > 18) {
            throw new Failure(Failure.Code.INVALID_ABILITY_SCORE, "Valeur de départ attendue entre 3 et 18.");
        }
        // avec le bonus ca peut pas depasser 20
        return new Ability(Math.min(20, base + bonus));
    }

    public int modifier() {
        // arrondir vers le bas meme quand c'est negatif
        return Math.floorDiv(score - 10, 2);
    }
}
