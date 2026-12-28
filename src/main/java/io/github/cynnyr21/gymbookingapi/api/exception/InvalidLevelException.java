package io.github.cynnyr21.gymbookingapi.api.exception;

public class InvalidLevelException extends RuntimeException {
    public InvalidLevelException() {
        super("Level must be BEGINNER, INTERMEDIATE, ADVANCED or ALL_LEVELS.");
    }
}
