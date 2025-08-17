package com.mjlyn.models;

import java.util.Optional;

import static com.mjlyn.utils.TextWriter.CYAN;
import static com.mjlyn.utils.TextWriter.GREEN;
import static com.mjlyn.utils.TextWriter.PURPLE;
import static com.mjlyn.utils.TextWriter.YELLOW;
import static com.mjlyn.utils.TextWriter.write;

public class PlayerCharacter extends Character implements Attackable<Enemy> {
    private int experiencePoints;
    private Zone currentZone;

    private static final int STARTING_HEALTH = 150;
    private static final int STARTING_ATTACK = 15;
    private static final int STARTING_DEFENSE = 15;

    public PlayerCharacter(String name, Zone startingZone) {
        super(name, STARTING_HEALTH, STARTING_ATTACK, STARTING_DEFENSE);
        this.experiencePoints = 0;
        this.currentZone = startingZone;
    }

    public int getExperiencePoints() {
        return experiencePoints;
    }

    public void setExperiencePoints(int experiencePoints) {
        this.experiencePoints = experiencePoints;
    }

    public Zone getCurrentZone() {
        return currentZone;
    }

    private void setCurrentZone(Zone zone) {
        this.currentZone = zone;
        setHealth(STARTING_HEALTH);
        write(String.format("You travel to the %s.%n", zone.getName()), CYAN);
    }

    public void gainExperience(int points) {
        setExperiencePoints(getExperiencePoints() + points);
        write(String.format("You gained %d experience points!%n", points), GREEN);
    }

    public void travelTo(Zone zone) {
        currentZone.getConnectedZones().stream()
                .filter(z -> z.getName().equalsIgnoreCase(zone.getName()))
                .findFirst()
                .ifPresentOrElse(this::setCurrentZone, () -> write("That zone cannot be reached from here.", YELLOW));
    }

    public void viewStats() {
        var stats = String.format("""
                Name: %s
                Current Health: %d
                Attack: %d
                Defense: %d
                Experience Points: %d
                Current Zone: %s
                """, getName(), getHealth(), getAttack(), getDefense(), getExperiencePoints(), getCurrentZone().getName());
        write(stats, PURPLE);
    }

    public boolean isAlive() {
        return getHealth() > 0;
    }

    @Override
    public void attack(Enemy enemy) {
        // Base damage should be tied to the player's equipment or level but for now we hard code
        var baseDamage = (int) (1 + (Math.random() * 6));
        var attackModifier = getAttack() / 10.0;
        var defenseModifier = enemy.getDefense() / 100.0;
        var rawDamage = ((baseDamage * (1 + attackModifier)) * (1- defenseModifier));
        var damage = Optional.of(Math.max(0, rawDamage))
                .map(Math::round)
                .map(Long::intValue)
                .orElse(0);
        enemy.setHealth(Math.max(0, enemy.getHealth() - damage));

        write(String.format("""
                You hit %s for %d damage! It has %d health remaining.%n
                """, enemy.getName(), damage, enemy.getHealth()), GREEN);
    }
}
