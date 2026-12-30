package io.github.cynnyr21.gymbookingapi.application;

import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassType;

public record GymClassDetails(GymClass gymClass, GymClassType gymClassType) {
}
