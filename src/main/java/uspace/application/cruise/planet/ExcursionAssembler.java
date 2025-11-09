package uspace.application.cruise.planet;

import uspace.application.cruise.planet.dtos.ExcursionDto;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.itinerary.planet.excursion.Excursion;
import uspace.domain.cruise.itinerary.planet.excursion.ExcursionName;

import java.time.LocalDateTime;

public class ExcursionAssembler {

    public Excursion toExcursion(String name, String description,
                                 LocalDateTime startLocalDateTime, int duration, int capacity) {
        return new Excursion(
                new ExcursionName(name),
                description,
                new CruiseDateTime(startLocalDateTime),
                duration,
                capacity
        );
    }

    public ExcursionDto toDto(Excursion excursion) {
        return new ExcursionDto(
                excursion.getName().toString(),
                excursion.getDescription(),
                excursion.getStartDateTime().toString(),
                excursion.getDurationHours(),
                excursion.getCapacity()
        );
    }
}
