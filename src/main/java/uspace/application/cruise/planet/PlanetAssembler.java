package uspace.application.cruise.planet;

import jakarta.inject.Inject;
import uspace.application.cruise.planet.dtos.ExcursionDto;
import uspace.application.cruise.planet.dtos.PlanetDto;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.itinerary.planet.Planet;
import uspace.domain.cruise.itinerary.planet.PlanetName;

import java.time.LocalDateTime;
import java.util.List;

public class PlanetAssembler {

    private final ExcursionAssembler excursionAssembler;

    @Inject
    public PlanetAssembler(ExcursionAssembler excursionAssembler) {
        this.excursionAssembler = excursionAssembler;
    }

    public PlanetAssembler() {
        this(new ExcursionAssembler());
    }

    public PlanetDto toDto(Planet planet) {
        List<ExcursionDto> excursionDtos = planet.getExcursions()
                .stream().map(excursionAssembler::toDto).toList();

        return new PlanetDto(
                planet.getName().toString(),
                planet.getArrivalDate().toString(),
                planet.getDepartureDate().toString(),
                excursionDtos
        );
    }

    public Planet toPlanet(String name, LocalDateTime arrivalLocalDateTime, LocalDateTime departureLocalDateTime) {
        PlanetName planetName = new PlanetName(name);
        CruiseDateTime arrivalDateTime = new CruiseDateTime(arrivalLocalDateTime);
        CruiseDateTime departureDateTime = new CruiseDateTime(departureLocalDateTime);
        return new Planet(planetName, arrivalDateTime, departureDateTime);
    }
}
