package io.github.cynnyr21.gymbookingapi.domain.gymclasstype;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GymClassTypeIdTest {
    private static final String VALID_UUID = "d5fb03a8-0c69-40c0-9e57-62eef5c24bf6";
    private static final String INVALID_UUID = "123";

    @Test
    void whenCreateFromValidString_thenHasSameUuidValue() {
        GymClassTypeId id = GymClassTypeId.fromString(VALID_UUID);

        assertEquals(UUID.fromString(VALID_UUID), id.value());
    }

    @Test
    void whenCreateFromInvalidString_thenThrowsInvalidGymClassTypeIdException() {
        assertThrows(InvalidGymClassTypeIdException.class, () -> GymClassTypeId.fromString(INVALID_UUID));
    }
}