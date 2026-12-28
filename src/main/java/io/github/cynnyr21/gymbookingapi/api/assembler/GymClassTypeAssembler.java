package io.github.cynnyr21.gymbookingapi.api.assembler;

import io.github.cynnyr21.gymbookingapi.api.dto.gymclasstype.CreateGymClassTypeRequest;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclasstype.CreateGymClassTypeResponse;
import io.github.cynnyr21.gymbookingapi.api.exception.InvalidLevelException;
import io.github.cynnyr21.gymbookingapi.application.CreateGymClassTypeCommand;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassLevel;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import org.springframework.stereotype.Component;

@Component
public class GymClassTypeAssembler {
    public CreateGymClassTypeCommand toCommand(CreateGymClassTypeRequest request) {
        GymClassLevel level = parseLevel(request.level());

        return new CreateGymClassTypeCommand(request.name(), request.description(), level, request.durationMinutes());
    }

    public CreateGymClassTypeResponse toCreateGymClassTypeResponse(GymClassTypeId id) {
        return new CreateGymClassTypeResponse(id.asString());
    }

    private GymClassLevel parseLevel(String value) {
        try {
            return GymClassLevel.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new InvalidLevelException();
        }
    }
}
