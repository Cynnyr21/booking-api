package io.github.cynnyr21.gymbookingapi.application;

import io.github.cynnyr21.gymbookingapi.domain.gymclass.Capacity;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;

import java.time.LocalDateTime;

public record CreateGymClassCommand(GymClassTypeId classTypeId, String coach, String room, LocalDateTime startTime, Capacity capacity) {
}
