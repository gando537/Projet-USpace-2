package uspace.api.exceptions.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import uspace.api.exceptions.ErrorResponse;
import uspace.domain.account.exceptions.UsernameAlreadyExistsException;

@Provider
public class UsernameAlreadyExistsExceptionMapper implements ExceptionMapper<UsernameAlreadyExistsException> {

    @Override
    public Response toResponse(UsernameAlreadyExistsException e) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErrorResponse("USERNAME_ALREADY_EXISTS", e.getMessage()))
                .build();
    }
}
