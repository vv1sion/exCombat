package github.io.vv1sion.exCombat.model;

public record Cuboid(String world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {

    public static Cuboid of(String world, int[] first, int[] second) {
        return new Cuboid(
            world,
            Math.min(first[0], second[0]), Math.min(first[1], second[1]), Math.min(first[2], second[2]),
            Math.max(first[0], second[0]), Math.max(first[1], second[1]), Math.max(first[2], second[2]));
    }

    public boolean contains(String worldName, int x, int y, int z) {
        return world.equals(worldName)
            && x >= minX && x <= maxX
            && y >= minY && y <= maxY
            && z >= minZ && z <= maxZ;
    }
}
