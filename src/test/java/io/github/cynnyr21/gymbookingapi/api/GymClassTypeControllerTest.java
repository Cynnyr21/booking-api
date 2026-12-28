package io.github.cynnyr21.gymbookingapi.api;

import io.github.cynnyr21.gymbookingapi.api.assembler.GymClassTypeAssembler;
import io.github.cynnyr21.gymbookingapi.application.GymClassTypeService;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.InvalidDurationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GymClassTypeController.class)
@Import(GymClassTypeAssembler.class)
class GymClassTypeControllerTest {
    private static final String VALID_UUID = "3f2b8c1e-7a4d-4e9b-9c6a-2d5f8e1b4a70";
    private static final GymClassTypeId ID = new GymClassTypeId(UUID.fromString(VALID_UUID));
    private static final String VALID_REQUEST = """
            {"name":"Yoga","description":"A gentle class to improve flexibility.","level":"BEGINNER","durationMinutes":60}
            """;
    private static final String REQUEST_WITH_EMPTY_NAME = """
            {"name":"","description":"A gentle class to improve flexibility.","level":"BEGINNER","durationMinutes":60}
            """;
    private static final String REQUEST_WITH_EMPTY_DESCRIPTION = """
            {"name":"Yoga","description":"","level":"BEGINNER","durationMinutes":60}
            """;
    private static final String REQUEST_WITH_EMPTY_LEVEL = """
            {"name":"Yoga","description":"A gentle class to improve flexibility.","level":"","durationMinutes":60}
            """;
    private static final String REQUEST_WITH_UNKNOWN_LEVEL = """
            {"name":"Yoga","description":"A gentle class to improve flexibility.","level":"EXPERT","durationMinutes":60}
            """;
    private static final String REQUEST_WITH_DURATION_BELOW_MINIMUM = """
            {"name":"Yoga","description":"A gentle class to improve flexibility.","level":"BEGINNER","durationMinutes":29}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GymClassTypeService gymClassTypeService;

    @Test
    void whenCreateValidGymClassType_thenReturns201WithLocationAndId() throws Exception {
        when(gymClassTypeService.createGymClassType(any())).thenReturn(ID);

        mockMvc.perform(post("/class-types")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/class-types/" + VALID_UUID))
                .andExpect(jsonPath("$.id").value(VALID_UUID));
    }

    @Test
    void whenCreateGymClassTypeWithEmptyName_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(post("/class-types")
                .contentType(MediaType.APPLICATION_JSON)
                .content(REQUEST_WITH_EMPTY_NAME))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void whenCreateGymClassTypeWithEmptyDescription_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(post("/class-types")
                .contentType(MediaType.APPLICATION_JSON)
                .content(REQUEST_WITH_EMPTY_DESCRIPTION))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void whenCreateGymClassTypeWithEmptyLevel_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(post("/class-types")
                .contentType(MediaType.APPLICATION_JSON)
                .content(REQUEST_WITH_EMPTY_LEVEL))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }
    
    @Test
    void whenCreateGymClassTypeWithUnknownLevel_thenReturns400InvalidRequest() throws Exception {
        mockMvc.perform(post("/class-types")
                .contentType(MediaType.APPLICATION_JSON)
                .content(REQUEST_WITH_UNKNOWN_LEVEL))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void whenCreateGymClassTypeWithDurationBelowMinimum_thenReturns400InvalidRequest() throws Exception {
        when(gymClassTypeService.createGymClassType(any())).thenThrow(InvalidDurationException.class);

        mockMvc.perform(post("/class-types")
                .contentType(MediaType.APPLICATION_JSON)
                .content(REQUEST_WITH_DURATION_BELOW_MINIMUM))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }
}
