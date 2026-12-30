package io.github.cynnyr21.gymbookingapi.infrastructure;

import io.github.cynnyr21.gymbookingapi.domain.gymclass.Capacity;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import io.github.cynnyr21.gymbookingapi.domain.shared.Email;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassId;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassNotFoundException;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class GymClassRepositoryPostgres implements GymClassRepository {
    private final GymClassJpaRepository gymClassJpaRepository;

    public GymClassRepositoryPostgres(GymClassJpaRepository gymClassJpaRepository) {
        this.gymClassJpaRepository = gymClassJpaRepository;
    }

    @Override
    public void save(GymClass gymClass) {
        List<String> members = gymClass.getMembers().stream().map(Email::value).toList();
        GymClassEntity gymClassEntity = new GymClassEntity(gymClass.getId().value(),
                gymClass.getClassTypeId().value(),
                gymClass.getCoach(),
                gymClass.getRoom(),
                gymClass.getStartTime(),
                gymClass.getCapacity().value(),
                members);
        gymClassJpaRepository.save(gymClassEntity);
    }

    @Override
    public GymClass findById(GymClassId id) {
        GymClassEntity gymClassEntity = gymClassJpaRepository.findById(id.value()).orElseThrow(() -> new GymClassNotFoundException(id));
        return toGymClass(gymClassEntity);
    }

    @Override
    public List<GymClass> findAll() {
        return gymClassJpaRepository.findAll().stream().map(this::toGymClass).toList();
    }

    private GymClass toGymClass(GymClassEntity gymClassEntity) {
        GymClassId gymClassId = new GymClassId(gymClassEntity.getId());
        GymClassTypeId gymClassTypeId = new GymClassTypeId(gymClassEntity.getClassTypeId());
        Capacity capacity = new Capacity(gymClassEntity.getCapacity());
        List<Email> members = gymClassEntity.getMembers().stream().map(Email::new).toList();
        return GymClass.restore(gymClassId, gymClassTypeId, gymClassEntity.getCoach(), gymClassEntity.getRoom(), gymClassEntity.getStartTime(), capacity, members);
    }
}
