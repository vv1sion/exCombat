package github.io.vv1sion.exCombat.listener;

import github.io.vv1sion.exCombat.ExCombat;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityMountEvent;

public final class MountListener implements Listener {

    private final ExCombat plugin;

    public MountListener(ExCombat plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMount(EntityMountEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (!plugin.getCombatService().isInCombat(player.getUniqueId())) {
            return;
        }
        event.setCancelled(true);
        player.sendMessage(plugin.getLanguage().component("messages.combat.mount-blocked"));
    }
}
