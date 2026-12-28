package io.github.cynnyr21.gymbookingapi.domain.gymclasstype;

public class InvalidDurationException extends RuntimeException {
    public InvalidDurationException() {
        super("Class type duration must be at least 30 minutes.");
    }
}
