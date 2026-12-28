package io.github.cynnyr21.gymbookingapi.application;

import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassLevel;

public record CreateGymClassTypeCommand(String name, String description, GymClassLevel level, int durationMinutes) {
}
