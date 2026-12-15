package rpg.lobby.api.dto;

import jakarta.validation.constraints.*;

public record SelectHeroRequest(@NotBlank String heroId) {}
