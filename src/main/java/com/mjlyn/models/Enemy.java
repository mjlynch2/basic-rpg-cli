package com.mjlyn.models;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

import static com.mjlyn.utils.TextWriter.RED;
import static com.mjlyn.utils.TextWriter.write;
import static com.mjlyn.models.Zone.ZoneType.CASTLE;
import static com.mjlyn.models.Zone.ZoneType.CAVE;
import static com.mjlyn.models.Zone.ZoneType.FIELD;
import static com.mjlyn.models.Zone.ZoneType.FOREST;
import static com.mjlyn.models.Zone.ZoneType.LAKE;
import static com.mjlyn.models.Zone.ZoneType.MOUNTAIN;

public class Enemy extends NonPlayerCharacter implements Serializable, Attackable<PlayerCharacter> {

    private final int experiencePoints;

    public Enemy(String name, int health, int attack, int defense, int experiencePoints) {
        super(name, health, attack, defense);
        this.experiencePoints = experiencePoints;
    }

    public int getExperiencePoints() {
        return experiencePoints;
    }

    public boolean isAlive() {
        return getHealth() > 0;
    }

    @Override
    public void attack(PlayerCharacter target) {
        // In future, enemy base damage can depend on enemy type and zone level, but for now it's hard-coded.
        var baseDamage = (int) (1 + (Math.random() * 4));
        var attackModifier = getAttack() / 25.0;
        var defenseModifier = target.getDefense() / 100.0;
        var rawDamage = ((baseDamage * (1 + attackModifier)) * (1 - defenseModifier));
        var damage = Optional.of(Math.max(0, rawDamage))
                .map(Math::round)
                .map(Long::intValue)
                .orElse(0);
        target.setHealth(Math.max(0, target.getHealth() - damage));

        write(String.format("""
                %s attacks you for %d damage!
                Your health is now %d.
                """, getName(), damage, target.getHealth()), RED);
    }

    public enum EnemyType {
        DISEASED_WOLF("Diseased Wolf", List.of(FIELD, FOREST, MOUNTAIN), 20, 3, 2, 10),
        INFECTED_MOOSE("Infected Moose", List.of(FOREST, LAKE), 40, 4, 4, 25),
        FOREST_SPIDER("Forest Spider", List.of(FOREST), 25, 5, 5, 25),
        HUGE_BEAR("Huge Bear", List.of(FOREST, MOUNTAIN), 60, 7, 6, 40),
        LAKE_WITCH("Lake Witch", List.of(LAKE), 35, 10, 8, 40),
        ANGRY_CRAB("Angry Crab", List.of(LAKE), 45, 10, 12, 50),
        MOUNTAIN_GIANT("Mountain Giant", List.of(MOUNTAIN), 120, 10, 18, 90),
        RECLUSE_WIZARD("Recluse Wizard", List.of(MOUNTAIN), 35, 18, 7, 80),
        CAVE_BAT("Cave Bat", List.of(CAVE), 25, 10, 5, 40),
        WEIRD_SLIME("Weird Slime", List.of(CAVE), 75, 8, 15, 60),
        CAVE_SPIDER("Cave Spider", List.of(CAVE), 35, 16, 4, 70),
        ZOMBIE_GUARD("Zombie Guard", List.of(CASTLE), 100, 8, 14, 75),
        ZOMBIE_HOUND("Zombie Hound", List.of(CASTLE), 60, 18, 6, 75),
        CASTLE_SKELETON("Castle Skeleton", List.of(CASTLE), 90, 14, 8, 80),
        ;

        private final String displayName;
        private final List<Zone.ZoneType> spawnZones;
        private final int health;
        private final int attack;
        private final int defense;
        private final int experiencePoints;

        EnemyType(String displayName, List<Zone.ZoneType> spawnZones, int health, int attack, int defense, int experiencePoints) {
            this.displayName = displayName;
            this.spawnZones = spawnZones;
            this.health = health;
            this.attack = attack;
            this.defense = defense;
            this.experiencePoints = experiencePoints;
        }

        public List<Zone.ZoneType> getSpawnZones() {
            return spawnZones;
        }

        public String getDisplayName() {
            return displayName;
        }

        public Enemy createInstance() {
            return new Enemy(displayName, health, attack, defense, experiencePoints);
        }
    }
}

