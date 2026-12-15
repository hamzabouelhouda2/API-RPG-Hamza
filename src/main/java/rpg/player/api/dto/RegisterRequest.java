package rpg.player.api.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(@NotNull String pseudonym, @NotNull @Email String email, @NotNull String password) {}
