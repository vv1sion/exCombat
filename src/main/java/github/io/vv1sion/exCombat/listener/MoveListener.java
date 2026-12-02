package github.io.vv1sion.exCombat.listener;

import github.io.vv1sion.exCombat.ExCombat;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public final class MoveListener implements Listener {

    private final ExCombat plugin;

    public MoveListener(ExCombat plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!event.hasChangedBlock()) {
            return;
        }
        Player player = event.getPlayer();
        if (!plugin.getCombatService().isInCombat(player.getUniqueId())) {
            return;
        }
        if (!plugin.getSafezoneService().entersSafezone(event.getFrom(), event.getTo())) {
            return;
        }
        event.setCancelled(true);
        plugin.getForceField().repel(player, event.getFrom(), event.getTo());
    }
}
