package io.github.cynnyr21.gymbookingapi.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateBookingRequest(@NotBlank String email) {
}
