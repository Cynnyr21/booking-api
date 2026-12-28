package io.github.cynnyr21.gymbookingapi.domain.gymclass;

public class ClassFullException extends RuntimeException {
    public ClassFullException() {
        super("No spots left in this class.");
    }
}
