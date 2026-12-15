package rpg.player.api;

import jakarta.ws.rs.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import rpg.player.api.dto.*;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import rpg.api.*;
import rpg.player.application.PlayerService;

@Path("/")
@Produces("application/json")
public class PlayerResource {
    private final PlayerService players;
    private final Auth auth;

    public PlayerResource(PlayerService players, Auth auth) {
        this.players = players;
        this.auth = auth;
    }

    @POST @Path("players") @Consumes("application/json")
    public Response register(@NotNull @Valid RegisterRequest body) {
        var profile = players.register(body.pseudonym(), body.email(), body.password());
        return Response.created(URI.create("/players/" + profile.id())).entity(profile).build();
    }

    @POST @Path("sessions") @Consumes("application/json")
    public Response login(@NotNull @Valid LoginRequest body) {
        var session = players.login(body.email(), body.password());
        return Response.status(201).entity(session).build();
    }

    @GET @Path("players/{id}")
    public PlayerService.Profile profile(@HeaderParam("Authorization") String header, @PathParam("id") String id) {
        return players.profile(auth.actor(header), id);
    }
}
