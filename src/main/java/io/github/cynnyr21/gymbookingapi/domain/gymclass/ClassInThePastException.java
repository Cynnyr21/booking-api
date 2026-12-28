package io.github.cynnyr21.gymbookingapi.domain.gymclass;

public class ClassInThePastException extends RuntimeException {
    public ClassInThePastException() {
        super("A class cannot be created in the past");
    }
}
