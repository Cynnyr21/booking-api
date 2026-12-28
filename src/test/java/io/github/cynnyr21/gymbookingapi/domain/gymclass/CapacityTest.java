package io.github.cynnyr21.gymbookingapi.domain.gymclass;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CapacityTest {
    @Test
    void whenCreateWithCapacityOfZero_thenThrowsInvalidCapacityException() {
        assertThrows(InvalidCapacityException.class, () -> new Capacity(0));
    }

    @Test
    void whenCreateWithCapacityOf31_thenThrowsInvalidCapacityException() {
        assertThrows(InvalidCapacityException.class, () -> new Capacity(31));
    }

    @Test
    void whenCreateWithCapacityOfOne_thenIsCreated() {
       assertDoesNotThrow(() -> new Capacity(1));
    }

    @Test
    void whenCreateWithCapacityOf30_thenIsCreated() {
        assertDoesNotThrow(() -> new Capacity(30));
    }
}