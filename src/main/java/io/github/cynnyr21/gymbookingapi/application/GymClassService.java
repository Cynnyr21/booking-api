package io.github.cynnyr21.gymbookingapi.application;

import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassId;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassRepository;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassType;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeNotFoundException;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeRepository;
import io.github.cynnyr21.gymbookingapi.domain.shared.Email;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class GymClassService {
    private final GymClassRepository gymClassRepository;
    private final GymClassTypeRepository gymClassTypeRepository;
    private final Clock clock;

    public GymClassService(GymClassRepository gymClassRepository, GymClassTypeRepository gymClassTypeRepository, Clock clock) {
        this.gymClassRepository = gymClassRepository;
        this.gymClassTypeRepository = gymClassTypeRepository;
        this.clock = clock;
    }

    public GymClassId createGymClass(CreateGymClassCommand command) {
        ensureClassTypeExists(command.classTypeId());

        GymClass gymClass = GymClass.create(command.classTypeId(), command.coach(), command.room(), command.startTime(), command.capacity(), LocalDateTime.now(clock));
        gymClassRepository.save(gymClass);
        return gymClass.getId();
    }

    public GymClassDetails getGymClass(GymClassId id) {
        GymClass gymClass = gymClassRepository.findById(id);
        GymClassType gymClassType = gymClassTypeRepository.findById(gymClass.getClassTypeId());
        return new GymClassDetails(gymClass, gymClassType);
    }

    public List<GymClassDetails> getUpcomingClasses(GymClassFilter filter) {
        LocalDateTime now = LocalDateTime.now(clock);
        List<GymClass> allGymClasses = gymClassRepository.findAll();
        Map<GymClassTypeId, GymClassType> gymClassTypesById = gymClassTypeRepository.findAll().stream()
                .collect(Collectors.toMap(GymClassType::getId, Function.identity()));

        return allGymClasses.stream()
                .filter(gymClass -> !gymClass.hasStarted(now))
                .filter(filter::matches)
                .sorted(Comparator.comparing(GymClass::getStartTime))
                .map(gymClass -> new GymClassDetails(gymClass, gymClassTypesById.get(gymClass.getClassTypeId())))
                .toList();
    }

    public void bookGymClass(GymClassId id, Email email) {
        GymClass gymClass = gymClassRepository.findById(id);
        gymClass.book(email, LocalDateTime.now(clock));
        gymClassRepository.save(gymClass);
    }

    public void cancelBooking(GymClassId id, Email email) {
        GymClass gymClass = gymClassRepository.findById(id);
        gymClass.cancel(email);
        gymClassRepository.save(gymClass);
    }

    private void ensureClassTypeExists(GymClassTypeId classTypeId) {
        if (!gymClassTypeRepository.existsById(classTypeId)) {
            throw new GymClassTypeNotFoundException(classTypeId);
        }
    }
}
