package rpg.player.application;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import rpg.player.domain.PasswordHasher;
import rpg.player.infrastructure.InMemoryPlayerRepository;
import rpg.shared.Failure;

class PlayerServiceTest {
    // pas besoin de lancer argon2 pour tester la connexion ici
    private final PasswordHasher fake = new PasswordHasher() {
        public String hash(String password) { return "test-hash"; }
        public boolean verify(String password, String hash) {
            return password.equals("dragon-2026") && hash.equals("test-hash");
        }
    };
    private final PlayerService players = new PlayerService(new InMemoryPlayerRepository(), fake);

    @Test
    void loginRecognizesUppercaseEmail() {
        var profile = players.register("Aria", "aria@mail.com", "dragon-2026");

        var session = players.login("ARIA@mail.com", "dragon-2026");

        assertEquals(profile.id(), players.authenticatedId(session.token()));
    }

    @Test
    void refusesDuplicatePseudonymIgnoringCase() {
        players.register("Aria", "aria@mail.com", "dragon-2026");

        var error = assertThrows(Failure.class,
                () -> players.register("aria", "other@mail.com", "dragon-2026"));

        assertEquals(Failure.Code.PSEUDONYM_TAKEN, error.code);
    }

    @Test
    void rejectsSevenCharacters() {
        var error = assertThrows(Failure.class,
                () -> players.register("Aria", "aria@mail.com", "1234567"));

        assertEquals(Failure.Code.PASSWORD_TOO_SHORT, error.code);
    }
}
