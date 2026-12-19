package io.github.cynnyr21.gymbookingapi.domain;

public class InvalidEmailException extends RuntimeException {
    public InvalidEmailException(String value) {
        super("Invalid email: " + value + ".");
    }
}
