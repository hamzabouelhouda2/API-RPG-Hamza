package rpg.hero.api;

import jakarta.ws.rs.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import rpg.hero.api.dto.*;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import java.util.ArrayList;
import rpg.api.*;
import rpg.hero.application.HeroService;
import rpg.hero.domain.*;

@Path("/heroes")
@Produces("application/json")
public class HeroResource {
    private final HeroService heroes;
    private final Auth auth;

    public HeroResource(HeroService heroes, Auth auth) {
        this.heroes = heroes;
        this.auth = auth;
    }

    @POST @Consumes("application/json")
    public Response create(@HeaderParam("Authorization") String header, @NotNull @Valid CreateHeroRequest body) {
        String actor = auth.actor(header);
        var stats = body.abilities();
        var scores = new Hero.Scores(stats.strength(), stats.dexterity(), stats.constitution(),
                stats.intelligence(), stats.wisdom(), stats.charisma());
        Hero hero = heroes.create(actor, body.name(), body.species(), body.heroClass(), scores);
        return Response.created(URI.create("/heroes/" + hero.id())).entity(HeroMapper.initialSheet(hero)).build();
    }

    @GET
    public List<HeroMapper.Summary> list(@HeaderParam("Authorization") String header) {
        List<HeroMapper.Summary> result = new ArrayList<>();
        String actor = auth.actor(header);
        for (Hero hero : heroes.list(actor)) {
            // juste le resume ici, pas toute la fiche
            result.add(HeroMapper.summary(hero));
        }
        return result;
    }
}
