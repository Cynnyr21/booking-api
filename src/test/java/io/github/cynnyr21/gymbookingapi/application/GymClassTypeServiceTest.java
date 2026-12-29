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

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GymClassTypeServiceTest {
    private static final String NAME = "Yoga";
    private static final String DESCRIPTION = "A gentle class to improve flexibility.";
    private static final int DURATION_MINUTES = 30;
    private static final CreateGymClassTypeCommand COMMAND = new CreateGymClassTypeCommand(NAME, DESCRIPTION, GymClassLevel.BEGINNER, DURATION_MINUTES);
    @Mock private GymClassTypeRepository gymClassTypeRepository;

    private GymClassTypeService gymClassTypeService;
    private GymClassType gymClassType;

    @BeforeEach
    void setUp() {
        gymClassTypeService = new GymClassTypeService(gymClassTypeRepository);
        gymClassType = GymClassType.create(NAME, DESCRIPTION, GymClassLevel.BEGINNER, DURATION_MINUTES);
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

    @Test
    void whenGetGymClassTypes_thenReturnsAllSavedGymClassTypes() {
        GymClassType gymClassType1 = GymClassType.create(NAME, DESCRIPTION, GymClassLevel.BEGINNER, DURATION_MINUTES);
        GymClassType gymClassType2 = GymClassType.create(NAME, DESCRIPTION, GymClassLevel.ADVANCED, DURATION_MINUTES);
        when(gymClassTypeRepository.findAll()).thenReturn(List.of(gymClassType1, gymClassType2));

        List<GymClassType> foundGymClassTypes = gymClassTypeService.getGymClassTypes();

        assertEquals(List.of(gymClassType1, gymClassType2), foundGymClassTypes);
    }

    @Test
    void whenGetExistingGymClassType_thenReturnsIt() {
        when(gymClassTypeRepository.findById(gymClassType.getId())).thenReturn(gymClassType);

        GymClassType gymClassTypeFound = gymClassTypeService.getGymClassType(gymClassType.getId());

        assertEquals(gymClassType, gymClassTypeFound);
    }
}