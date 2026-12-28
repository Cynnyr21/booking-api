package io.github.cynnyr21.gymbookingapi.application;

import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassLevel;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassType;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeId;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class GymClassTypeServiceTest {
    private static final String NAME = "Yoga";
    private static final String DESCRIPTION = "A gentle class to improve flexibility.";
    private static final int DURATION_MINUTES = 30;
    private static final CreateGymClassTypeCommand COMMAND = new CreateGymClassTypeCommand(NAME, DESCRIPTION, GymClassLevel.BEGINNER, DURATION_MINUTES);
    @Mock private GymClassTypeRepository gymClassTypeRepository;

    private GymClassTypeService gymClassTypeService;

    @BeforeEach
    void setUp() {
        gymClassTypeService = new GymClassTypeService(gymClassTypeRepository);
    }

    @Test
    void whenCreateGymClassType_thenSavesItInRepository() {
        gymClassTypeService.createGymClassType(COMMAND);

        verify(gymClassTypeRepository).save(any(GymClassType.class));
    }

    @Test
    void whenCreateGymClassType_thenReturnsIdOfSavedGymClassType() {
        GymClassTypeId id = gymClassTypeService.createGymClassType(COMMAND);

        ArgumentCaptor<GymClassType> captor = ArgumentCaptor.forClass(GymClassType.class);
        verify(gymClassTypeRepository).save(captor.capture());
        GymClassType saved = captor.getValue();
        assertEquals(id, saved.getId());
    }
}