package uspace.api.cruise.planet.excursion;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import uspace.application.cruise.planet.dtos.ExcursionDto;
import uspace.application.cruise.planet.excursion.ExcursionService;

@Path("/cruises/{cruiseId}/planets/{planetName}/excursions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ExcursionResource {

    private final ExcursionService excursionService;
    private final ExcursionDtoValidator excursionDtoValidator;

    @Inject
    public ExcursionResource(ExcursionService excursionService, ExcursionDtoValidator excursionDtoValidator) {
        this.excursionService = excursionService;
        this.excursionDtoValidator = excursionDtoValidator;
    }

    @POST
    public Response addExcursion(@PathParam("cruiseId") String cruiseId,
                                 @PathParam("planetName") String planetName,
                                 ExcursionDto excursionDto) {
        excursionDtoValidator.validate(excursionDto);
        excursionService.addExcursion(cruiseId, planetName, excursionDto);
        return Response.status(Response.Status.CREATED).build();
    }
}
