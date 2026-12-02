package github.io.vv1sion.exCombat.safezone;

import github.io.vv1sion.exCombat.model.Cuboid;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

public final class CuboidProvider implements SafezoneProvider {

    private final List<Cuboid> cuboids;

    private CuboidProvider(List<Cuboid> cuboids) {
        this.cuboids = cuboids;
    }

    public static CuboidProvider fromConfig(ConfigurationSection section, Logger logger) {
        List<Cuboid> loaded = new ArrayList<>();
        if (section != null) {
            for (String name : section.getKeys(false)) {
                Cuboid cuboid = parse(section.getConfigurationSection(name), name, logger);
                if (cuboid != null) {
                    loaded.add(cuboid);
                }
            }
        }
        return new CuboidProvider(List.copyOf(loaded));
    }

    public boolean isEmpty() {
        return cuboids.isEmpty();
    }

    @Override
    public boolean isSafezone(Location location) {
        if (location.getWorld() == null) {
            return false;
        }
        String world = location.getWorld().getName();
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();
        for (Cuboid cuboid : cuboids) {
            if (cuboid.contains(world, x, y, z)) {
                return true;
            }
        }
        return false;
    }

    private static Cuboid parse(ConfigurationSection entry, String name, Logger logger) {
        if (entry == null) {
            logger.warning("Ignoring safezone cuboid '" + name + "': not a section.");
            return null;
        }
        String world = entry.getString("world", "");
        List<Integer> min = entry.getIntegerList("min");
        List<Integer> max = entry.getIntegerList("max");
        if (world.isEmpty() || min.size() != 3 || max.size() != 3) {
            logger.warning("Ignoring safezone cuboid '" + name + "': needs 'world' and 3-number 'min' and 'max'.");
            return null;
        }
        return Cuboid.of(world, toArray(min), toArray(max));
    }

    private static int[] toArray(List<Integer> values) {
        return values.stream().mapToInt(Integer::intValue).toArray();
    }
}
