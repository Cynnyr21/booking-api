package io.github.cynnyr21.gymbookingapi.infrastructure;

import io.github.cynnyr21.gymbookingapi.domain.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.GymClassId;
import io.github.cynnyr21.gymbookingapi.domain.GymClassNotFoundException;
import io.github.cynnyr21.gymbookingapi.domain.GymClassRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
        GymClass gymClass = gymClasses.get(id);
        if (gymClass == null) {
            throw new GymClassNotFoundException(id);
        }
        return gymClass;
    }

    @Override
    public List<GymClass> findAll() {
        return new ArrayList<>(gymClasses.values());
    }
}
