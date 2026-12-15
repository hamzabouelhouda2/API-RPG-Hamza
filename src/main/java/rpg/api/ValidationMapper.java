package rpg.api;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

public class ValidationMapper implements ExceptionMapper<ConstraintViolationException> {
    public Response toResponse(ConstraintViolationException error) {
        return Response.status(400).type("application/json")
                .entity(new FailureMapper.ErrorBody("INVALID_REQUEST", "Champ absent ou format invalide.")).build();
    }
}
