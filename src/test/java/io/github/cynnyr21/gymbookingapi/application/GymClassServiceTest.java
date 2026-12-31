package io.github.cynnyr21.gymbookingapi.application;

import io.github.cynnyr21.gymbookingapi.domain.gymclass.Capacity;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassLevel;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassType;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeNotFoundException;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeRepository;
import io.github.cynnyr21.gymbookingapi.domain.shared.Email;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassId;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GymClassServiceTest {
    private static final Instant INSTANT = Instant.parse("2027-01-15T09:00:00Z");
    private static final Clock CLOCK = Clock.fixed(INSTANT, ZoneOffset.UTC);
    private static final GymClassTypeId CLASS_TYPE_ID = GymClassTypeId.fromString("3f2b8c1e-7a4d-4e9b-9c6a-2d5f8e1b4a70");
    private static final String COACH = "Sarah";
    private static final GymClassFilter COACH_FILTER = new GymClassFilter(null, COACH, null);
    private static final LocalDateTime START_TIME = LocalDateTime.of(2027, 1, 16, 9, 0);
    private static final GymClassFilter DATE_FILTER = new GymClassFilter(null, null, START_TIME.toLocalDate());
    private static final Capacity CAPACITY = new Capacity(12);
    private static final String ROOM = "Studio 2";
    private static final CreateGymClassCommand COMMAND = new CreateGymClassCommand(CLASS_TYPE_ID, COACH, ROOM, START_TIME, CAPACITY);
    private static final LocalDateTime NOW = LocalDateTime.now(CLOCK);
    private static final LocalDateTime CREATION_TIME = LocalDateTime.of(2027, 1, 13, 9, 0);
    private static final LocalDateTime STARTED_TIME = LocalDateTime.of(2027, 1, 14, 9, 0);
    private static final LocalDateTime LATER_START_TIME = LocalDateTime.of(2027, 1, 17, 9, 0);
    private static final Email EMAIL = new Email("alice@email.com");
    private static final String CLASS_TYPE_NAME = "Yoga";
    private static final String CLASS_TYPE_DESCRIPTION = "A gentle class to improve flexibility.";
    private static final int CLASS_TYPE_DURATION_MINUTES = 60;
    private static final GymClassFilter CLASS_TYPE_FILTER = new GymClassFilter(CLASS_TYPE_ID, null, null);
    private static final GymClassFilter NO_FILTER = new GymClassFilter(null, null, null);
    private static final String OTHER_COACH = "Bob";
    private static final String COACH_IN_LOWER_CASE = "sarah";
    private static final GymClassFilter LOWER_CASE_COACH_FILTER = new GymClassFilter(null, "sarah", null);

    @Mock private GymClassRepository gymClassRepository;
    @Mock private GymClassTypeRepository gymClassTypeRepository;

    private GymClassService gymClassService;
    private GymClass gymClass;
    private GymClassType gymClassType;
    private GymClassDetails gymClassDetails;

    @BeforeEach
    void setUp() {
        gymClassService = new GymClassService(gymClassRepository, gymClassTypeRepository, CLOCK);
        gymClass = GymClass.create(CLASS_TYPE_ID, COACH, ROOM, START_TIME, CAPACITY, NOW);
        gymClassType = GymClassType.restore(CLASS_TYPE_ID, CLASS_TYPE_NAME, CLASS_TYPE_DESCRIPTION, GymClassLevel.BEGINNER, CLASS_TYPE_DURATION_MINUTES);
        gymClassDetails = new GymClassDetails(gymClass, gymClassType);
    }

    @Test
    void whenCreateGymClass_thenSavesItInRepository() {
        when(gymClassTypeRepository.existsById(CLASS_TYPE_ID)).thenReturn(true);

        gymClassService.createGymClass(COMMAND);

        verify(gymClassRepository).save(any(GymClass.class));
    }

    @Test
    void whenCreateGymClass_thenReturnsIdOfSavedGymClass() {
        when(gymClassTypeRepository.existsById(CLASS_TYPE_ID)).thenReturn(true);

        GymClassId id = gymClassService.createGymClass(COMMAND);

        ArgumentCaptor<GymClass> captor = ArgumentCaptor.forClass(GymClass.class);
        verify(gymClassRepository).save(captor.capture());
        GymClass saved = captor.getValue();
        assertEquals(saved.getId(), id);
    }

    @Test
    void whenCreateGymClassWithUnknownClassType_thenThrowsGymClassTypeNotFoundException() {
        when(gymClassTypeRepository.existsById(CLASS_TYPE_ID)).thenReturn(false);

        assertThrows(GymClassTypeNotFoundException.class, () -> gymClassService.createGymClass(COMMAND));
        verify(gymClassRepository, never()).save(any());
    }

    @Test
    void whenGetExistingGymClass_thenReturnsItWithItsClassType() {
        when(gymClassRepository.findById(gymClass.getId())).thenReturn(gymClass);
        when(gymClassTypeRepository.findById(CLASS_TYPE_ID)).thenReturn(gymClassType);

        GymClassDetails gymClassDetails = gymClassService.getGymClass(gymClass.getId());

        assertAll(
                () -> assertEquals(gymClass, gymClassDetails.gymClass()),
                () -> assertEquals(gymClassType, gymClassDetails.gymClassType())
        );
    }


    @Test
    void whenGetUpcomingGymClasses_thenExcludesStartedOnes() {
        GymClass startedGymClass = GymClass.create(CLASS_TYPE_ID, COACH, ROOM, STARTED_TIME, CAPACITY, CREATION_TIME);
        GymClass upcomingGymClass = GymClass.create(CLASS_TYPE_ID, COACH, ROOM, START_TIME, CAPACITY, NOW);
        when(gymClassRepository.findAll()).thenReturn(List.of(startedGymClass, upcomingGymClass));
        when(gymClassTypeRepository.findAll()).thenReturn(List.of(gymClassType));

        List<GymClassDetails> upcomingClasses = gymClassService.getUpcomingClasses(NO_FILTER);

        assertEquals(List.of(new GymClassDetails(upcomingGymClass, gymClassType)), upcomingClasses);
    }

    @Test
    void whenGetUpcomingGymClasses_thenSortsByStartTime() {
        GymClass laterGymClass = GymClass.create(CLASS_TYPE_ID, COACH, ROOM, LATER_START_TIME, CAPACITY, NOW);
        GymClass earlierGymClass = GymClass.create(CLASS_TYPE_ID, COACH, ROOM, START_TIME, CAPACITY, NOW);
        when(gymClassRepository.findAll()).thenReturn(List.of(laterGymClass, earlierGymClass));
        when(gymClassTypeRepository.findAll()).thenReturn(List.of(gymClassType));

        List<GymClassDetails> upcomingClasses = gymClassService.getUpcomingClasses(NO_FILTER);

        assertEquals(List.of(
                new GymClassDetails(earlierGymClass, gymClassType),
                new GymClassDetails(laterGymClass, gymClassType)), upcomingClasses);
    }

    @Test
    void whenGetUpcomingGymClasses_thenReturnsEachWithItsClassType() {
        when(gymClassRepository.findAll()).thenReturn(List.of(gymClass));
        when(gymClassTypeRepository.findAll()).thenReturn(List.of(gymClassType));

        List<GymClassDetails> upcomingClasses = gymClassService.getUpcomingClasses(NO_FILTER);

        assertEquals(List.of(gymClassDetails), upcomingClasses);
    }

    @Test
    void whenGetUpcomingGymClassesFilteredByClassType_thenReturnsOnlyClassesOfThatType() {
        GymClassType otherGymClassType = GymClassType.create(CLASS_TYPE_NAME, CLASS_TYPE_DESCRIPTION, GymClassLevel.ADVANCED, CLASS_TYPE_DURATION_MINUTES);
        GymClass otherGymClass = GymClass.create(otherGymClassType.getId(), COACH, ROOM, START_TIME, CAPACITY, NOW);
        when(gymClassRepository.findAll()).thenReturn(List.of(gymClass, otherGymClass));
        when(gymClassTypeRepository.findAll()).thenReturn(List.of(gymClassType, otherGymClassType));

        List<GymClassDetails> upcomingClasses = gymClassService.getUpcomingClasses(CLASS_TYPE_FILTER);

        assertEquals(List.of(new GymClassDetails(gymClass, gymClassType)), upcomingClasses);
    }

    @Test
    void whenGetUpcomingGymClassesFilteredByCoach_thenReturnsOnlyClassesOfThatCoach() {
        GymClass otherGymClass = GymClass.create(CLASS_TYPE_ID, OTHER_COACH, ROOM, START_TIME, CAPACITY, NOW);
        when(gymClassRepository.findAll()).thenReturn(List.of(gymClass, otherGymClass));
        when(gymClassTypeRepository.findAll()).thenReturn(List.of(gymClassType));

        List<GymClassDetails> upcomingClasses = gymClassService.getUpcomingClasses(COACH_FILTER);

        assertEquals(List.of(gymClassDetails), upcomingClasses);
    }

    @Test
    void whenGetUpcomingGymClassesFilteredByCoachInAnotherCase_thenReturnsClassesOfThatCoach() {
        GymClass otherGymClass = GymClass.create(CLASS_TYPE_ID, OTHER_COACH, ROOM, START_TIME, CAPACITY, NOW);
        when(gymClassRepository.findAll()).thenReturn(List.of(gymClass, otherGymClass));
        when(gymClassTypeRepository.findAll()).thenReturn(List.of(gymClassType));

        List<GymClassDetails> upcomingClasses = gymClassService.getUpcomingClasses(LOWER_CASE_COACH_FILTER);

        assertEquals(List.of(gymClassDetails), upcomingClasses);
    }

    @Test
    void whenGetUpcomingGymClassesFilteredByDate_thenReturnsOnlyClassesOfThatDay() {
        GymClass otherGymClass = GymClass.create(CLASS_TYPE_ID, COACH, ROOM, LATER_START_TIME, CAPACITY, NOW);
        when(gymClassRepository.findAll()).thenReturn(List.of(gymClass, otherGymClass));
        when(gymClassTypeRepository.findAll()).thenReturn(List.of(gymClassType));

        List<GymClassDetails> upcomingClasses = gymClassService.getUpcomingClasses(DATE_FILTER);

        assertEquals(List.of(gymClassDetails), upcomingClasses);
    }

    @Test
    void whenBookGymClass_thenMemberIsAddedToClass() {
        when(gymClassRepository.findById(gymClass.getId())).thenReturn(gymClass);

        gymClassService.bookGymClass(gymClass.getId(), EMAIL);

        assertTrue(gymClass.getMembers().contains(EMAIL));
    }

    @Test
    void whenBookGymClass_thenSavesGymClass() {
        when(gymClassRepository.findById(gymClass.getId())).thenReturn(gymClass);

        gymClassService.bookGymClass(gymClass.getId(), EMAIL);

        verify(gymClassRepository).save(gymClass);
    }

    @Test
    void whenCancelBooking_thenMemberIsRemovedFromClass() {
        gymClass.book(EMAIL, NOW);
        when(gymClassRepository.findById(gymClass.getId())).thenReturn(gymClass);

        gymClassService.cancelBooking(gymClass.getId(), EMAIL);

        assertFalse(gymClass.getMembers().contains(EMAIL));
    }

    @Test
    void whenCancelBooking_thenSavesGymClass() {
        when(gymClassRepository.findById(gymClass.getId())).thenReturn(gymClass);

        gymClassService.cancelBooking(gymClass.getId(), EMAIL);

        verify(gymClassRepository).save(gymClass);
    }
}