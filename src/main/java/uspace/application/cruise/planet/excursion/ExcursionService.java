package uspace.application.cruise.planet.excursion;

import jakarta.inject.Inject;
import uspace.application.cruise.planet.ExcursionAssembler;
import uspace.application.cruise.planet.dtos.ExcursionDto;
import uspace.application.utils.dateTimeParser.LocalDateTimeParser;
import uspace.domain.cruise.Cruise;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.CruiseRepository;
import uspace.domain.cruise.exceptions.CruiseNotFoundException;
import uspace.domain.cruise.itinerary.planet.PlanetName;
import uspace.domain.cruise.itinerary.planet.excursion.Excursion;

import java.time.LocalDateTime;

public class ExcursionService {

    private final CruiseRepository cruiseRepository;
    private final LocalDateTimeParser localDateTimeParser;
    private final ExcursionAssembler excursionAssembler;

    @Inject
    public ExcursionService(CruiseRepository cruiseRepository,
                            LocalDateTimeParser localDateTimeParser,
                            ExcursionAssembler excursionAssembler) {
        this.cruiseRepository = cruiseRepository;
        this.localDateTimeParser = localDateTimeParser;
        this.excursionAssembler = excursionAssembler;
    }

    public void addExcursion(String cruiseId, String planetNameStr, ExcursionDto excursionDto) {
        Cruise cruise = cruiseRepository.findById(new CruiseId(cruiseId));
        if (cruise == null) throw new CruiseNotFoundException();

        LocalDateTime startLocalDateTime = localDateTimeParser.parse(excursionDto.startDateTime);
        Excursion excursion = excursionAssembler.toExcursion(
                excursionDto.name,
                excursionDto.description,
                startLocalDateTime,
                excursionDto.duration,
                excursionDto.capacity
        );

        cruise.addExcursionToPlanet(new PlanetName(planetNameStr), excursion);
        cruiseRepository.save(cruise);
    }
}
