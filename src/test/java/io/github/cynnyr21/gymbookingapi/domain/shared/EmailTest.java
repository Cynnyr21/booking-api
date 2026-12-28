package io.github.cynnyr21.gymbookingapi.domain.shared;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmailTest {

    private static final String EMAIL_WITHOUT_AT_SIGN = "alice.email.com";
    private static final String EMAIL_WITHOUT_DOT_IN_DOMAIN = "alice@email";
    private static final String VALID_EMAIL = "alice@email.com";

    @Test
    void whenCreateWithEmptyEmail_thenThrowsInvalidEmailException() {
        assertThrows(InvalidEmailException.class, () -> new Email(""));
    }

    @Test
    void whenCreateWithEmailWithoutAtSign_thenThrowsInvalidEmailException() {
        assertThrows(InvalidEmailException.class, () -> new Email(EMAIL_WITHOUT_AT_SIGN));
    }

    @Test
    void whenCreateWithEmailWithoutDotInDomain_thenThrowsInvalidEmailException() {
        assertThrows(InvalidEmailException.class, () -> new Email(EMAIL_WITHOUT_DOT_IN_DOMAIN));
    }

    @Test
    void whenCreateWithValidEmail_thenIsCreated() {
        assertDoesNotThrow(() -> new Email(VALID_EMAIL));
    }
}