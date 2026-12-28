package io.github.cynnyr21.gymbookingapi.api.assembler;

import io.github.cynnyr21.gymbookingapi.api.dto.gymclass.CreateGymClassRequest;
import io.github.cynnyr21.gymbookingapi.api.exception.InvalidStartTimeException;
import io.github.cynnyr21.gymbookingapi.application.CreateGymClassCommand;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.Capacity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GymClassAssemblerTest {
    private static final String NAME = "Morning Yoga";
    private static final String COACH = "Sarah";
    private static final String START_TIME = "2027-01-15T09:00";
    private static final LocalDateTime EXPECTED_START_TIME = LocalDateTime.of(2027, 1, 15, 9, 0);
    private static final int CAPACITY = 12;
    private static final CreateGymClassRequest REQUEST = new CreateGymClassRequest(NAME, COACH, START_TIME, CAPACITY);
    private static final String INVALID_START_TIME = "123";
    private static final CreateGymClassRequest REQUEST_WITH_INVALID_START_TIME = new CreateGymClassRequest(NAME, COACH, INVALID_START_TIME, CAPACITY);

    private GymClassAssembler gymClassAssembler;

    @BeforeEach
    void setUp() {
        gymClassAssembler = new GymClassAssembler();
    }

    @Test
    void whenConvertValidRequest_thenCommandHasConvertedValues() {
        CreateGymClassCommand command = gymClassAssembler.toCommand(REQUEST);

        assertAll(
                () -> assertEquals(NAME, command.name()),
                () -> assertEquals(COACH, command.coach()),
                () -> assertEquals(EXPECTED_START_TIME, command.startTime()),
                () -> assertEquals(new Capacity(CAPACITY), command.capacity())
        );
    }

    @Test
    void whenConvertRequestWithInvalidStartTime_thenThrowsInvalidStartTimeException() {
        assertThrows(InvalidStartTimeException.class, () -> gymClassAssembler.toCommand(REQUEST_WITH_INVALID_START_TIME));
    }
}