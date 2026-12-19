package io.github.cynnyr21.gymbookingapi.api.assembler;

import io.github.cynnyr21.gymbookingapi.api.dto.CreateBookingRequest;
import io.github.cynnyr21.gymbookingapi.api.dto.CreateGymClassRequest;
import io.github.cynnyr21.gymbookingapi.api.dto.CreateGymClassResponse;
import io.github.cynnyr21.gymbookingapi.api.dto.GymClassResponse;
import io.github.cynnyr21.gymbookingapi.api.dto.GymClassSummaryResponse;
import io.github.cynnyr21.gymbookingapi.api.exception.InvalidStartTimeException;
import io.github.cynnyr21.gymbookingapi.application.CreateGymClassCommand;
import io.github.cynnyr21.gymbookingapi.domain.Capacity;
import io.github.cynnyr21.gymbookingapi.domain.Email;
import io.github.cynnyr21.gymbookingapi.domain.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.GymClassId;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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

    public GymClassResponse toGymClassResponse(GymClass gymClass) {
        List<String> emails = toEmails(gymClass.getMembers());

        return new GymClassResponse(
                gymClass.getId().asString(),
                gymClass.getName(),
                gymClass.getCoach(),
                gymClass.getStartTime().toString(),
                gymClass.getCapacity().value(),
                gymClass.spotsLeft(),
                emails);
    }

    public List<GymClassSummaryResponse> toGymClassSummaryResponses(List<GymClass> gymClasses) {
        return gymClasses.stream().map(this::toGymClassSummaryResponse).toList();
    }

    public Email toEmail(CreateBookingRequest request) {
        return toEmail(request.email());
    }

    private GymClassSummaryResponse toGymClassSummaryResponse(GymClass gymClass) {
        return new GymClassSummaryResponse(gymClass.getId().asString(),
                gymClass.getName(),
                gymClass.getCoach(),
                gymClass.getStartTime().toString(),
                gymClass.getCapacity().value(),
                gymClass.spotsLeft());
    }

    private List<String> toEmails(List<Email> members) {
        List<String> emails = new ArrayList<>();
        for (Email email : members) {
            emails.add(email.value());
        }
        return emails;
    }

    private LocalDateTime parseStartTime(String value) {
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException exception) {
            throw new InvalidStartTimeException(value);
        }
    }

    public Email toEmail(String email) {
        return new Email(email);
    }
}
