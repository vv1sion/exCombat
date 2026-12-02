package github.io.vv1sion.exCombat.network;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import github.io.vv1sion.exCombat.ExCombat;
import org.bukkit.entity.Player;

public final class ProxyBridge {

    private static final String CHANNEL = "excombat:state";

    private final ExCombat plugin;

    public ProxyBridge(ExCombat plugin) {
        this.plugin = plugin;
        plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, CHANNEL);
    }

    public void send(Player player, long remainingMillis) {
        if (!plugin.getConfig().getBoolean("proxy.enabled", false)) {
            return;
        }
        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeLong(remainingMillis);
        player.sendPluginMessage(plugin, CHANNEL, out.toByteArray());
    }
}
