package io.github.cynnyr21.gymbookingapi.api.assembler;

import io.github.cynnyr21.gymbookingapi.api.dto.CreateGymClassRequest;
import io.github.cynnyr21.gymbookingapi.api.exception.InvalidStartTimeException;
import io.github.cynnyr21.gymbookingapi.application.CreateGymClassCommand;
import io.github.cynnyr21.gymbookingapi.domain.Capacity;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class GymClassAssembler {

    public CreateGymClassCommand toCommand(CreateGymClassRequest request) {
        LocalDateTime startTime = parseStartTime(request.startTime());
        Capacity capacity = new Capacity(request.capacity());

        return new CreateGymClassCommand(request.name(), request.coach(), startTime, capacity);
    }

    private LocalDateTime parseStartTime(String value) {
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException exception) {
            throw new InvalidStartTimeException(value);
        }
    }
}
