package github.io.vv1sion.exCombat.listener;

import github.io.vv1sion.exCombat.ExCombat;
import java.util.Set;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

public final class TeleportListener implements Listener {

    private static final Set<TeleportCause> BLOCKED_CAUSES = Set.of(
        TeleportCause.ENDER_PEARL,
        TeleportCause.CHORUS_FRUIT,
        TeleportCause.NETHER_PORTAL,
        TeleportCause.END_PORTAL,
        TeleportCause.END_GATEWAY
    );

    private final ExCombat plugin;

    public TeleportListener(ExCombat plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        if (!BLOCKED_CAUSES.contains(event.getCause())) {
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
        plugin.getForceField().deny(player, event.getTo());
        player.sendMessage(plugin.getLanguage().component("messages.combat.teleport-blocked"));
    }
}
