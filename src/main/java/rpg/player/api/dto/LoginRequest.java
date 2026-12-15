package rpg.player.api.dto;

import jakarta.validation.constraints.*;

public record LoginRequest(@NotNull String email, @NotNull String password) {}
