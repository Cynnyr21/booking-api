package io.github.cynnyr21.gymbookingapi.infrastructure;

import io.github.cynnyr21.gymbookingapi.domain.gymclass.Capacity;
import io.github.cynnyr21.gymbookingapi.domain.shared.Email;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassId;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassNotFoundException;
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
@Import(GymClassRepositoryPostgres.class)
class GymClassRepositoryPostgresTest {
    private static final String NAME = "Yoga";
    private static final String COACH = "Marie";
    private static final LocalDateTime START_TIME = LocalDateTime.of(2027, 1, 16, 18, 0);
    private static final Capacity CAPACITY = new Capacity(10);
    private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 15, 10, 0);
    private static final Email MEMBER = new Email("alice@email.com");
    private static final GymClassId UNKNOWN_ID = GymClassId.fromString("123e4567-e89b-12d3-a456-426614174000");

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private GymClassRepositoryPostgres repository;

    @Test
    void whenFindingSavedGymClassById_thenReturnsGymClassWithSameAttributes() {
        GymClass gymClass = GymClass.create(NAME, COACH, START_TIME, CAPACITY, NOW);
        gymClass.book(MEMBER, NOW);
        repository.save(gymClass);

        GymClass foundGymClass = repository.findById(gymClass.getId());

        assertAll(
                () -> assertEquals(gymClass.getId(), foundGymClass.getId()),
                () -> assertEquals(NAME, foundGymClass.getName()),
                () -> assertEquals(COACH, foundGymClass.getCoach()),
                () -> assertEquals(START_TIME, foundGymClass.getStartTime()),
                () -> assertEquals(CAPACITY, foundGymClass.getCapacity()),
                () -> assertEquals(List.of(MEMBER), foundGymClass.getMembers())
        );
    }

    @Test
    void whenFindingGymClassWithUnknownId_thenThrowsGymClassNotFoundException() {
        assertThrows(GymClassNotFoundException.class, () -> repository.findById(UNKNOWN_ID));
    }

    @Test
    void whenFindingAllAfterSavingTwoGymClasses_thenReturnsBothGymClasses() {
        GymClass gymClass1 = GymClass.create(NAME, COACH, START_TIME, CAPACITY, NOW);
        GymClass gymClass2 = GymClass.create(NAME, COACH, START_TIME, CAPACITY, NOW);
        repository.save(gymClass1);
        repository.save(gymClass2);

        List<GymClassId> foundIds = repository.findAll().stream().map(GymClass::getId).toList();

        assertAll(
                () -> assertTrue(foundIds.contains(gymClass1.getId())),
                () -> assertTrue(foundIds.contains(gymClass2.getId())),
                () -> assertEquals(2, foundIds.size())
        );
    }
}
