package rpg.player.infrastructure;

import de.mkammerer.argon2.Argon2Factory;
import rpg.player.domain.PasswordHasher;

public class ArgonPasswordHasher implements PasswordHasher {
    @Override
    public String hash(String password) {
        var argon = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);
        return argon.hash(2, 19456, 1, password.toCharArray());
    }

    @Override
    public boolean verify(String password, String hash) {
        var argon = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);
        return argon.verify(hash, password.toCharArray());
    }
}
