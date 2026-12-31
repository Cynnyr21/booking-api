package io.github.cynnyr21.gymbookingapi.api;

import io.github.cynnyr21.gymbookingapi.api.assembler.GymClassAssembler;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclass.CreateBookingRequest;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclass.CreateGymClassRequest;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclass.CreateGymClassResponse;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclass.GymClassResponse;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclass.GymClassSummaryResponse;
import io.github.cynnyr21.gymbookingapi.application.CreateGymClassCommand;
import io.github.cynnyr21.gymbookingapi.application.GymClassDetails;
import io.github.cynnyr21.gymbookingapi.application.GymClassFilter;
import io.github.cynnyr21.gymbookingapi.application.GymClassService;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import io.github.cynnyr21.gymbookingapi.domain.shared.Email;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassId;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/classes")
public class GymClassController {
    private final GymClassService gymClassService;
    private final GymClassAssembler gymClassAssembler;

    public GymClassController(GymClassService gymClassService, GymClassAssembler gymClassAssembler) {
        this.gymClassService = gymClassService;
        this.gymClassAssembler = gymClassAssembler;
    }

    @PostMapping
    public ResponseEntity<CreateGymClassResponse> createGymClass(@Valid  @RequestBody CreateGymClassRequest request) {
        CreateGymClassCommand command = gymClassAssembler.toCommand(request);
        GymClassId id = gymClassService.createGymClass(command);
        CreateGymClassResponse response = gymClassAssembler.toCreateGymClassResponse(id);

        URI location = URI.create("/classes/" + id.asString());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{classId}")
    public ResponseEntity<GymClassResponse> getGymClass(@PathVariable String classId) {
        GymClassId id = GymClassId.fromString(classId);
        GymClassDetails gymClassDetails = gymClassService.getGymClass(id);
        GymClassResponse response = gymClassAssembler.toGymClassResponse(gymClassDetails);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<GymClassSummaryResponse>> getUpcomingGymClasses(
            @RequestParam(required = false) String classTypeId,
            @RequestParam(required = false) String coach,
            @RequestParam(required = false) String date) {
        GymClassFilter gymClassFilter = gymClassAssembler.toGymClassFilter(classTypeId, coach, date);

        List<GymClassDetails> upcomingClasses = gymClassService.getUpcomingClasses(gymClassFilter);
        List<GymClassSummaryResponse> responses = gymClassAssembler.toGymClassSummaryResponses(upcomingClasses);
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/{classId}/bookings")
    public ResponseEntity<Void> createBooking(@PathVariable String classId, @Valid @RequestBody CreateBookingRequest request) {
        GymClassId id = GymClassId.fromString(classId);
        Email email = gymClassAssembler.toEmail(request);
        gymClassService.bookGymClass(id, email);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{classId}/bookings/{email}")
    public ResponseEntity<Void> cancelBooking(@PathVariable String classId, @PathVariable String email) {
        GymClassId id = GymClassId.fromString(classId);
        Email memberEmail = gymClassAssembler.toEmail(email);
        gymClassService.cancelBooking(id, memberEmail);
        return ResponseEntity.noContent().build();
    }
}
