package uspace.api.cruise.planet.excursion;

import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import uspace.application.cruise.planet.excursion.ExcursionService;
import uspace.application.cruise.planet.dtos.ExcursionDto;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExcursionResourceTest {

    private static final String CRUISE_ID = "ANY_CRUISE_ID";
    private static final String PLANET_NAME = "Mars";

    @Mock private ExcursionService service;
    @Mock private ExcursionDtoValidator validator;

    private ExcursionResource resource;

    @BeforeEach
    void setUp() {
        resource = new ExcursionResource(service, validator);
    }

    @Test
    void whenPostExcursion_thenValidateDtoAndCallService_then201() {
        ExcursionDto dto = new ExcursionDto("X", "Y", "2085-01-27T12:00", 2, 10);

        Response resp = resource.addExcursion(CRUISE_ID, PLANET_NAME, dto);

        verify(validator).validate(dto);

        ArgumentCaptor<String> cruiseIdCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> planetNameCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<ExcursionDto> dtoCaptor = ArgumentCaptor.forClass(ExcursionDto.class);

        // Tous les arguments sont des matchers (captors)
        verify(service).addExcursion(cruiseIdCaptor.capture(), planetNameCaptor.capture(), dtoCaptor.capture());

        assertEquals(CRUISE_ID, cruiseIdCaptor.getValue());
        assertEquals(PLANET_NAME, planetNameCaptor.getValue());
        assertEquals(dto, dtoCaptor.getValue());
        assertEquals(201, resp.getStatus());
    }

}
