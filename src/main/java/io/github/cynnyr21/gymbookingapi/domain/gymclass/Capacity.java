package io.github.cynnyr21.gymbookingapi.domain.gymclass;

public record Capacity(int value) {
    public Capacity {
        if (value < 1 || value > 30) {
            throw new InvalidCapacityException();
        }
    }
}
