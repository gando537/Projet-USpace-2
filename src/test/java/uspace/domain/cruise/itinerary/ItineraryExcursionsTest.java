package uspace.domain.cruise.itinerary;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.itinerary.planet.Planet;
import uspace.domain.cruise.itinerary.planet.PlanetName;
import uspace.domain.cruise.itinerary.exceptions.PlanetNotFoundException;
import uspace.domain.cruise.itinerary.planet.excursion.Excursion;
import uspace.domain.cruise.itinerary.planet.excursion.ExcursionName;
import uspace.domain.cruise.itinerary.planet.excursion.exceptions.ExcursionAlreadyExistsException;
import uspace.domain.cruise.itinerary.planet.excursion.exceptions.InvalidExcursionException;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ItineraryExcursionsTest {

    private Itinerary itinerary;
    private Planet mars;

    @BeforeEach
    void setUp() {
        mars = new Planet(
                new PlanetName("Mars"),
                new CruiseDateTime(LocalDateTime.of(2085,1,26,12,0)),
                new CruiseDateTime(LocalDateTime.of(2085,1,30,12,0))
        );
        itinerary = new Itinerary(new ItineraryId(), new ArrayList<>(java.util.List.of(mars)), 3);
    }

    @Test
    void givenUnknownPlanet_whenAddExcursion_thenPlanetNotFound() {
        Excursion e = new Excursion(new ExcursionName("E1"),"d",
                new CruiseDateTime(LocalDateTime.of(2085,1,27,12,0)),2,10);

        assertThrows(PlanetNotFoundException.class,
                () -> itinerary.addExcursionToPlanet(new PlanetName("Jupiter"), e));
    }

    @Test
    void givenDuplicateExcursionNameOnSamePlanet_whenAddExcursion_thenExcursionAlreadyExists() {
        Excursion e1 = new Excursion(new ExcursionName("E1"),"d",
                new CruiseDateTime(LocalDateTime.of(2085,1,27,12,0)),2,10);
        Excursion e2 = new Excursion(new ExcursionName("E1"),"d2",
                new CruiseDateTime(LocalDateTime.of(2085,1,28,12,0)),2,10);
        itinerary.addExcursionToPlanet(mars.getName(), e1);

        assertThrows(ExcursionAlreadyExistsException.class,
                () -> itinerary.addExcursionToPlanet(mars.getName(), e2));
    }

    @Test
    void givenStartBeforeArrival_whenAddExcursion_thenInvalidExcursion() {
        Excursion e = new Excursion(new ExcursionName("E1"),"d",
                new CruiseDateTime(LocalDateTime.of(2085,1,25,12,0)),2,10);

        assertThrows(InvalidExcursionException.class,
                () -> itinerary.addExcursionToPlanet(mars.getName(), e));
    }

    @Test
    void givenEndAfterPlanetDeparture_whenAddExcursion_thenInvalidExcursion() {
        Excursion e = new Excursion(new ExcursionName("E1"),"d",
                new CruiseDateTime(LocalDateTime.of(2085,1,30,11,0)), 2, 10); // finit à 13:00 > 12:00

        assertThrows(InvalidExcursionException.class,
                () -> itinerary.addExcursionToPlanet(mars.getName(), e));
    }

    @Test
    void givenValidExcursion_whenAddExcursion_thenAdded() {
        Excursion e = new Excursion(new ExcursionName("E1"),"d",
                new CruiseDateTime(LocalDateTime.of(2085,1,27,12,0)),2,10);

        itinerary.addExcursionToPlanet(mars.getName(), e);

        assertTrue(mars.getExcursions().stream().anyMatch(x -> x.getName().equals(e.getName())) );
    }
}
