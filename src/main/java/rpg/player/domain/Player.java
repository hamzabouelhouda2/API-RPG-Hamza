package rpg.player.domain;

import rpg.shared.Failure;

public record Player(String id, String pseudonym, String email, String passwordHash) {
    public Player {
        if (!pseudonym.matches("[\\p{L}0-9_]{3,20}")) {
            throw Failure.invalid("Pseudonyme attendu de 3 à 20 lettres, chiffres ou traits de soulignement.");
        }
        if (email.isBlank() || !email.contains("@") || !email.substring(email.indexOf("@")).contains(".")) {
            throw Failure.invalid("Adresse courriel invalide.");
        }
    }
}
