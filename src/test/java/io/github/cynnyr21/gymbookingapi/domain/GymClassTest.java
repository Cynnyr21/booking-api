package io.github.cynnyr21.gymbookingapi.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GymClassTest {

    private static final String NAME = "Morning Yoga";
    private static final String COACH = "Sarah";
    private static final LocalDateTime START_TIME_IN_THE_FUTURE = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static final LocalDateTime AFTER_START_TIME = START_TIME_IN_THE_FUTURE.plusDays(1);
    private static final Capacity CAPACITY = new Capacity(10);
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 13, 8, 0);
    private static final LocalDateTime START_TIME_IN_THE_PAST = LocalDateTime.of(2026, 12, 12, 8, 0);

    @Test
    void whenCreateWithStartTimeInThePast_thenThrowsClassInThePastException() {
        assertThrows(ClassInThePastException.class, () -> GymClass.create(NAME, COACH, START_TIME_IN_THE_PAST, CAPACITY, NOW));
    }

    @Test
    void whenCreateWithValidStartTime_thenIsCreated() {
        assertDoesNotThrow(() -> GymClass.create(NAME, COACH, START_TIME_IN_THE_FUTURE, CAPACITY, NOW));
    }

    @Test
    void whenNoMembersBooked_thenSpotsLeftEqualsCapacity() {
        GymClass gymClass = GymClass.create(NAME, COACH, START_TIME_IN_THE_FUTURE, CAPACITY, NOW);

        assertEquals(CAPACITY.value(), gymClass.spotsLeft());
    }

    @Test
    void whenStartTimeInTheFuture_thenHasNotStarted() {
        GymClass gymClass = GymClass.create(NAME, COACH, START_TIME_IN_THE_FUTURE, CAPACITY, NOW);

        assertFalse(gymClass.hasStarted(NOW));
    }

    @Test
    void whenStartTimeInThePast_thenHasStarted() {
        GymClass gymClass = GymClass.create(NAME, COACH, START_TIME_IN_THE_FUTURE, CAPACITY, NOW);

        assertTrue(gymClass.hasStarted(AFTER_START_TIME));
    }

    @Test
    void whenStartTimeIsNow_thenHasStarted() {
        GymClass gymClass = GymClass.create(NAME, COACH, START_TIME_IN_THE_FUTURE, CAPACITY, NOW);

        assertTrue(gymClass.hasStarted(START_TIME_IN_THE_FUTURE));
    }
}