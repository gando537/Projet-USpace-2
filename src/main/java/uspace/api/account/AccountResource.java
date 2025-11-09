package uspace.api.account;


import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import uspace.application.account.AccountService;
import uspace.application.account.dtos.AccountDto;

@Path("/accounts")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AccountResource {

    private final AccountService accountService;
    private final AccountDtoValidator validator;

    @Inject
    public AccountResource(AccountService accountService, AccountDtoValidator accountDtoValidator) {
        this.accountService = accountService;
        this.validator = accountDtoValidator;
    }

    @POST
    public Response create(AccountDto dto){
        validator.validate(dto);
        accountService.create(dto);
        return Response.status(Response.Status.CREATED)
                .header("Location", "/accounts/" + dto.username)
                .build();
    }

    // Optionnel mais pratique: endpoint pour lier une réservation existante
    @POST
    @Path("/{username}/bookings/{bookingId}")
    public Response linkBooking(@PathParam("username") String username, @PathParam("bookingId") String bookingId) {
        accountService.linkBooking(username, bookingId);
        return Response.status(Response.Status.NO_CONTENT).build();
    }

    @GET
    @Path("/{username}")
    public Response get(@PathParam("username") String username) {
        AccountDto dto = accountService.get(username);
        return Response.ok(dto).build();
    }
}
