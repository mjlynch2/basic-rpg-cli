package com.mjlyn;

import com.mjlyn.models.Enemy;
import com.mjlyn.models.PlayerCharacter;
import com.mjlyn.models.Zone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerCharacterTest {
    private PlayerCharacter player;
    private Enemy enemy;

    @BeforeEach
    void setUp() {
        var startingZone = new Zone(Zone.ZoneType.FIELD);
        player = new PlayerCharacter("Hero", startingZone);
        enemy = new Enemy("Goblin", 50, 10, 5, 10);
    }

    @Test
    void testAttackReducesEnemyHealth() {
        var initialEnemyHealth = enemy.getHealth();

        player.attack(enemy);

        var remainingHealth = enemy.getHealth();
        assertTrue(remainingHealth < initialEnemyHealth, "Enemy health should be reduced after attack");
    }
}

