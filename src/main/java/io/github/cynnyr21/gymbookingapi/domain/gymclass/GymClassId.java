package io.github.cynnyr21.gymbookingapi.domain.gymclass;

import java.util.UUID;

public record GymClassId(UUID value) {
    public static GymClassId generate() {
        return new GymClassId(UUID.randomUUID());
    }

    public static GymClassId fromString(String value) {
        try {
            return new GymClassId(UUID.fromString(value));
        } catch (IllegalArgumentException exception) {
            throw new InvalidGymClassIdException(value);
        }
    }

    public String asString() {
        return value.toString();
    }
}
