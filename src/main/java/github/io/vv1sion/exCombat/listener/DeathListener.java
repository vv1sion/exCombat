package github.io.vv1sion.exCombat.listener;

import github.io.vv1sion.exCombat.ExCombat;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public final class DeathListener implements Listener {

    private final ExCombat plugin;

    public DeathListener(ExCombat plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getPlayer();
        plugin.getCombatService().expire(victim);
        Player killer = victim.getKiller();
        if (killer != null) {
            plugin.getCombatService().expire(killer);
        }
    }
}
