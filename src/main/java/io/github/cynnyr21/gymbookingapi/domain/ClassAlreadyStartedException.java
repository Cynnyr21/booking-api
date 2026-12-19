package io.github.cynnyr21.gymbookingapi.domain;

public class ClassAlreadyStartedException extends RuntimeException {
    public ClassAlreadyStartedException() {
        super("This class has already started.");
    }
}
