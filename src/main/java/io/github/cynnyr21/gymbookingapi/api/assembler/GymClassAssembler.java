package io.github.cynnyr21.gymbookingapi.api.assembler;

import io.github.cynnyr21.gymbookingapi.api.dto.gymclass.CreateBookingRequest;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclass.CreateGymClassRequest;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclass.CreateGymClassResponse;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclass.GymClassResponse;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclass.GymClassSummaryResponse;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclass.GymClassTypeSummaryResponse;
import io.github.cynnyr21.gymbookingapi.api.exception.InvalidDateException;
import io.github.cynnyr21.gymbookingapi.api.exception.InvalidStartTimeException;
import io.github.cynnyr21.gymbookingapi.application.CreateGymClassCommand;
import io.github.cynnyr21.gymbookingapi.application.GymClassDetails;
import io.github.cynnyr21.gymbookingapi.application.GymClassFilter;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.Capacity;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassType;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import io.github.cynnyr21.gymbookingapi.domain.shared.Email;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassId;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Component
public class GymClassAssembler {

    public CreateGymClassCommand toCommand(CreateGymClassRequest request) {
        GymClassTypeId classTypeId = GymClassTypeId.fromString(request.classTypeId());
        LocalDateTime startTime = parseStartTime(request.startTime());
        Capacity capacity = new Capacity(request.capacity());

        return new CreateGymClassCommand(classTypeId, request.coach(), request.room(), startTime, capacity);
    }

    public CreateGymClassResponse toCreateGymClassResponse(GymClassId id) {
        return new CreateGymClassResponse(id.asString());
    }

    public GymClassResponse toGymClassResponse(GymClassDetails gymClassDetails) {
        GymClass gymClass = gymClassDetails.gymClass();
        GymClassType gymClassType = gymClassDetails.gymClassType();
        GymClassTypeSummaryResponse classTypeResponse = toGymClassTypeSummaryResponse(gymClassType);

        List<String> emails = toEmails(gymClass.getMembers());

        return new GymClassResponse(
                gymClass.getId().asString(),
                classTypeResponse,
                gymClass.getCoach(),
                gymClass.getRoom(),
                gymClass.getStartTime().toString(),
                gymClass.getCapacity().value(),
                gymClass.spotsLeft(),
                emails);
    }

    public List<GymClassSummaryResponse> toGymClassSummaryResponses(List<GymClassDetails> gymClassDetails) {
        return gymClassDetails.stream().map(this::toGymClassSummaryResponse).toList();
    }

    public Email toEmail(CreateBookingRequest request) {
        return toEmail(request.email());
    }

    private GymClassTypeSummaryResponse toGymClassTypeSummaryResponse(GymClassType gymClassType) {
        return new GymClassTypeSummaryResponse(
                gymClassType.getId().asString(),
                gymClassType.getName(),
                gymClassType.getLevel().name(),
                gymClassType.getDurationMinutes());
    }

    private GymClassSummaryResponse toGymClassSummaryResponse(GymClassDetails gymClassDetails) {
        GymClass gymClass = gymClassDetails.gymClass();
        GymClassTypeSummaryResponse classTypeResponse = toGymClassTypeSummaryResponse(gymClassDetails.gymClassType());

        return new GymClassSummaryResponse(
                gymClass.getId().asString(),
                classTypeResponse,
                gymClass.getCoach(),
                gymClass.getRoom(),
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

    public Email toEmail(String email) {
        return new Email(email);
    }

    public GymClassFilter toGymClassFilter(String classTypeId, String coach, String date) {
        return new GymClassFilter(parseClassTypeIdFilter(classTypeId), parseCoachFilter(coach), parseDateFilter(date));
    }

    private String parseCoachFilter(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value;
    }

    private LocalDate parseDateFilter(String value) {
        if (value == null) {
            return null;
        }
        try {
            return  LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            throw new InvalidDateException(value);
        }
    }

    private LocalDateTime parseStartTime(String value) {
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException exception) {
            throw new InvalidStartTimeException(value);
        }
    }

    private GymClassTypeId parseClassTypeIdFilter(String value) {
        return value == null ? null : GymClassTypeId.fromString(value);
    }
}
