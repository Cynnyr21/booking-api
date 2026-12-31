package io.github.cynnyr21.gymbookingapi.api;

import io.github.cynnyr21.gymbookingapi.api.assembler.GymClassAssembler;
import io.github.cynnyr21.gymbookingapi.application.GymClassDetails;
import io.github.cynnyr21.gymbookingapi.application.GymClassFilter;
import io.github.cynnyr21.gymbookingapi.application.GymClassService;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.AlreadyBookedException;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.Capacity;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.ClassAlreadyStartedException;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.ClassFullException;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.ClassInThePastException;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClass;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassId;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassNotFoundException;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassLevel;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassType;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeNotFoundException;
import io.github.cynnyr21.gymbookingapi.domain.shared.Email;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GymClassController.class)
@Import(GymClassAssembler.class)
class GymClassControllerTest {
    private static final String VALID_UUID = "7f3c2a10-1b4e-4c8a-9a2d-5e6f7a8b9c0d";
    private static final GymClassId ID = GymClassId.fromString(VALID_UUID);
    private static final String VALID_REQUEST = """
            {"classTypeId":"3f2b8c1e-7a4d-4e9b-9c6a-2d5f8e1b4a70","coach":"Sarah","room":"Studio 2","startTime":"2027-01-16T09:00","capacity":12}
            """;
    private static final String REQUEST_WITH_EMPTY_CLASS_TYPE_ID = """
            {"classTypeId":"","coach":"Sarah","startTime":"2027-01-16T09:00","capacity":12}
            """;
    private static final String REQUEST_WITH_INVALID_CLASS_TYPE_ID = """
            {"classTypeId":"123","coach":"Sarah","room":"Studio 2","startTime":"2027-01-16T09:00","capacity":12}
            """;
    private static final String REQUEST_WITH_EMPTY_COACH = """
            {"classTypeId":"3f2b8c1e-7a4d-4e9b-9c6a-2d5f8e1b4a70","coach":"","room":"Studio 2","startTime":"2027-01-16T09:00","capacity":12}
            """;
    private static final String REQUEST_WITH_EMPTY_ROOM = """
            {"classTypeId":"3f2b8c1e-7a4d-4e9b-9c6a-2d5f8e1b4a70","coach":"Sarah","room":"","startTime":"2027-01-16T09:00","capacity":12}
            """;
    private static final String REQUEST_WITH_INVALID_START_TIME = """
            {"classTypeId":"3f2b8c1e-7a4d-4e9b-9c6a-2d5f8e1b4a70","coach":"Sarah","room":"Studio 2","startTime":"123","capacity":12}
            """;
    private static final String REQUEST_WITH_INVALID_CAPACITY = """
            {"classTypeId":"3f2b8c1e-7a4d-4e9b-9c6a-2d5f8e1b4a70","coach":"Sarah","room":"Studio 2","startTime":"2027-01-16T09:00","capacity":0}
            """;
    private static final String REQUEST_WITH_MALFORMED_JSON = """
            {"classTypeId"
            """;
    private static final String CLASS_TYPE_UUID = "3f2b8c1e-7a4d-4e9b-9c6a-2d5f8e1b4a70";
    private static final GymClassTypeId CLASS_TYPE_ID = GymClassTypeId.fromString(CLASS_TYPE_UUID);
    private static final String ROOM = "Studio 2";
    private static final String COACH = "Sarah";
    private static final LocalDateTime START_TIME = LocalDateTime.of(2027, 1, 16, 9, 0);
    private static final int EXPECTED_SPOTS_LEFT = 12;
    private static final Capacity CAPACITY = new Capacity(12);
    private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 15, 9, 0);
    private static final String EXPECTED_START_TIME = "2027-01-16T09:00";
    private static final GymClassId UNKNOWN_ID = GymClassId.fromString("3b9e6c1d-8f2a-4e7b-a5d4-0c1f9e2b7a63");
    private static final String VALID_BOOKING_REQUEST = """
            {"email":"alice@email.com"}
            """;
    private static final Email EMAIL = new Email("alice@email.com");
    private static final String INVALID_EMAIL = "alice.email.com";
    private static final String BOOKING_REQUEST_WITH_INVALID_EMAIL = """
            {"email":"alice.email.com"}
            """;
    private static final String INVALID_ID = "123";
    private static final String CLASS_TYPE_NAME = "Yoga";
    private static final String CLASS_TYPE_DESCRIPTION = "A gentle class to improve flexibility.";
    private static final int CLASS_TYPE_DURATION_MINUTES = 60;
    private static final String LEVEL = "BEGINNER";
    private static final String DATE_PARAM = "2027-01-16";
    private static final String INVALID_DATE_PARAM = "abc";
    private static final GymClassFilter NO_FILTER = new GymClassFilter(null, null, null);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GymClassService gymClassService;

    private GymClass gymClass;
    private GymClassType gymClassType;

    @BeforeEach
    void setUp() {
        gymClass = GymClass.create(CLASS_TYPE_ID, COACH, ROOM, START_TIME, CAPACITY, NOW);
        gymClassType = GymClassType.restore(CLASS_TYPE_ID, CLASS_TYPE_NAME, CLASS_TYPE_DESCRIPTION, GymClassLevel.BEGINNER, CLASS_TYPE_DURATION_MINUTES);
    }

    @Test
    void whenCreateValidGymClass_thenReturns201WithLocationAndId() throws Exception {
        when(gymClassService.createGymClass(any())).thenReturn(ID);

        mockMvc.perform(post("/classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/classes/" + VALID_UUID))
                .andExpect(jsonPath("$.id").value(VALID_UUID));
    }

    @Test
    void whenCreateGymClassWithEmptyClassTypeId_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(post("/classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_WITH_EMPTY_CLASS_TYPE_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void whenCreateGymClassWithInvalidClassTypeId_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(post("/classes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(REQUEST_WITH_INVALID_CLASS_TYPE_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void whenCreateGymClassWithUnknownClassType_thenReturns404ClassTypeNotFound() throws Exception {
        when(gymClassService.createGymClass(any())).thenThrow(GymClassTypeNotFoundException.class);

        mockMvc.perform(post("/classes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_REQUEST))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("CLASS_TYPE_NOT_FOUND"));
    }

    @Test
    void whenCreateGymClassWithEmptyCoach_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(post("/classes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(REQUEST_WITH_EMPTY_COACH))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void whenCreateGymClassWithEmptyRoom_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(post("/classes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(REQUEST_WITH_EMPTY_ROOM))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void whenCreateGymClassWithInvalidStartTime_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(post("/classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_WITH_INVALID_START_TIME))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void whenCreateGymClassWithInvalidCapacity_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(post("/classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_WITH_INVALID_CAPACITY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void whenCreateGymClassWithMalformedJson_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(post("/classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_WITH_MALFORMED_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void whenCreateGymClassWithClassInThePast_thenReturns400ClassInThePast() throws Exception {
        when(gymClassService.createGymClass(any())).thenThrow(ClassInThePastException.class);

        mockMvc.perform(post("/classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("CLASS_IN_THE_PAST"));
    }

    @Test
    void whenGetExistingGymClass_thenReturns200AndGymClassResponse() throws Exception {
        when(gymClassService.getGymClass(gymClass.getId())).thenReturn(new GymClassDetails(gymClass, gymClassType));

        mockMvc.perform(get("/classes/" + gymClass.getId().asString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(gymClass.getId().asString()))
                .andExpect(jsonPath("$.classType.id").value(CLASS_TYPE_UUID))
                .andExpect(jsonPath("$.classType.name").value(CLASS_TYPE_NAME))
                .andExpect(jsonPath("$.classType.level").value(LEVEL))
                .andExpect(jsonPath("$.classType.durationMinutes").value(CLASS_TYPE_DURATION_MINUTES))
                .andExpect(jsonPath("$.coach").value(COACH))
                .andExpect(jsonPath("$.room").value(ROOM))
                .andExpect(jsonPath("$.startTime").value(EXPECTED_START_TIME))
                .andExpect(jsonPath("$.capacity").value(CAPACITY.value()))
                .andExpect(jsonPath("$.spotsLeft").value(EXPECTED_SPOTS_LEFT))
                .andExpect(jsonPath("$.members").isEmpty());
    }

    @Test
    void whenGetUnknownGymClass_thenReturns404ClassNotFound() throws Exception {
        when(gymClassService.getGymClass(UNKNOWN_ID)).thenThrow(GymClassNotFoundException.class);

        mockMvc.perform(get("/classes/" + UNKNOWN_ID.asString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("CLASS_NOT_FOUND"));
    }

    @Test
    void whenGetGymClassWithInvalidId_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(get("/classes/" + INVALID_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void whenGetUpcomingGymClasses_thenReturns200AndGymClassSummaryResponses() throws Exception {
        GymClass laterGymClass = GymClass.create(
                CLASS_TYPE_ID, "Marc", ROOM, LocalDateTime.of(2027, 1, 16, 18, 0), new Capacity(8), NOW);
        when(gymClassService.getUpcomingClasses(NO_FILTER)).thenReturn(List.of(
                new GymClassDetails(gymClass, gymClassType),
                new GymClassDetails(laterGymClass, gymClassType)));

        mockMvc.perform(get("/classes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(gymClass.getId().asString()))
                .andExpect(jsonPath("$[0].classType.id").value(CLASS_TYPE_UUID))
                .andExpect(jsonPath("$[0].coach").value(COACH))
                .andExpect(jsonPath("$[0].room").value(ROOM))
                .andExpect(jsonPath("$[0].startTime").value(EXPECTED_START_TIME))
                .andExpect(jsonPath("$[0].capacity").value(CAPACITY.value()))
                .andExpect(jsonPath("$[0].spotsLeft").value(EXPECTED_SPOTS_LEFT))
                .andExpect(jsonPath("$[1].id").value(laterGymClass.getId().asString()))
                .andExpect(jsonPath("$[0].members").doesNotExist());
    }

    @Test
    void whenGetUpcomingGymClassesWithFilters_thenReturns200AndPassesFiltersToService() throws Exception {
        mockMvc.perform(get("/classes")
                .param("classTypeId", CLASS_TYPE_UUID)
                .param("coach", COACH)
                .param("date", DATE_PARAM))
                .andExpect(status().isOk());

        verify(gymClassService).getUpcomingClasses(new GymClassFilter(CLASS_TYPE_ID, COACH, START_TIME.toLocalDate()));
    }

    @Test
    void whenGetUpcomingGymClassesWithInvalidDate_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(get("/classes")
                .param("date", INVALID_DATE_PARAM))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void whenGetUpcomingGymClassesWithInvalidClassTypeId_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(get("/classes")
                .param("classTypeId", INVALID_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void whenGetUpcomingGymClassesWithEmptyCoach_thenReturns200AndPassesNoCoachFilter() throws Exception {
        mockMvc.perform(get("/classes")
                .param("coach", ""))
                .andExpect(status().isOk());

        verify(gymClassService).getUpcomingClasses(NO_FILTER);
    }

    @Test
    void whenCreateValidBooking_thenReturns201() throws Exception {
        mockMvc.perform(post("/classes/" + gymClass.getId().asString() + "/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BOOKING_REQUEST))
                .andExpect(status().isCreated());

        verify(gymClassService).bookGymClass(gymClass.getId(), EMAIL);
    }

    @Test
    void whenCreateBookingForUnknownGymClass_thenReturns404ClassNotFound() throws Exception {
        doThrow(GymClassNotFoundException.class).when(gymClassService).bookGymClass(UNKNOWN_ID, EMAIL);

        mockMvc.perform(post("/classes/" + UNKNOWN_ID.asString() + "/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BOOKING_REQUEST))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("CLASS_NOT_FOUND"));
    }

    @Test
    void whenCreateBookingForFullGymClass_thenReturns409ClassFull() throws Exception {
        doThrow(ClassFullException.class).when(gymClassService).bookGymClass(ID, EMAIL);

        mockMvc.perform(post("/classes/" + ID.asString() + "/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BOOKING_REQUEST))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("CLASS_FULL"));
    }

    @Test
    void whenCreateBookingForAlreadyBookedMember_thenReturns409AlreadyBooked() throws Exception {
        doThrow(AlreadyBookedException.class).when(gymClassService).bookGymClass(ID, EMAIL);

        mockMvc.perform(post("/classes/" + ID.asString() + "/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BOOKING_REQUEST))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("ALREADY_BOOKED"));
    }

    @Test
    void whenCreateBookingForAlreadyStartedGymClass_thenReturns409ClassAlreadyStarted() throws Exception {
        doThrow(ClassAlreadyStartedException.class).when(gymClassService).bookGymClass(ID, EMAIL);

        mockMvc.perform(post("/classes/" + ID.asString() + "/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BOOKING_REQUEST))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("CLASS_ALREADY_STARTED"));
    }

    @Test
    void whenCreateBookingWithInvalidEmail_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(post("/classes/" + ID.asString() + "/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BOOKING_REQUEST_WITH_INVALID_EMAIL))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));

        verify(gymClassService, never()).bookGymClass(any(), any());
    }

    @Test
    void whenCancelBooking_thenReturns204() throws Exception {
        mockMvc.perform(delete("/classes/" + ID.asString() + "/bookings/" + EMAIL.value()))
                .andExpect(status().isNoContent());
        verify(gymClassService).cancelBooking(ID, EMAIL);
    }

    @Test
    void whenCancelBookingForUnknownGymClass_thenReturns404ClassNotFound() throws Exception {
        doThrow(GymClassNotFoundException.class).when(gymClassService).cancelBooking(UNKNOWN_ID, EMAIL);

        mockMvc.perform(delete("/classes/" + UNKNOWN_ID.asString() + "/bookings/" + EMAIL.value()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("CLASS_NOT_FOUND"));
    }

    @Test
    void whenCancelBookingWithInvalidEmail_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(delete("/classes/" + ID.asString() + "/bookings/" + INVALID_EMAIL))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }
}
