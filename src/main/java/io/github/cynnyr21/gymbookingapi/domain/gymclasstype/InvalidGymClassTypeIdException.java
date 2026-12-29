package io.github.cynnyr21.gymbookingapi.domain.gymclasstype;

public class InvalidGymClassTypeIdException extends RuntimeException {
    public InvalidGymClassTypeIdException(String value) {
        super("Invalid gym class type id: " + value + ". It must be a valid UUID.");
    }
}
