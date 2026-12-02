package github.io.vv1sion.exCombat.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.event.player.ServerPreConnectEvent;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.slf4j.Logger;

@Plugin(id = "excombat", name = "exCombat", authors = {"vv1sion"})
public final class ExCombatVelocity {

    private static final MinecraftChannelIdentifier CHANNEL = MinecraftChannelIdentifier.create("excombat", "state");
    private static final String LANGUAGE_FILE = "language.properties";
    private static final String BLOCKED_KEY = "switch-blocked";

    private final ProxyServer server;
    private final Logger logger;
    private final Path dataDirectory;
    private final Map<UUID, Long> combatUntil = new ConcurrentHashMap<>();

    private Component blockedMessage = Component.empty();

    @Inject
    public ExCombatVelocity(ProxyServer server, Logger logger, @DataDirectory Path dataDirectory) {
        this.server = server;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onInitialize(ProxyInitializeEvent event) {
        server.getChannelRegistrar().register(CHANNEL);
        blockedMessage = loadBlockedMessage();
    }

    @Subscribe
    public void onPluginMessage(PluginMessageEvent event) {
        if (!CHANNEL.equals(event.getIdentifier())) {
            return;
        }
        event.setResult(PluginMessageEvent.ForwardResult.handled());
        if (!(event.getSource() instanceof ServerConnection connection)) {
            return;
        }
        long remainingMillis = event.dataAsDataStream().readLong();
        UUID playerId = connection.getPlayer().getUniqueId();
        if (remainingMillis <= 0) {
            combatUntil.remove(playerId);
            return;
        }
        combatUntil.put(playerId, System.currentTimeMillis() + remainingMillis);
    }

    @Subscribe
    public void onPreConnect(ServerPreConnectEvent event) {
        if (event.getPreviousServer() == null) {
            return;
        }
        Player player = event.getPlayer();
        Long until = combatUntil.get(player.getUniqueId());
        if (until == null) {
            return;
        }
        if (until <= System.currentTimeMillis()) {
            combatUntil.remove(player.getUniqueId());
            return;
        }
        event.setResult(ServerPreConnectEvent.ServerResult.denied());
        player.sendMessage(blockedMessage);
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        combatUntil.remove(event.getPlayer().getUniqueId());
    }

    private Component loadBlockedMessage() {
        Path file = dataDirectory.resolve(LANGUAGE_FILE);
        try {
            Files.createDirectories(dataDirectory);
            if (Files.notExists(file)) {
                try (InputStream in = getClass().getResourceAsStream("/" + LANGUAGE_FILE)) {
                    Files.copy(in, file);
                }
            }
            Properties language = new Properties();
            try (InputStream in = Files.newInputStream(file)) {
                language.load(in);
            }
            return MiniMessage.miniMessage().deserialize(language.getProperty(BLOCKED_KEY, ""));
        } catch (IOException e) {
            logger.error("Failed to load {}", LANGUAGE_FILE, e);
            return Component.empty();
        }
    }
}
