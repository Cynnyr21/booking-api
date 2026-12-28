package io.github.cynnyr21.gymbookingapi.application;

import io.github.cynnyr21.gymbookingapi.domain.gymclass.Capacity;

import java.time.LocalDateTime;

public record CreateGymClassCommand(String name, String coach, LocalDateTime startTime, Capacity capacity) {
}
