package io.github.cynnyr21.gymbookingapi.infrastructure;

import io.github.cynnyr21.gymbookingapi.domain.gymclass.Capacity;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassLevel;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassType;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import io.github.cynnyr21.gymbookingapi.domain.shared.Email;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassId;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Testcontainers
@Import({GymClassRepositoryPostgres.class, GymClassTypeRepositoryPostgres.class})
class GymClassRepositoryPostgresTest {
    private static final String COACH = "Marie";
    private static final String ROOM = "Studio 2";
    private static final LocalDateTime START_TIME = LocalDateTime.of(2027, 1, 16, 18, 0);
    private static final Capacity CAPACITY = new Capacity(10);
    private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 15, 10, 0);
    private static final Email MEMBER = new Email("alice@email.com");
    private static final GymClassId UNKNOWN_ID = GymClassId.fromString("123e4567-e89b-12d3-a456-426614174000");
    private static final String CLASS_TYPE_NAME = "Yoga";
    private static final String CLASS_TYPE_DESCRIPTION = "A gentle class to improve flexibility.";
    private static final int CLASS_TYPE_DURATION_MINUTES = 60;

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private GymClassRepositoryPostgres gymClassRepository;

    @Autowired
    private GymClassTypeRepositoryPostgres gymClassTypeRepository;

    private GymClassTypeId classTypeId;

    @BeforeEach
    void setUp() {
        GymClassType gymClassType = GymClassType.create(CLASS_TYPE_NAME, CLASS_TYPE_DESCRIPTION, GymClassLevel.BEGINNER, CLASS_TYPE_DURATION_MINUTES);
        gymClassTypeRepository.save(gymClassType);
        classTypeId = gymClassType.getId();
    }

    @Test
    void whenFindingSavedGymClassById_thenReturnsGymClassWithSameAttributes() {
        GymClass gymClass = GymClass.create(classTypeId, COACH, ROOM, START_TIME, CAPACITY, NOW);
        gymClass.book(MEMBER, NOW);
        gymClassRepository.save(gymClass);

        GymClass foundGymClass = gymClassRepository.findById(gymClass.getId());

        assertAll(
                () -> assertEquals(gymClass.getId(), foundGymClass.getId()),
                () -> assertEquals(classTypeId, foundGymClass.getClassTypeId()),
                () -> assertEquals(COACH, foundGymClass.getCoach()),
                () -> assertEquals(ROOM, foundGymClass.getRoom()),
                () -> assertEquals(START_TIME, foundGymClass.getStartTime()),
                () -> assertEquals(CAPACITY, foundGymClass.getCapacity()),
                () -> assertEquals(List.of(MEMBER), foundGymClass.getMembers())
        );
    }

    @Test
    void whenFindingGymClassWithUnknownId_thenThrowsGymClassNotFoundException() {
        assertThrows(GymClassNotFoundException.class, () -> gymClassRepository.findById(UNKNOWN_ID));
    }

    @Test
    void whenFindingAllAfterSavingTwoGymClasses_thenReturnsBothGymClasses() {
        GymClass gymClass1 = GymClass.create(classTypeId, COACH, ROOM, START_TIME, CAPACITY, NOW);
        GymClass gymClass2 = GymClass.create(classTypeId, COACH, ROOM, START_TIME, CAPACITY, NOW);
        gymClassRepository.save(gymClass1);
        gymClassRepository.save(gymClass2);

        List<GymClassId> foundIds = gymClassRepository.findAll().stream().map(GymClass::getId).toList();

        assertAll(
                () -> assertTrue(foundIds.contains(gymClass1.getId())),
                () -> assertTrue(foundIds.contains(gymClass2.getId())),
                () -> assertEquals(2, foundIds.size())
        );
    }
}
