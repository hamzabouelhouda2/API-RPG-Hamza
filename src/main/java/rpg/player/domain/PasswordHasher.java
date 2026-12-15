package rpg.player.domain;

public interface PasswordHasher {
    String hash(String password);
    boolean verify(String password, String hash);
}
