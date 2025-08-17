package com.mjlyn.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

public class Zone implements Serializable {

    public enum ZoneType {
        FIELD("Field"),
        FOREST("Forest"),
        LAKE("Lake"),
        MOUNTAIN("Mountain"),
        CAVE("Cave"),
        CASTLE("Castle");

        private final String displayName;

        ZoneType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public static ZoneType fromString(String name) {
            return Arrays.stream(ZoneType.values())
                    .filter(type -> type.displayName.equalsIgnoreCase(name))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("No ZoneType with name: " + name));
        }
    }

    private final ZoneType type;
    private final List<Zone> connectedZones;
    private final List<Enemy> enemies = new ArrayList<>();

    public Zone(ZoneType type) {
        this.type = type;
        this.connectedZones = new ArrayList<>();

        // for each enemy type, if the zone type matches, create 1-3 NPCs of that type
        Arrays.stream(Enemy.EnemyType.values())
                .filter(enemyType -> enemyType.getSpawnZones().contains(type))
                .map(this::createEnemiesForZone)
                .forEach(enemies::addAll);
    }

    private List<Enemy> createEnemiesForZone(Enemy.EnemyType enemyType) {
        var count = 1 + (int)(Math.random() * 3);
        return IntStream.range(0, count)
                .mapToObj(i -> enemyType.createInstance())
                .toList();
    }

    public ZoneType getType() { return type; }

    public String getName() { return type.getDisplayName(); }

    public List<Zone> getConnectedZones() { return connectedZones; }

    public void addConnectedZone(Zone zone) {
        connectedZones.add(zone);
    }

    public List<Enemy> getEnemies() { return enemies; }

    public long getRemainingEnemies() {
        return enemies.stream().filter(Enemy::isAlive).count();
    }
}

