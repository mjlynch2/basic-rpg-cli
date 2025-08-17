package com.mjlyn.models;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.mjlyn.models.Zone.ZoneType.*;

public class World implements Serializable {
    private final Map<Zone, List<Zone>> map;

    public World() {
        var field = new Zone(FIELD);
        var forest = new Zone(FOREST);
        var lake = new Zone(LAKE);
        var mountain = new Zone(MOUNTAIN);
        var cave = new Zone(CAVE);
        var castle = new Zone(CASTLE);

        field.addConnectedZone(forest);
        field.addConnectedZone(lake);
        forest.addConnectedZone(cave);
        forest.addConnectedZone(mountain);
        forest.addConnectedZone(field);
        mountain.addConnectedZone(lake);
        mountain.addConnectedZone(forest);
        lake.addConnectedZone(castle);
        lake.addConnectedZone(mountain);
        lake.addConnectedZone(field);
        cave.addConnectedZone(forest);
        castle.addConnectedZone(lake);

        map = Map.of(
                field, field.getConnectedZones(),
                forest, forest.getConnectedZones(),
                lake, lake.getConnectedZones(),
                mountain, mountain.getConnectedZones(),
                cave, cave.getConnectedZones(),
                castle, castle.getConnectedZones()
        );
    }

    public List<Zone> getConnectedZones(Zone.ZoneType zoneType) {
        return map.keySet().stream()
                .filter(zone -> zone.getType() == zoneType)
                .map(map::get)
                .findFirst()
                .orElse(Collections.emptyList());
    }

    public Zone getStartingZone() {
        return map.keySet().stream()
                .filter(zone -> zone.getType() == FIELD)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No starting zone found - was the world initialized?"));
    }
}