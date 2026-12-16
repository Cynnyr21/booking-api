package io.github.cynnyr21.gymbookingapi.domain;

import java.util.List;

public interface GymClassRepository {
    public void save(GymClass gymClass);

    GymClass findById(GymClassId id);

    List<GymClass> findAll();
}
