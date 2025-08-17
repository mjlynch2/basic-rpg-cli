package com.mjlyn;

import com.mjlyn.models.Enemy;
import com.mjlyn.models.Zone;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZoneTest {

    @Test
    void testZoneCreation() {
        var zone = new Zone(Zone.ZoneType.FOREST);
        assertEquals(Zone.ZoneType.FOREST, zone.getType());
        assertEquals("Forest", zone.getName());
        assertNotNull(zone.getConnectedZones());
        assertNotNull(zone.getEnemies());
        var expectedEnemyNames = Arrays.stream(Enemy.EnemyType.values())
                .filter(enemyType -> enemyType.getSpawnZones().contains(zone.getType()))
                .map(Enemy.EnemyType::getDisplayName)
                .toList();

        expectedEnemyNames.forEach(name -> assertZoneContainsEnemy(zone, name));
    }

    @Test
    void testAddConnectedZone() {
        var field = new Zone(Zone.ZoneType.FIELD);
        var forest = new Zone(Zone.ZoneType.FOREST);
        field.addConnectedZone(forest);
        var connected = field.getConnectedZones();
        assertTrue(connected.contains(forest));
    }

    private void assertZoneContainsEnemy(Zone zone, String enemyName) {
        assertTrue(zone.getEnemies().stream()
                .anyMatch(enemy -> enemy.getName().equals(enemyName)),
                String.format("Expected zone '%s' to contain enemy '%s'", zone.getName(), enemyName));
    }
}