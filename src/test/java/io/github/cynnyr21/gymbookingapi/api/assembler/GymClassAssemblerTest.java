package io.github.cynnyr21.gymbookingapi.api.assembler;

import io.github.cynnyr21.gymbookingapi.api.dto.gymclass.CreateGymClassRequest;
import io.github.cynnyr21.gymbookingapi.api.exception.InvalidStartTimeException;
import io.github.cynnyr21.gymbookingapi.application.CreateGymClassCommand;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.Capacity;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.InvalidGymClassTypeIdException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GymClassAssemblerTest {
    private static final String CLASS_TYPE_ID = "3f2b8c1e-7a4d-4e9b-9c6a-2d5f8e1b4a70";
    private static final String COACH = "Sarah";
    private static final String ROOM = "Studio 2";
    private static final String START_TIME = "2027-01-15T09:00";
    private static final LocalDateTime EXPECTED_START_TIME = LocalDateTime.of(2027, 1, 15, 9, 0);
    private static final int CAPACITY = 12;
    private static final CreateGymClassRequest REQUEST = new CreateGymClassRequest(CLASS_TYPE_ID, COACH, ROOM, START_TIME, CAPACITY);
    private static final String INVALID_START_TIME = "123";
    private static final String INVALID_CLASS_TYPE_ID = "1234";
    private static final CreateGymClassRequest REQUEST_WITH_INVALID_START_TIME = new CreateGymClassRequest(CLASS_TYPE_ID, COACH, ROOM, INVALID_START_TIME, CAPACITY);
    private static final CreateGymClassRequest REQUEST_WITH_INVALID_CLASS_TYPE_ID = new CreateGymClassRequest(INVALID_CLASS_TYPE_ID, COACH, ROOM, START_TIME, CAPACITY);

    private GymClassAssembler gymClassAssembler;

    @BeforeEach
    void setUp() {
        gymClassAssembler = new GymClassAssembler();
    }

    @Test
    void whenConvertValidRequest_thenCommandHasConvertedValues() {
        CreateGymClassCommand command = gymClassAssembler.toCommand(REQUEST);

        assertAll(
                () -> assertEquals(CLASS_TYPE_ID, command.classTypeId().asString()),
                () -> assertEquals(COACH, command.coach()),
                () -> assertEquals(ROOM, command.room()),
                () -> assertEquals(EXPECTED_START_TIME, command.startTime()),
                () -> assertEquals(new Capacity(CAPACITY), command.capacity())
        );
    }

    @Test
    void whenConvertRequestWithInvalidStartTime_thenThrowsInvalidStartTimeException() {
        assertThrows(InvalidStartTimeException.class, () -> gymClassAssembler.toCommand(REQUEST_WITH_INVALID_START_TIME));
    }

    @Test
    void whenConvertRequestWithInvalidClassTypeId_thenThrowsInvalidGymClassTypeIdException() {
        assertThrows(InvalidGymClassTypeIdException.class, () -> gymClassAssembler.toCommand(REQUEST_WITH_INVALID_CLASS_TYPE_ID));
    }
}