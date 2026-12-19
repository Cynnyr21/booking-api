package io.github.cynnyr21.gymbookingapi.infrastructure;

import io.github.cynnyr21.gymbookingapi.domain.Capacity;
import io.github.cynnyr21.gymbookingapi.domain.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.GymClassId;
import io.github.cynnyr21.gymbookingapi.domain.GymClassNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GymClassRepositoryInMemoryTest {
    private static final String NAME = "Morning Yoga";
    private static final String COACH = "Sarah";
    private static final LocalDateTime START_TIME = LocalDateTime.of(2027, 1, 15, 9, 0);
    private static final Capacity CAPACITY = new Capacity(12);
    private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 14, 9, 0);
    private static final GymClassId UNKNOWN_ID = GymClassId.generate();
    private GymClass gymClass;
    private GymClassRepositoryInMemory repository;

    @BeforeEach
    void setUp() {
        repository = new GymClassRepositoryInMemory();
        gymClass = GymClass.create(NAME, COACH, START_TIME, CAPACITY, NOW);
    }

    @Test
    void whenSaveGymClass_thenCanBeFoundById() {
        repository.save(gymClass);
        GymClassId id = gymClass.getId();

        GymClass saved = repository.findById(id);

        assertEquals(gymClass, saved);
    }

    @Test
    void whenFindByUnknownId_thenThrowsGymClassNotFoundException() {
        assertThrows(GymClassNotFoundException.class, () -> repository.findById(UNKNOWN_ID));
    }

    @Test
    void whenSaveTwoGymClasses_thenFindAllReturnsBoth() {
        GymClass gymClass1 = GymClass.create(NAME, COACH, START_TIME, CAPACITY, NOW);
        GymClass gymClass2 = GymClass.create(NAME, COACH, START_TIME, CAPACITY, NOW);
        repository.save(gymClass1);
        repository.save(gymClass2);

        List<GymClass> gymClassesFound = repository.findAll();

        assertAll(
                () -> assertTrue(gymClassesFound.contains(gymClass1)),
                () -> assertTrue(gymClassesFound.contains(gymClass2)),
                () -> assertEquals(2, gymClassesFound.size())
        );
    }
}