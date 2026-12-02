package github.io.vv1sion.exCombat.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CuboidTest {

    private final Cuboid cuboid = Cuboid.of("world", new int[] {10, 0, 10}, new int[] {20, 100, 20});

    @Test
    void ofNormalizesSwappedCorners() {
        Cuboid swapped = Cuboid.of("world", new int[] {20, 100, 20}, new int[] {10, 0, 10});

        assertEquals(cuboid, swapped);
    }

    @Test
    void containsIsInclusiveOnAllEdges() {
        assertTrue(cuboid.contains("world", 10, 0, 10));
        assertTrue(cuboid.contains("world", 20, 100, 20));
        assertTrue(cuboid.contains("world", 15, 50, 15));
    }

    @Test
    void rejectsPointsOutsideOnEachAxis() {
        assertFalse(cuboid.contains("world", 9, 50, 15));
        assertFalse(cuboid.contains("world", 21, 50, 15));
        assertFalse(cuboid.contains("world", 15, -1, 15));
        assertFalse(cuboid.contains("world", 15, 101, 15));
        assertFalse(cuboid.contains("world", 15, 50, 9));
        assertFalse(cuboid.contains("world", 15, 50, 21));
    }

    @Test
    void rejectsOtherWorlds() {
        assertFalse(cuboid.contains("world_nether", 15, 50, 15));
    }
}
