package io.github.cynnyr21.gymbookingapi.domain.gymclass;

import io.github.cynnyr21.gymbookingapi.domain.shared.Email;

public class AlreadyBookedException extends RuntimeException {
    public AlreadyBookedException(Email email) {
        super("Member already booked this class: " + email.value() + ".");
    }
}
