package io.github.cynnyr21.gymbookingapi.domain;

public interface GymClassRepository {
    public void save(GymClass gymClass);

    GymClass findById(GymClassId id);
}
