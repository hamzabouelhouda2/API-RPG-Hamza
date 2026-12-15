package rpg.config;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;
import jakarta.ws.rs.ext.ContextResolver;
import org.glassfish.jersey.server.ServerProperties;
import org.glassfish.jersey.server.ResourceConfig;
import rpg.api.*;
import rpg.player.api.PlayerResource;
import rpg.player.application.PlayerService;
import rpg.player.infrastructure.*;
import rpg.hero.api.HeroResource;
import rpg.hero.application.HeroService;
import rpg.hero.infrastructure.InMemoryHeroRepository;
import rpg.lobby.api.LobbyResource;
import rpg.lobby.application.LobbyService;
import rpg.lobby.infrastructure.*;

public class ApplicationContext {
    public static ResourceConfig create() {
        var players = new PlayerService(new InMemoryPlayerRepository(), new ArgonPasswordHasher());
        var auth = new Auth(players);
        var heroes = new InMemoryHeroRepository();
        var lobbies = new LobbyService(new InMemoryLobbyRepository(), new LocalHeroGateway(heroes));

        ResourceConfig config = new ResourceConfig();
        config.property(ServerProperties.WADL_FEATURE_DISABLE, true);
        config.register(JsonConfig.class);
        config.register(new PlayerResource(players, auth));
        config.register(new HeroResource(new HeroService(heroes), auth));
        config.register(new LobbyResource(lobbies, auth));
        config.register(FailureMapper.class);
        config.register(ValidationMapper.class);
        config.register(BadRequestMapper.class);
        config.register(JsonErrorMapper.class);
        return config;
    }

    public static class JsonConfig implements ContextResolver<Jsonb> {
        // garder hero a null si le joueur a pas encore choisi
        private final Jsonb json = JsonbBuilder.create(new JsonbConfig().withNullValues(true));

        public Jsonb getContext(Class<?> type) {
            return json;
        }
    }
}
