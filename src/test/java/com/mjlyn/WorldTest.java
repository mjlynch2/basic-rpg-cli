package com.mjlyn;

import com.mjlyn.models.World;
import com.mjlyn.models.Zone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.mjlyn.models.Zone.ZoneType.CAVE;
import static com.mjlyn.models.Zone.ZoneType.CASTLE;
import static com.mjlyn.models.Zone.ZoneType.FIELD;
import static com.mjlyn.models.Zone.ZoneType.FOREST;
import static com.mjlyn.models.Zone.ZoneType.LAKE;
import static com.mjlyn.models.Zone.ZoneType.MOUNTAIN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldTest {

    private World world;

    @BeforeEach
    void setUp() {
        world = new World();
    }

    @Test
    void testLakeConnections() {
        var lakeConnections = world.getConnectedZones(LAKE);
        assertEquals(3, lakeConnections.size());
        assertZoneConnections(lakeConnections, FIELD);
        assertZoneConnections(lakeConnections, MOUNTAIN);
        assertZoneConnections(lakeConnections, CASTLE);

    }

    @Test
    void testForestConnections() {
        var forestConnections = world.getConnectedZones(FOREST);
        assertEquals(3, forestConnections.size());
        assertZoneConnections(forestConnections, CAVE);
        assertZoneConnections(forestConnections, MOUNTAIN);
        assertZoneConnections(forestConnections, FIELD);
    }

    @Test
    void testFieldConnections() {
        var fieldConnections = world.getConnectedZones(FIELD);
        assertEquals(2, fieldConnections.size());
        assertZoneConnections(fieldConnections, FOREST);
        assertZoneConnections(fieldConnections, LAKE);
    }

    @Test
    void testMountainConnections() {
        var mountainConnections = world.getConnectedZones(MOUNTAIN);
        assertEquals(2, mountainConnections.size());
        assertZoneConnections(mountainConnections, FOREST);
        assertZoneConnections(mountainConnections, LAKE);
    }

    @Test
    void testCaveConnections() {
        var caveConnections = world.getConnectedZones(CAVE);
        assertEquals(1, caveConnections.size());
        assertZoneConnections(caveConnections, FOREST);
    }

    @Test
    void testCastleConnections() {
        var castleConnections = world.getConnectedZones(CASTLE);
        assertEquals(1, castleConnections.size());
        assertZoneConnections(castleConnections, LAKE);
    }

    private void assertZoneConnections(List<Zone> connections, Zone.ZoneType zoneType) {
        assertTrue(connections.stream().anyMatch(zone -> zone.getType() == zoneType),
                   "Connections should include zone of type: " + zoneType);
    }
}
