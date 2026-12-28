package io.github.cynnyr21.gymbookingapi.api.dto.gymclasstype;

import jakarta.validation.constraints.NotBlank;

public record CreateGymClassTypeRequest(@NotBlank String name, @NotBlank String description, @NotBlank String level, int durationMinutes) {
}
