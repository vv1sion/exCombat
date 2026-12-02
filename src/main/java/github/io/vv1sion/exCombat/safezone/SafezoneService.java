package github.io.vv1sion.exCombat.safezone;

import github.io.vv1sion.exCombat.ExCombat;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;

public final class SafezoneService {

    private final ExCombat plugin;
    private volatile List<SafezoneProvider> providers = List.of();

    public SafezoneService(ExCombat plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        List<SafezoneProvider> loaded = new ArrayList<>();
        boolean worldGuardEnabled = plugin.getConfig().getBoolean("safezone.worldguard", true);
        if (worldGuardEnabled && plugin.getServer().getPluginManager().getPlugin("WorldGuard") != null) {
            loaded.add(new WorldGuardProvider());
        }
        CuboidProvider cuboids = CuboidProvider.fromConfig(
            plugin.getConfig().getConfigurationSection("safezone.cuboids"), plugin.getLogger());
        if (!cuboids.isEmpty()) {
            loaded.add(cuboids);
        }
        if (loaded.isEmpty()) {
            plugin.getLogger().warning("No safezone provider active - the force field is disabled.");
        }
        providers = List.copyOf(loaded);
    }

    public boolean isSafezone(Location location) {
        for (SafezoneProvider provider : providers) {
            if (provider.isSafezone(location)) {
                return true;
            }
        }
        return false;
    }

    public boolean entersSafezone(Location from, Location to) {
        return to != null && isSafezone(to) && !isSafezone(from);
    }
}
