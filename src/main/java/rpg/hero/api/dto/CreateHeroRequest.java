package rpg.hero.api.dto;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import rpg.hero.domain.HeroClass;
import rpg.hero.domain.Species;

public record CreateHeroRequest(@NotNull String name, @NotNull Species species,
                                @NotNull HeroClass heroClass, @NotNull @Valid Scores abilities) {
    public record Scores(@NotNull Integer strength, @NotNull Integer dexterity,
                         @NotNull Integer constitution, @NotNull Integer intelligence,
                         @NotNull Integer wisdom, @NotNull Integer charisma) {}
}
