package io.github.cynnyr21.gymbookingapi.application;

import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassType;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeRepository;
import org.springframework.stereotype.Service;

@Service
public class GymClassTypeService {
    private final GymClassTypeRepository gymClassTypeRepository;

    public GymClassTypeService(GymClassTypeRepository gymClassTypeRepository) {
        this.gymClassTypeRepository = gymClassTypeRepository;
    }

    public GymClassTypeId createGymClassType(CreateGymClassTypeCommand command) {
        GymClassType gymClassType = GymClassType.create(command.name(), command.description(), command.level(), command.durationMinutes());
        gymClassTypeRepository.save(gymClassType);
        return gymClassType.getId();
    }
}
