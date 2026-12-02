package github.io.vv1sion.exCombat.listener;

import github.io.vv1sion.exCombat.ExCombat;
import github.io.vv1sion.exCombat.api.CombatEndReason;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerQuitEvent.QuitReason;

public final class QuitListener implements Listener {

    private final ExCombat plugin;

    public QuitListener(ExCombat plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getCombatService().isInCombat(player.getUniqueId())) {
            return;
        }
        plugin.getCombatService().release(player, CombatEndReason.QUIT, false);
        if (isPunishable(event.getReason())) {
            plugin.getCombatService().punishLogout(player);
        }
    }

    private boolean isPunishable(QuitReason reason) {
        return reason == QuitReason.DISCONNECTED || reason == QuitReason.TIMED_OUT;
    }
}
