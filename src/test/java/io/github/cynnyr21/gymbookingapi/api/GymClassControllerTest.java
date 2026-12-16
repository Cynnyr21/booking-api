package io.github.cynnyr21.gymbookingapi.api;

import io.github.cynnyr21.gymbookingapi.api.assembler.GymClassAssembler;
import io.github.cynnyr21.gymbookingapi.application.GymClassService;
import io.github.cynnyr21.gymbookingapi.domain.ClassInThePastException;
import io.github.cynnyr21.gymbookingapi.domain.GymClassId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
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
            {"name":"Morning Yoga","coach":"Sarah","startTime":"2027-01-16T09:00","capacity":12}
            """;
    private static final String REQUEST_WITH_EMPTY_NAME = """
            {"name":"","coach":"Sarah","startTime":"2027-01-16T09:00","capacity":12}
            """;
    private static final String REQUEST_WITH_INVALID_START_TIME = """
            {"name":"Morning Yoga","coach":"Sarah","startTime":"123","capacity":12}
            """;
    private static final String REQUEST_WITH_INVALID_CAPACITY = """
            {"name":"Morning Yoga","coach":"Sarah","startTime":"2027-01-16T09:00","capacity":0}
            """;
    private static final String REQUEST_WITH_MALFORMED_JSON = """
            {"name"
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GymClassService gymClassService;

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
    void whenCreateGymClassWithEmptyName_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(post("/classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_WITH_EMPTY_NAME))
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
}
