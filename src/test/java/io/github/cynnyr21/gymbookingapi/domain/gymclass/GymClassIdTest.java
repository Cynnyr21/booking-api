package io.github.cynnyr21.gymbookingapi.domain.gymclass;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GymClassIdTest {

    private static final String VALID_UUID = "d5fb03a8-0c69-40c0-9e57-62eef5c24bf6";
    private static final String INVALID_UUID = "123";

    @Test
    void whenCreateFromValidString_thenHasSameUuidValue() {
        GymClassId id = GymClassId.fromString(VALID_UUID);

        assertEquals(UUID.fromString(VALID_UUID), id.value());
    }

    @Test
    void whenCreateFromInvalidString_thenThrowsInvalidGymClassIdException() {
        assertThrows(InvalidGymClassIdException.class, () -> GymClassId.fromString(INVALID_UUID));
    }
}