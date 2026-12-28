package io.github.cynnyr21.gymbookingapi.domain.gymclasstype;

import java.util.UUID;

public record GymClassTypeId(UUID value) {
    public static GymClassTypeId generate() {
        return new GymClassTypeId(UUID.randomUUID());
    }
}
