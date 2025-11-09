package uspace.api.cruise.planet.excursion;

import uspace.application.cruise.planet.dtos.ExcursionDto;
import uspace.domain.exceptions.InvalidParameterException;
import uspace.domain.exceptions.MissingParameterException;

public class ExcursionDtoValidator {

    public void validate(ExcursionDto dto) {
        if (dto == null) throw new MissingParameterException("body");

        if (isBlank(dto.name))         throw new MissingParameterException("name");
        if (isBlank(dto.description))  throw new MissingParameterException("description");
        if (isBlank(dto.startDateTime))throw new MissingParameterException("startDateTime");

        if (dto.duration == null)      throw new MissingParameterException("duration");
        if (dto.capacity == null)      throw new MissingParameterException("capacity");

        if (dto.duration <= 0) throw new InvalidParameterException("Excursion duration must be greater than 0.");
        if (dto.capacity <= 0) throw new InvalidParameterException("Excursion capacity must be greater than 0.");
    }

    private boolean isBlank(String s){ return s == null || s.isBlank(); }

}
