package rpg;

import jakarta.json.*;
import java.io.StringReader;
import java.net.URI;
import java.net.http.*;
import org.glassfish.grizzly.http.server.HttpServer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import rpg.player.infrastructure.ArgonPasswordHasher;

class ApiE2ETest {
    private static final HttpClient CLIENT = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
    private HttpServer server;
    private String base;

    @BeforeEach
    void start() throws Exception {
        // port 0 pour laisser le systeme choisir un port libre
        server = Main.start(URI.create("http://127.0.0.1:0/"));
        base = "http://127.0.0.1:" + server.getListeners().iterator().next().getPort();
    }

    @AfterEach
    void stop() {
        server.shutdownNow();
    }

    private JsonStructure send(String method, String path, String token, String body, int status) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(base + path))
                .timeout(java.time.Duration.ofSeconds(8))
                .header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(body));
        if (token != null) request.header("Authorization", "Bearer " + token);
        var response = CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(status, response.statusCode(), method + " " + path + " " + response.body());
        if (status == 204) assertTrue(response.body().isEmpty());
        if (status == 201 && !path.equals("/sessions")) {
            assertTrue(response.headers().firstValue("Location").isPresent());
        }
        // pas de json a lire pour un 204
        if (status == 204) return JsonValue.EMPTY_JSON_OBJECT;
        try (var reader = Json.createReader(new StringReader(response.body()))) {
            return reader.read();
        }
    }

    private record User(String id, String token) {}

    private User register(String name) throws Exception {
        String email = name + "@mail.com";
        var profile = send("POST", "/players", null, """
                {"pseudonym":"%s","email":"%s","password":"dragon-2026"}
                """.formatted(name, email), 201);
        assertEquals(3, profile.asJsonObject().size());
        var session = send("POST", "/sessions", null, """
                {"email":"%s","password":"dragon-2026"}
                """.formatted(email), 201);
        assertEquals(profile.asJsonObject().get("id"), session.asJsonObject().get("playerId"));
        return new User(profile.asJsonObject().getString("id"), session.asJsonObject().getString("token"));
    }

    private String hero(String name) {
        return """
                {"name":"%s","species":"DWARF","heroClass":"WARRIOR",
                 "abilities":{"strength":15,"dexterity":12,"constitution":14,
                              "intelligence":8,"wisdom":10,"charisma":10}}
                """.formatted(name);
    }

    private String choice(JsonStructure hero) {
        return "{\"heroId\":" + hero.asJsonObject().get("id") + "}";
    }

    @Test
    void twoPlayersStartTogether() throws Exception {
        User a = register("Aria");
        User b = register("Bram");
        var thorin = send("POST", "/heroes", a.token(), hero("Thorin"), 201);
        var eldrin = send("POST", "/heroes", b.token(), hero("Eldrin"), 201);
        assertEquals("15", thorin.getValue("/hitPoints/current").toString());
        assertEquals("3", thorin.getValue("/abilities/strength/modifier").toString());
        assertEquals(thorin.asJsonObject().get("armor"), thorin.getValue("/inventory/1"));
        var lobby = send("POST", "/lobbies", a.token(), "", 201);
        String path = "/lobbies/" + lobby.asJsonObject().getString("id");
        assertEquals(3, lobby.asJsonObject().getInt("availableSeats"));
        assertTrue(lobby.getValue("/players/0/hero").equals(JsonValue.NULL));
        send("POST", path + "/players", b.token(), "", 201);
        var detail = send("GET", path, a.token(), "", 200);
        assertFalse(detail.toString().contains("email"));
        assertEquals("2", send("GET", "/lobbies", b.token(), "", 200).getValue("/0/playerCount").toString());
        String at = path + "/players/" + a.id() + "/hero";
        String bt = path + "/players/" + b.id() + "/hero";
        send("PUT", at, a.token(), choice(eldrin), 403);
        send("PUT", bt, a.token(), choice(thorin), 403);
        send("PUT", at, a.token(), choice(thorin), 200);
        send("POST", path + "/game", a.token(), "", 409);
        send("PUT", bt, b.token(), choice(eldrin), 200);
        send("POST", path + "/game", b.token(), "", 403);

        var game = send("POST", path + "/game", a.token(), "", 201);

        assertEquals(2, game.asJsonObject().getJsonArray("heroes").size());
        assertEquals(thorin.asJsonObject().get("id"), game.getValue("/heroes/0/id"));
        assertEquals(eldrin.asJsonObject().get("id"), game.getValue("/heroes/1/id"));
        assertTrue(send("GET", "/lobbies", a.token(), "", 200).asJsonArray().isEmpty());
        send("POST", path + "/game", a.token(), "", 409);
        var next = send("POST", "/lobbies", a.token(), "", 201);
        String target = "/lobbies/" + next.asJsonObject().getString("id") + "/players/" + a.id() + "/hero";
        assertEquals("HERO_IN_GAME", send("PUT", target, a.token(), choice(thorin), 409).asJsonObject().getString("error"));
    }

    @Test
    void membershipAndDeparture() throws Exception {
        User a = register("Aria");
        User b = register("Bram");
        String path = "/lobbies/" + send("POST", "/lobbies", a.token(), "", 201).asJsonObject().getString("id");
        String members = path + "/players";
        send("POST", "/lobbies", a.token(), "", 409);
        send("POST", members, a.token(), "", 409);
        send("POST", members, b.token(), "", 201);
        send("DELETE", members + "/" + b.id(), a.token(), "", 403);
        send("DELETE", members + "/" + a.id(), a.token(), "", 204);
        assertEquals(b.id(), send("GET", path, b.token(), "", 200).asJsonObject().getString("hostId"));
        send("DELETE", members + "/" + b.id(), b.token(), "", 204);
        assertTrue(send("GET", "/lobbies", a.token(), "", 200).asJsonArray().isEmpty());
        assertEquals("CLOSED", send("GET", path, a.token(), "", 200).asJsonObject().getString("state"));
    }

    @Test
    void heroesArePrivateOrderedAndGloballyUnique() throws Exception {
        User a = register("Aria");
        User b = register("Bram");
        send("POST", "/heroes", a.token(), hero("Éowyn"), 201);
        send("POST", "/heroes", a.token(), hero("Alma"), 201);
        send("POST", "/heroes", b.token(), hero("éOWYN"), 409);
        send("POST", "/heroes", b.token(), hero("Mage123"), 422);
        send("POST", "/heroes", b.token(), hero("Mage").replace("DWARF", "UNKNOWN"), 400);
        send("POST", "/heroes", b.token(), hero("Mage").replace("15", "19"), 422);
        assertTrue(send("GET", "/heroes", b.token(), "", 200).asJsonArray().isEmpty());
        var list = send("GET", "/heroes", a.token(), "", 200);
        assertEquals("Éowyn", list.asJsonArray().getJsonObject(0).getString("name"));
        assertEquals("Alma", list.asJsonArray().getJsonObject(1).getString("name"));
        assertEquals(5, list.asJsonArray().getJsonObject(0).size());
    }

    @Test
    void protectsAccountAndRejectsBadRequests() throws Exception {
        var a = register("Aria");
        var b = register("Bram");
        String profile = "/players/" + a.id();
        send("GET", profile, null, "", 401);
        send("GET", profile, b.token(), "", 403);
        send("GET", "/players/absent", a.token(), "", 404);
        assertEquals(3, send("GET", profile, a.token(), "", 200).asJsonObject().size());
        send("POST", "/players", null, "{", 400);
        send("POST", "/players", null, "{}", 400);
        send("POST", "/players", null, """
                {"pseudonym":"Cora","email":"ARIA@mail.com","password":"12345678"}
                """, 409);
        String bad = """
                {"email":"Aria@mail.com","password":"wrong"}
                """;
        assertEquals(send("POST", "/sessions", null, bad, 401),
                send("POST", "/sessions", null, bad.replace("Aria", "Unknown"), 401));
        assertEquals("NOT_AUTHENTICATED", send("GET", "/heroes", "bad", "", 401).asJsonObject().getString("error"));
    }

    @Test
    void argonUsesRandomSalt() {
        var hasher = new ArgonPasswordHasher();
        String first = hasher.hash("dragon-2026");
        assertTrue(first.startsWith("$argon2id$"));
        assertNotEquals(first, hasher.hash("dragon-2026"));
        assertTrue(hasher.verify("dragon-2026", first));
    }
}
