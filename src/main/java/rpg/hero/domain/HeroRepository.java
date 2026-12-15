package rpg.hero.domain;

import java.util.*;

public interface HeroRepository {
    void add(Hero hero);
    Optional<Hero> byId(String id);
    List<Hero> ownedBy(String playerId);
}
