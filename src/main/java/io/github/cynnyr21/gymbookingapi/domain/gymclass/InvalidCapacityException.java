package io.github.cynnyr21.gymbookingapi.domain.gymclass;

public class InvalidCapacityException extends RuntimeException {
    public InvalidCapacityException() {
        super("Capacity must be between 1 and 30.");
    }
}
