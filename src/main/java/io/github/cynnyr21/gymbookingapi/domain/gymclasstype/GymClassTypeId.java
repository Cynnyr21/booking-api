package io.github.cynnyr21.gymbookingapi.domain.gymclasstype;

import java.util.UUID;

public record GymClassTypeId(UUID value) {
    public static GymClassTypeId generate() {
        return new GymClassTypeId(UUID.randomUUID());
    }

    public static GymClassTypeId fromString(String value) {
        try {
            return new GymClassTypeId(UUID.fromString(value));
        } catch (IllegalArgumentException exception) {
            throw new InvalidGymClassTypeIdException(value);
        }
    }

    public String asString() {
        return value.toString();
    }
}
