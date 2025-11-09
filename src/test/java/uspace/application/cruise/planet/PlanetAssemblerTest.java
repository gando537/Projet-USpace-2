package uspace.application.cruise.planet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uspace.application.cruise.planet.dtos.PlanetDto;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.itinerary.planet.Planet;
import uspace.domain.cruise.itinerary.planet.PlanetName;
import uspace.domain.cruise.itinerary.planet.excursion.Excursion;
import uspace.domain.cruise.itinerary.planet.excursion.ExcursionName;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PlanetAssemblerTest {
    private static final String ANY_PLANET_NAME_STR = "ANY_PLANET_NAME";
    private static final PlanetName ANY_PLANET_NAME = new PlanetName(ANY_PLANET_NAME_STR);
    private static final LocalDateTime ANY_ARRIVAL_LOCAL_DATE_TIME = LocalDateTime.of(2084, 4, 8, 12, 30);
    private static final LocalDateTime ANY_DEPARTURE_LOCAL_DATE_TIME = LocalDateTime.of(2084, 6, 8, 13, 30);
    private static final CruiseDateTime ANY_ARRIVAL_DATE_TIME = new CruiseDateTime(ANY_ARRIVAL_LOCAL_DATE_TIME);
    private static final CruiseDateTime ANY_DEPARTURE_DATE_TIME = new CruiseDateTime(ANY_DEPARTURE_LOCAL_DATE_TIME);

    private PlanetAssembler planetAssembler;

    @BeforeEach
    void createPlanetAssembler() {
        planetAssembler = new PlanetAssembler();
    }

    @Test
    void whenToPlanet_thenConvertPlanetDtoToPlanet() {
        Planet planet = planetAssembler.toPlanet(ANY_PLANET_NAME_STR, ANY_ARRIVAL_LOCAL_DATE_TIME, ANY_DEPARTURE_LOCAL_DATE_TIME);

        assertEquals(ANY_PLANET_NAME, planet.getName());
        assertEquals(ANY_ARRIVAL_DATE_TIME, planet.getArrivalDate());
        assertEquals(ANY_DEPARTURE_DATE_TIME, planet.getDepartureDate());
    }

    @Test
    void whenToDto_thenExcursionsAreProjected() {
        Planet planet = new Planet(
                new PlanetName("Mars"),
                new CruiseDateTime(LocalDateTime.of(2085,1,26,12,0)),
                new CruiseDateTime(LocalDateTime.of(2085,1,30,12,0)));

        planet.addExcursion(new Excursion(new ExcursionName("E1"),"d",
                new CruiseDateTime(LocalDateTime.of(2085,1,27,12,0)), 2, 10));
        planet.addExcursion(new Excursion(new ExcursionName("E2"),"d2",
                new CruiseDateTime(LocalDateTime.of(2085,1,28,10,0)), 3, 8));

        PlanetDto dto = planetAssembler.toDto(planet);

        assertNotNull(dto.excursions);
        assertEquals(2, dto.excursions.size());
        assertEquals("E1", dto.excursions.get(0).name);
        assertEquals(2, dto.excursions.get(0).duration);
        assertEquals(10, dto.excursions.get(0).capacity);
    }
}