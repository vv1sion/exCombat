package github.io.vv1sion.exCombat.placeholder;

import github.io.vv1sion.exCombat.ExCombat;
import java.util.Locale;
import java.util.UUID;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ExCombatExpansion extends PlaceholderExpansion {

    private final ExCombat plugin;

    public ExCombatExpansion(ExCombat plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "excombat";
    }

    @Override
    public @NotNull String getAuthor() {
        return "vv1sion";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) {
            return "";
        }
        UUID playerId = player.getUniqueId();
        return switch (params.toLowerCase(Locale.ROOT)) {
            case "in_combat" -> String.valueOf(plugin.getCombatService().isInCombat(playerId));
            case "remaining" -> String.valueOf((plugin.getCombatService().remainingMillis(playerId) + 999) / 1000);
            default -> null;
        };
    }
}
