package io.github.cynnyr21.gymbookingapi.domain.gymclasstype;

public class GymClassTypeNotFoundException extends RuntimeException {
    public GymClassTypeNotFoundException(GymClassTypeId id) {
        super("Gym class type not found: " + id.asString() + ".");
    }
}
