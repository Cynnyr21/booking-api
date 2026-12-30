package io.github.cynnyr21.gymbookingapi.api.dto.gymclass;

import jakarta.validation.constraints.NotBlank;

public record CreateGymClassRequest(@NotBlank String classTypeId, @NotBlank String coach, @NotBlank String room, @NotBlank String startTime, int capacity) {
}
