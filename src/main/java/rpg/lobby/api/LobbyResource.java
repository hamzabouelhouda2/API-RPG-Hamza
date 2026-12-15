package rpg.lobby.api;

import jakarta.ws.rs.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import rpg.lobby.api.dto.*;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import rpg.api.*;
import rpg.lobby.application.LobbyService;
import rpg.lobby.application.LobbyService.*;

@Path("/lobbies")
@Produces("application/json")
public class LobbyResource {
    private final LobbyService lobbies;
    private final Auth auth;

    public LobbyResource(LobbyService lobbies, Auth auth) {
        this.lobbies = lobbies;
        this.auth = auth;
    }

    @POST
    public Response create(@HeaderParam("Authorization") String header) {
        String actor = auth.actor(header);
        Detail lobby = lobbies.create(actor, auth.pseudonym(actor));
        return Response.created(URI.create("/lobbies/" + lobby.id())).entity(lobby).build();
    }

    @GET
    public List<Summary> list(@HeaderParam("Authorization") String header) {
        auth.actor(header);
        return lobbies.list();
    }

    @GET @Path("{id}")
    public Detail detail(@HeaderParam("Authorization") String header, @PathParam("id") String id) {
        auth.actor(header);
        return lobbies.detail(id);
    }

    @POST @Path("{id}/players")
    public Response join(@HeaderParam("Authorization") String header, @PathParam("id") String id) {
        String actor = auth.actor(header);
        Detail lobby = lobbies.join(id, actor, auth.pseudonym(actor));
        return Response.created(URI.create("/lobbies/" + id + "/players/" + actor)).entity(lobby).build();
    }

    @DELETE @Path("{id}/players/{playerId}")
    public Response leave(@HeaderParam("Authorization") String header, @PathParam("id") String id,
                          @PathParam("playerId") String playerId) {
        lobbies.leave(id, auth.actor(header), playerId);
        // rien a retourner quand le joueur quitte
        return Response.noContent().build();
    }

    @PUT @Path("{id}/players/{playerId}/hero") @Consumes("application/json")
    public Detail select(@HeaderParam("Authorization") String header, @PathParam("id") String id,
                         @PathParam("playerId") String playerId, @NotNull @Valid SelectHeroRequest body) {
        String actor = auth.actor(header);
        return lobbies.select(id, actor, playerId, body.heroId());
    }

    @POST @Path("{id}/game")
    public Response start(@HeaderParam("Authorization") String header, @PathParam("id") String id) {
        var game = lobbies.start(id, auth.actor(header));
        return Response.created(URI.create("/games/" + game.id())).entity(game).build();
    }
}
