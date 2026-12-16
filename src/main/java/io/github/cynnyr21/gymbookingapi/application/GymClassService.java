package io.github.cynnyr21.gymbookingapi.application;

import io.github.cynnyr21.gymbookingapi.domain.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.GymClassId;
import io.github.cynnyr21.gymbookingapi.domain.GymClassRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class GymClassService {
    private final GymClassRepository gymClassRepository;
    private final Clock clock;

    public GymClassService(GymClassRepository gymClassRepository, Clock clock) {
        this.gymClassRepository = gymClassRepository;
        this.clock = clock;
    }

    public GymClassId createGymClass(CreateGymClassCommand command) {
        GymClass gymClass = GymClass.create(command.name(), command.coach(), command.startTime(), command.capacity(), LocalDateTime.now(clock));
        gymClassRepository.save(gymClass);
        return gymClass.getId();
    }

    public GymClass getGymClass(GymClassId id) {
        return gymClassRepository.findById(id);
    }
}
