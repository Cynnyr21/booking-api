package io.github.cynnyr21.gymbookingapi.api;

import io.github.cynnyr21.gymbookingapi.api.assembler.GymClassTypeAssembler;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclasstype.CreateGymClassTypeRequest;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclasstype.CreateGymClassTypeResponse;
import io.github.cynnyr21.gymbookingapi.api.dto.gymclasstype.GymClassTypeResponse;
import io.github.cynnyr21.gymbookingapi.application.CreateGymClassTypeCommand;
import io.github.cynnyr21.gymbookingapi.application.GymClassTypeService;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassType;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;


@RestController
@RequestMapping("/class-types")
public class GymClassTypeController {
    private final GymClassTypeService gymClassTypeService;
    private final GymClassTypeAssembler gymClassTypeAssembler;

    public GymClassTypeController(GymClassTypeService gymClassTypeService, GymClassTypeAssembler gymClassTypeAssembler) {
        this.gymClassTypeService = gymClassTypeService;
        this.gymClassTypeAssembler = gymClassTypeAssembler;
    }

    @PostMapping
    public ResponseEntity<CreateGymClassTypeResponse> createGymClassType(@Valid @RequestBody CreateGymClassTypeRequest request) {
        CreateGymClassTypeCommand command = gymClassTypeAssembler.toCommand(request);
        GymClassTypeId id = gymClassTypeService.createGymClassType(command);
        CreateGymClassTypeResponse response = gymClassTypeAssembler.toCreateGymClassTypeResponse(id);

        URI location = URI.create("/class-types/" + id.asString());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<GymClassTypeResponse>> getGymClassTypes() {
        List<GymClassType> gymClassTypes = gymClassTypeService.getGymClassTypes();
        List<GymClassTypeResponse> responses = gymClassTypeAssembler.toGymClassTypeResponses(gymClassTypes);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{classTypeId}")
    public ResponseEntity<GymClassTypeResponse> getGymClassType(@PathVariable String classTypeId) {
        GymClassTypeId id = GymClassTypeId.fromString(classTypeId);
        GymClassType gymClassType = gymClassTypeService.getGymClassType(id);
        GymClassTypeResponse response = gymClassTypeAssembler.toGymClassTypeResponse(gymClassType);
        return ResponseEntity.ok(response);
    }
}
