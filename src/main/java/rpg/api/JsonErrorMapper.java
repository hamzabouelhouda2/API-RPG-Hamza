package rpg.api;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

public class JsonErrorMapper implements ExceptionMapper<ProcessingException> {
    public Response toResponse(ProcessingException error) {
        if (!(error.getCause() instanceof jakarta.json.bind.JsonbException)) {
            return Response.serverError().build();
        }
        return Response.status(400).type("application/json")
                .entity(new FailureMapper.ErrorBody("INVALID_REQUEST", "Champ absent ou format invalide.")).build();
    }
}
