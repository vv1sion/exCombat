package github.io.vv1sion.exCombat.safezone;

import github.io.vv1sion.exCombat.ExCombat;
import github.io.vv1sion.exCombat.platform.PlatformAdapter;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class ForceField {

    private static final long VELOCITY_DELAY_TICKS = 2L;
    private static final double PARTICLE_DISTANCE = 0.8;
    private static final double PARTICLE_HEIGHT = 1.0;

    private final ExCombat plugin;

    public ForceField(ExCombat plugin) {
        this.plugin = plugin;
    }

    public void deny(Player player, Location target) {
        int count = plugin.getConfig().getInt("force-field.particle-count", 25);
        PlatformAdapter.redDust(player.getLocation().add(0, PARTICLE_HEIGHT, 0), count);
        PlatformAdapter.redDust(target.clone().add(0, PARTICLE_HEIGHT, 0), count);
        PlatformAdapter.play(player, plugin.getConfig().getString("sounds.teleport-denied", ""), 0.6f, 1f);
    }

    public void repel(Player player, Location from, Location to) {
        Vector toward = to.toVector().subtract(from.toVector()).setY(0);
        if (toward.lengthSquared() == 0) {
            toward = player.getLocation().getDirection().setY(0);
        }
        toward.normalize();

        double strength = plugin.getConfig().getDouble("force-field.strength", 0.75);
        double vertical = plugin.getConfig().getDouble("force-field.vertical", 0.5);
        Vector push = toward.clone().multiply(-strength).setY(vertical);
        player.getScheduler().runDelayed(plugin, task -> player.setVelocity(push), null, VELOCITY_DELAY_TICKS);

        Location front = from.clone().add(toward.multiply(PARTICLE_DISTANCE)).add(0, PARTICLE_HEIGHT, 0);
        PlatformAdapter.redDust(front, plugin.getConfig().getInt("force-field.particle-count", 25));
        PlatformAdapter.play(player, plugin.getConfig().getString("sounds.repel", ""), 0.6f, 0.5f);
    }
}
