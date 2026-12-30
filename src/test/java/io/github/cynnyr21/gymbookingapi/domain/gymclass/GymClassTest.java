package io.github.cynnyr21.gymbookingapi.domain.gymclass;

import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import io.github.cynnyr21.gymbookingapi.domain.shared.Email;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GymClassTest {

    private static final GymClassTypeId CLASS_TYPE_ID = GymClassTypeId.fromString("3f2b8c1e-7a4d-4e9b-9c6a-2d5f8e1b4a70");
    private static final String COACH = "Sarah";
    private static final String ROOM = "Studio 2";
    private static final LocalDateTime START_TIME_IN_THE_FUTURE = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static final LocalDateTime AFTER_START_TIME = START_TIME_IN_THE_FUTURE.plusDays(1);
    private static final Capacity CAPACITY = new Capacity(10);
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 13, 8, 0);
    private static final LocalDateTime START_TIME_IN_THE_PAST = LocalDateTime.of(2026, 12, 12, 8, 0);
    private static final Email EMAIL = new Email("alice@email.com");
    private static final Capacity CAPACITY_OF_ONE = new Capacity(1);
    private static final Email ANOTHER_EMAIL = new Email("bob@email.com");

    private GymClass gymClass;

    @BeforeEach
    void setUp() {
        gymClass = GymClass.create(CLASS_TYPE_ID, COACH, ROOM, START_TIME_IN_THE_FUTURE, CAPACITY, NOW);
    }

    @Test
    void whenCreateWithStartTimeInThePast_thenThrowsClassInThePastException() {
        assertThrows(ClassInThePastException.class, () -> GymClass.create(CLASS_TYPE_ID, COACH, ROOM, START_TIME_IN_THE_PAST, CAPACITY, NOW));
    }

    @Test
    void whenCreateWithValidStartTime_thenIsCreated() {
        assertDoesNotThrow(() -> GymClass.create(CLASS_TYPE_ID, COACH, ROOM, START_TIME_IN_THE_FUTURE, CAPACITY, NOW));
    }

    @Test
    void whenStartTimeInTheFuture_thenHasNotStarted() {
        assertFalse(gymClass.hasStarted(NOW));
    }

    @Test
    void whenStartTimeInThePast_thenHasStarted() {
        assertTrue(gymClass.hasStarted(AFTER_START_TIME));
    }

    @Test
    void whenStartTimeIsNow_thenHasStarted() {
        assertTrue(gymClass.hasStarted(START_TIME_IN_THE_FUTURE));
    }

    @Test
    void whenNoMembersBooked_thenSpotsLeftEqualsCapacity() {
        assertEquals(CAPACITY.value(), gymClass.spotsLeft());
    }

    @Test
    void whenMemberBooks_thenOneLessSpotLeft() {
        gymClass.book(EMAIL, NOW);

        assertEquals(CAPACITY.value() - 1, gymClass.spotsLeft());
    }

    @Test
    void whenMemberBooks_thenAppearsInMembers() {
        gymClass.book(EMAIL, NOW);

        List<Email> members = gymClass.getMembers();
        assertTrue(members.contains(EMAIL));
    }

    @Test
    void whenMemberBooksTwice_thenThrowsAlreadyBookedException() {
        gymClass.book(EMAIL, NOW);

        assertThrows(AlreadyBookedException.class, () -> gymClass.book(EMAIL, NOW));
        assertEquals(CAPACITY.value() - 1, gymClass.spotsLeft());
    }

    @Test
    void whenNoSpotsLeftAndMemberBooks_thenThrowsClassFullException() {
        GymClass singleSpotGymClass = GymClass.create(CLASS_TYPE_ID, COACH, ROOM, START_TIME_IN_THE_FUTURE, CAPACITY_OF_ONE, NOW);
        singleSpotGymClass.book(EMAIL, NOW);

        assertThrows(ClassFullException.class, () -> singleSpotGymClass.book(ANOTHER_EMAIL, NOW));
    }

    @Test
    void whenMemberBooksClassAlreadyStarted_thenThrowsClassAlreadyStartedException() {
        assertThrows(ClassAlreadyStartedException.class, () -> gymClass.book(EMAIL, AFTER_START_TIME));
    }

    @Test
    void whenMemberCancelsBooking_thenOneMoreSpotLeft() {
        gymClass.book(EMAIL, NOW);

        gymClass.cancel(EMAIL);

        assertEquals(CAPACITY.value(), gymClass.spotsLeft());
    }

    @Test
    void whenMemberCancelsBooking_thenOnlyThatMemberIsRemoved() {
        gymClass.book(EMAIL, NOW);
        gymClass.book(ANOTHER_EMAIL, NOW);

        gymClass.cancel(EMAIL);

        assertEquals(List.of(ANOTHER_EMAIL), gymClass.getMembers());
    }

    @Test
    void whenMemberWithoutBookingCancels_thenNothingChanges() {
        gymClass.book(EMAIL, NOW);

        gymClass.cancel(ANOTHER_EMAIL);

        assertAll(
                () -> assertEquals(List.of(EMAIL), gymClass.getMembers()),
                () -> assertEquals(CAPACITY.value() - 1, gymClass.spotsLeft())
        );
    }
}
