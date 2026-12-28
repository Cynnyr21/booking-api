package io.github.cynnyr21.gymbookingapi.domain.shared;

public class InvalidEmailException extends RuntimeException {
    public InvalidEmailException(String value) {
        super("Invalid email: " + value + ".");
    }
}
