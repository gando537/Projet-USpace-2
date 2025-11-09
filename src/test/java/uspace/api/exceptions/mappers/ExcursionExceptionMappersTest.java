package uspace.api.exceptions.mappers;

import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import uspace.api.exceptions.ErrorResponse;
import uspace.domain.cruise.itinerary.exceptions.PlanetNotFoundException;
import uspace.domain.cruise.itinerary.planet.excursion.exceptions.ExcursionAlreadyExistsException;
import uspace.domain.cruise.itinerary.planet.excursion.exceptions.InvalidExcursionException;

import static org.junit.jupiter.api.Assertions.*;

class ExcursionExceptionMappersTest {

    @Test
    void planetNotFoundMapsTo404() {
        Response r = new PlanetNotFoundExceptionMapper().toResponse(new PlanetNotFoundException());
        assertEquals(404, r.getStatus());
        ErrorResponse body = (ErrorResponse) r.getEntity();
        assertEquals("PLANET_NOT_FOUND", body.error);
    }

    @Test
    void alreadyExistsMapsTo400() {
        Response r = new ExcursionAlreadyExistsExceptionMapper().toResponse(new ExcursionAlreadyExistsException());
        assertEquals(400, r.getStatus());
        ErrorResponse body = (ErrorResponse) r.getEntity();
        assertEquals("EXCURSION_ALREADY_EXISTS", body.error);
    }

    @Test
    void invalidExcursionMapsTo400() {
        Response r = new InvalidExcursionExceptionMapper().toResponse(new InvalidExcursionException());
        assertEquals(400, r.getStatus());
        ErrorResponse body = (ErrorResponse) r.getEntity();
        assertEquals("INVALID_EXCURSION", body.error);
    }
}
