package uspace.api.exceptions.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import uspace.api.exceptions.ErrorResponse;
import uspace.domain.cruise.itinerary.exceptions.PlanetNotFoundException;

@Provider
public class PlanetNotFoundExceptionMapper implements ExceptionMapper<PlanetNotFoundException> {
    @Override
    public Response toResponse(PlanetNotFoundException ex) {
        return Response.status(404).entity(new ErrorResponse("PLANET_NOT_FOUND", ex.getMessage())).build();
    }
}
