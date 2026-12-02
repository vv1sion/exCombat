package github.io.vv1sion.exCombat.listener;

import github.io.vv1sion.exCombat.ExCombat;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

public final class CommandListener implements Listener {

    private final ExCombat plugin;

    public CommandListener(ExCombat plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getCombatService().isInCombat(player.getUniqueId())) {
            return;
        }
        String label = event.getMessage().substring(1).split("\\s+", 2)[0];
        if (plugin.getCombatService().isCommandAllowed(label)) {
            return;
        }
        event.setCancelled(true);
        player.sendMessage(plugin.getLanguage().component("messages.combat.command-blocked"));
    }
}
