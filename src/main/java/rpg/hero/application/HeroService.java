package rpg.hero.application;

import java.util.List;
import rpg.hero.domain.*;

public class HeroService {
    private final HeroRepository heroes;

    public HeroService(HeroRepository heroes) {
        this.heroes = heroes;
    }

    public Hero create(String owner, String name, Species species, HeroClass heroClass, Hero.Scores scores) {
        Hero hero = Hero.create(owner, name, species, heroClass, scores);
        heroes.add(hero);
        return hero;
    }

    public List<Hero> list(String owner) {
        return heroes.ownedBy(owner);
    }
}
