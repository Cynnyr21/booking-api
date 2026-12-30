package io.github.cynnyr21.gymbookingapi.domain.gymclasstype;

import java.util.List;

public interface GymClassTypeRepository {
    void save(GymClassType gymClassType);

    GymClassType findById(GymClassTypeId id);

    List<GymClassType> findAll();

    boolean existsById(GymClassTypeId unknownId);
}
