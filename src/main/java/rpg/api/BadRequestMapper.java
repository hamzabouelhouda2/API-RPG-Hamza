package rpg.api;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

public class BadRequestMapper implements ExceptionMapper<BadRequestException> {
    public Response toResponse(BadRequestException error) {
        return Response.status(400).type("application/json")
                .entity(new FailureMapper.ErrorBody("INVALID_REQUEST", "Champ absent ou format invalide.")).build();
    }
}
