package io.github.cynnyr21.gymbookingapi.infrastructure;

import io.github.cynnyr21.gymbookingapi.domain.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.GymClassId;
import io.github.cynnyr21.gymbookingapi.domain.GymClassRepository;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

@Repository
public class GymClassRepositoryInMemory implements GymClassRepository {
    private final Map<GymClassId, GymClass> gymClasses = new HashMap<>();

    @Override
    public void save(GymClass gymClass) {
        gymClasses.put(gymClass.getId(), gymClass);
    }

    @Override
    public GymClass findById(GymClassId id) {
        return gymClasses.get(id);
    }
}
