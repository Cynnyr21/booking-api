package io.github.cynnyr21.gymbookingapi.api.assembler;

import io.github.cynnyr21.gymbookingapi.api.dto.CreateGymClassRequest;
import io.github.cynnyr21.gymbookingapi.api.dto.CreateGymClassResponse;
import io.github.cynnyr21.gymbookingapi.api.exception.InvalidStartTimeException;
import io.github.cynnyr21.gymbookingapi.application.CreateGymClassCommand;
import io.github.cynnyr21.gymbookingapi.domain.Capacity;
import io.github.cynnyr21.gymbookingapi.domain.GymClassId;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@Component
public class GymClassAssembler {

    public CreateGymClassCommand toCommand(CreateGymClassRequest request) {
        LocalDateTime startTime = parseStartTime(request.startTime());
        Capacity capacity = new Capacity(request.capacity());

        return new CreateGymClassCommand(request.name(), request.coach(), startTime, capacity);
    }

    public CreateGymClassResponse toCreateGymClassResponse(GymClassId id) {
        return new CreateGymClassResponse(id.asString());
    }

    private LocalDateTime parseStartTime(String value) {
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException exception) {
            throw new InvalidStartTimeException(value);
        }
    }
}
