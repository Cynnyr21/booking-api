package io.github.cynnyr21.gymbookingapi.api.exception;

public class InvalidDateException extends RuntimeException {
    public InvalidDateException(String value) {
        super("Invalid date: " + value + ". Expected format: YYYY-MM-DD.");
    }
}
