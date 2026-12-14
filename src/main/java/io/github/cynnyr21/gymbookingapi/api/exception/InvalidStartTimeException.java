package io.github.cynnyr21.gymbookingapi.api.exception;

public class InvalidStartTimeException extends RuntimeException {
    public InvalidStartTimeException(String value) {
        super("Invalid start time: " + value + ". Expected format: yyyy-MM-ddTHH:mm.");
    }
}
