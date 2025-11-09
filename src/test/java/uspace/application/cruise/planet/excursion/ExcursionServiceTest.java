package uspace.application.cruise.planet.excursion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import uspace.application.cruise.planet.ExcursionAssembler;
import uspace.application.cruise.planet.dtos.ExcursionDto;
import uspace.application.utils.dateTimeParser.LocalDateTimeParser;
import uspace.domain.cruise.*;
import uspace.domain.cruise.itinerary.planet.PlanetName;
import uspace.domain.cruise.itinerary.planet.excursion.Excursion;

import java.time.LocalDateTime;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExcursionServiceTest {

    private static final String CRUISE_ID = "CRUISE_X";
    private static final String PLANET = "Mars";
    private static final String START = "2085-01-27T12:00";
    private static final LocalDateTime START_LDT = LocalDateTime.of(2085,1,27,12,0);

    @Mock private CruiseRepository cruiseRepository;
    @Mock private LocalDateTimeParser parser;
    @Mock private ExcursionAssembler excursionAssembler;
    @Mock private Cruise cruise;

    private ExcursionService service;

    @BeforeEach
    void setUp() {
        service = new ExcursionService(cruiseRepository, parser, excursionAssembler);
    }

    @Test
    void givenExistingCruise_whenAddExcursion_thenParseAssembleDelegateAndSave() {
        ExcursionDto dto = new ExcursionDto("E1","desc", START, 2, 10);
        when(cruiseRepository.findById(new CruiseId(CRUISE_ID))).thenReturn(cruise);
        when(parser.parse(START)).thenReturn(START_LDT);
        Excursion assembled = mock(Excursion.class);
        when(excursionAssembler.toExcursion(eq(dto.name),
                eq(dto.description),
                eq(START_LDT),
                eq(dto.duration),
                eq(dto.capacity))).thenReturn(assembled);

        service.addExcursion(CRUISE_ID, PLANET, dto);

        verify(cruise).addExcursionToPlanet(new PlanetName(PLANET), assembled);
        verify(cruiseRepository).save(cruise);
    }
}