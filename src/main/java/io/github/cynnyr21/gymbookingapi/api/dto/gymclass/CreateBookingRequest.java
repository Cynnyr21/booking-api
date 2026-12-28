package io.github.cynnyr21.gymbookingapi.api.dto.gymclass;

import jakarta.validation.constraints.NotBlank;

public record CreateBookingRequest(@NotBlank String email) {
}
