package io.github.cynnyr21.gymbookingapi.domain;

public class InvalidGymClassIdException extends RuntimeException {
    public InvalidGymClassIdException(String value) {
        super("Invalid gym class id: " + value + ". It must be a valid UUID.");
    }
}
