package io.github.cynnyr21.gymbookingapi.api.assembler;

import io.github.cynnyr21.gymbookingapi.api.dto.gymclasstype.CreateGymClassTypeRequest;
import io.github.cynnyr21.gymbookingapi.api.exception.InvalidLevelException;
import io.github.cynnyr21.gymbookingapi.application.CreateGymClassTypeCommand;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GymClassTypeAssemblerTest {
    private static final String NAME = "Yoga";
    private static final String DESCRIPTION = "A gentle class to improve flexibility.";
    private static final String LEVEL = "BEGINNER";
    private static final int DURATION_MINUTES = 30;
    private static final CreateGymClassTypeRequest REQUEST = new CreateGymClassTypeRequest(NAME, DESCRIPTION, LEVEL, DURATION_MINUTES);
    private static final String UNKNOWN_LEVEL = "EXPERT";
    private static final CreateGymClassTypeRequest REQUEST_WITH_UNKNOWN_LEVEL = new CreateGymClassTypeRequest(NAME, DESCRIPTION, UNKNOWN_LEVEL, DURATION_MINUTES);

    private GymClassTypeAssembler gymClassTypeAssembler;

    @BeforeEach
    void setUp() {
        gymClassTypeAssembler = new GymClassTypeAssembler();
    }

    @Test
    void whenConvertValidRequest_thenCommandHasConvertedValues() {
        CreateGymClassTypeCommand command = gymClassTypeAssembler.toCommand(REQUEST);

        assertAll(
                () -> assertEquals(NAME, command.name()),
                () -> assertEquals(DESCRIPTION, command.description()),
                () -> assertEquals(GymClassLevel.BEGINNER, command.level()),
                () -> assertEquals(DURATION_MINUTES, command.durationMinutes())
        );
    }

    @Test
    void whenConvertRequestWithUnknownLevel_thenThrowsInvalidLevelException() {
        assertThrows(InvalidLevelException.class, () -> gymClassTypeAssembler.toCommand(REQUEST_WITH_UNKNOWN_LEVEL));
    }
}