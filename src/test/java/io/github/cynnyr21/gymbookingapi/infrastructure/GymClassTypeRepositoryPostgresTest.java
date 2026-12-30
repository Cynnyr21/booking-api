package io.github.cynnyr21.gymbookingapi.infrastructure;

import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassLevel;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassType;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Testcontainers
@Import(GymClassTypeRepositoryPostgres.class)
class GymClassTypeRepositoryPostgresTest {

    private static final String NAME = "Yoga";
    private static final String DESCRIPTION = "A gentle class to improve flexibility.";
    private static final int DURATION_MINUTES = 30;
    private static final GymClassTypeId UNKNOWN_ID = new GymClassTypeId(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"));

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private GymClassTypeRepositoryPostgres repository;

    @Test
    void whenFindingSavedGymClassTypeById_thenReturnsGymClassTypeWithSameAttributes() {
        GymClassType gymClassType = GymClassType.create(NAME, DESCRIPTION, GymClassLevel.BEGINNER, DURATION_MINUTES);
        repository.save(gymClassType);

        GymClassType foundGymClassType = repository.findById(gymClassType.getId());

        assertAll(
                () -> assertEquals(gymClassType.getId(), foundGymClassType.getId()),
                () -> assertEquals(NAME, foundGymClassType.getName()),
                () -> assertEquals(DESCRIPTION, foundGymClassType.getDescription()),
                () -> assertEquals(GymClassLevel.BEGINNER, foundGymClassType.getLevel()),
                () -> assertEquals(DURATION_MINUTES, foundGymClassType.getDurationMinutes())
        );
    }

    @Test
    void whenFindingGymClassTypeWithUnknownId_thenThrowsGymClassTypeNotFoundException() {
        assertThrows(GymClassTypeNotFoundException.class, () -> repository.findById(UNKNOWN_ID));
    }

    @Test
    void whenFindingAllAfterSavingTwoGymClassTypes_thenReturnsBothGymClassTypes() {
        GymClassType gymClassType1 = GymClassType.create(NAME, DESCRIPTION, GymClassLevel.BEGINNER, DURATION_MINUTES);
        GymClassType gymClassType2 = GymClassType.create(NAME, DESCRIPTION, GymClassLevel.BEGINNER, DURATION_MINUTES);
        repository.save(gymClassType1);
        repository.save(gymClassType2);

        List<GymClassTypeId> foundIds = repository.findAll().stream().map(GymClassType::getId).toList();

        assertAll(
                () -> assertTrue(foundIds.contains(gymClassType1.getId())),
                () -> assertTrue(foundIds.contains(gymClassType2.getId())),
                () -> assertEquals(2, foundIds.size())
        );
    }

    @Test
    void whenCheckingExistenceOfSavedGymClassType_thenReturnsTrue() {
        GymClassType gymClassType = GymClassType.create(NAME, DESCRIPTION, GymClassLevel.BEGINNER, DURATION_MINUTES);
        repository.save(gymClassType);

        assertTrue(repository.existsById(gymClassType.getId()));
    }

    @Test
    void whenCheckingExistenceOfUnknownGymClassType_thenReturnsFalse() {
        assertFalse(repository.existsById(UNKNOWN_ID));
    }
}