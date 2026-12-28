package io.github.cynnyr21.gymbookingapi.domain.gymclass;

public class GymClassNotFoundException extends RuntimeException {
    public GymClassNotFoundException(GymClassId id) {
        super("Gym class not found: " + id.asString() + ".");
    }
}
