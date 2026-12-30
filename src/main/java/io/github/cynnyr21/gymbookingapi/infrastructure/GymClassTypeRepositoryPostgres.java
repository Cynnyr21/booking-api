package io.github.cynnyr21.gymbookingapi.infrastructure;

import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassType;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeNotFoundException;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class GymClassTypeRepositoryPostgres implements GymClassTypeRepository {
    private final GymClassTypeJpaRepository gymClassTypeJpaRepository;

    public GymClassTypeRepositoryPostgres(GymClassTypeJpaRepository gymClassTypeJpaRepository) {
        this.gymClassTypeJpaRepository = gymClassTypeJpaRepository;
    }

    @Override
    public void save(GymClassType gymClassType) {
        GymClassTypeEntity gymClassTypeEntity = new GymClassTypeEntity(
                gymClassType.getId().value(),
                gymClassType.getName(),
                gymClassType.getDescription(),
                gymClassType.getLevel(),
                gymClassType.getDurationMinutes());

        gymClassTypeJpaRepository.save(gymClassTypeEntity);
    }

    @Override
    public GymClassType findById(GymClassTypeId id) {
        GymClassTypeEntity gymClassTypeEntity = gymClassTypeJpaRepository.findById(id.value()).orElseThrow(() -> new GymClassTypeNotFoundException(id));
        return toGymClassType(gymClassTypeEntity);
    }

    @Override
    public List<GymClassType> findAll() {
        return gymClassTypeJpaRepository.findAll().stream().map(this::toGymClassType).toList();
    }

    @Override
    public boolean existsById(GymClassTypeId id) {
        return gymClassTypeJpaRepository.existsById(id.value());
    }

    private GymClassType toGymClassType(GymClassTypeEntity gymClassTypeEntity) {
        GymClassTypeId id = new GymClassTypeId(gymClassTypeEntity.getId());
        return GymClassType.restore(
                id,
                gymClassTypeEntity.getName(),
                gymClassTypeEntity.getDescription(),
                gymClassTypeEntity.getLevel(),
                gymClassTypeEntity.getDurationMinutes());
    }
}
