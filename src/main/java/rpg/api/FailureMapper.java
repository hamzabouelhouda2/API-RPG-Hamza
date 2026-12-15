package rpg.api;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import rpg.shared.Failure;

public class FailureMapper implements ExceptionMapper<Failure> {
    public record ErrorBody(String error, String description) {}

    @Override
    public Response toResponse(Failure failure) {
        // quel code http retourner selon l'erreur
        int status = switch (failure.code) {
            case INVALID_REQUEST -> 400;
            case NOT_AUTHENTICATED, INVALID_CREDENTIALS -> 401;
            case FORBIDDEN, NOT_HOST -> 403;
            case PLAYER_NOT_FOUND, HERO_NOT_FOUND, PLAYER_NOT_IN_LOBBY, LOBBY_NOT_FOUND -> 404;
            case PASSWORD_TOO_SHORT, INVALID_HERO_NAME, INVALID_ABILITY_SCORE -> 422;
            default -> 409;
        };
        return Response.status(status).type("application/json")
                .entity(new ErrorBody(failure.code.name(), failure.getMessage())).build();
    }
}
