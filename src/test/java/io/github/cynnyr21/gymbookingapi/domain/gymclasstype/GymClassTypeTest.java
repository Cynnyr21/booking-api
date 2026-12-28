package io.github.cynnyr21.gymbookingapi.domain.gymclasstype;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GymClassTypeTest {

    private static final String NAME = "Yoga";
    private static final String DESCRIPTION = "A gentle class to improve flexibility.";
    private static final int DURATION_BELOW_MINIMUM = 29;
    private static final int DURATION = 30;

    @Test
    void whenCreatedWithDurationBelowMinimum_thenThrowsInvalidDurationException() {
        assertThrows(InvalidDurationException.class, () -> GymClassType.create(NAME, DESCRIPTION, GymClassLevel.BEGINNER, DURATION_BELOW_MINIMUM));
    }

    @Test
    void whenCreatedWithMinimumDuration_thenIsCreated() {
        assertDoesNotThrow(() -> GymClassType.create(NAME, DESCRIPTION, GymClassLevel.BEGINNER, DURATION));
    }
}