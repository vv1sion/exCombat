package github.io.vv1sion.exCombat.combat;

import github.io.vv1sion.exCombat.ExCombat;
import github.io.vv1sion.exCombat.api.CombatEndReason;
import github.io.vv1sion.exCombat.api.ExCombatApi;
import github.io.vv1sion.exCombat.api.event.CombatEndEvent;
import github.io.vv1sion.exCombat.api.event.CombatLogoutEvent;
import github.io.vv1sion.exCombat.api.event.CombatTagEvent;
import github.io.vv1sion.exCombat.model.CombatSession;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class CombatService implements ExCombatApi {

    private static final long FADE_OUT_TICKS = 20L;
    private static final long TICK_INTERVAL = 5L;
    private static final String BYPASS_PERMISSION = "excombat.bypass";

    private final ExCombat plugin;
    private long durationMillis;
    private Set<String> allowedCommands;
    private Set<String> disabledWorlds;

    public CombatService(ExCombat plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        durationMillis = Math.max(1L, plugin.getConfig().getLong("combat.duration-seconds", 15L)) * 1000L;
        disabledWorlds = Set.copyOf(plugin.getConfig().getStringList("combat.disabled-worlds"));
        allowedCommands = plugin.getConfig().getStringList("combat.allowed-commands").stream()
            .map(command -> command.toLowerCase(Locale.ROOT))
            .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public boolean isInCombat(UUID playerId) {
        return plugin.getCache().contains(playerId);
    }

    @Override
    public long remainingMillis(UUID playerId) {
        CombatSession session = plugin.getCache().get(playerId);
        if (session == null) {
            return 0L;
        }
        return Math.max(0L, session.expiresAt() - System.currentTimeMillis());
    }

    @Override
    public void tag(Player player) {
        apply(player, null);
    }

    @Override
    public void release(Player player) {
        release(player, CombatEndReason.API, true);
    }

    public boolean isCommandAllowed(String label) {
        return allowedCommands.contains(label.toLowerCase(Locale.ROOT));
    }

    public void tag(Player first, Player second) {
        apply(first, second);
        apply(second, first);
    }

    public void release(Player player, CombatEndReason reason, boolean notify) {
        CombatSession session = plugin.getCache().remove(player.getUniqueId());
        if (session == null) {
            return;
        }
        session.cancel();
        player.hideBossBar(session.bar());
        if (reason != CombatEndReason.QUIT) {
            plugin.getProxyBridge().send(player, 0L);
        }
        if (notify) {
            player.sendMessage(plugin.getLanguage().component("messages.combat.end"));
        }
        new CombatEndEvent(player, reason).callEvent();
    }

    public void expire(Player player) {
        CombatSession session = plugin.getCache().remove(player.getUniqueId());
        if (session == null) {
            return;
        }
        session.cancel();
        session.bar().progress(0f);
        session.bar().name(title(0));
        plugin.getProxyBridge().send(player, 0L);
        player.sendMessage(plugin.getLanguage().component("messages.combat.end"));
        player.getScheduler().runDelayed(plugin, task -> player.hideBossBar(session.bar()), null, FADE_OUT_TICKS);
        new CombatEndEvent(player, CombatEndReason.DEATH).callEvent();
    }

    public void punishLogout(Player player) {
        if (!new CombatLogoutEvent(player).callEvent()) {
            return;
        }
        World world = player.getWorld();
        if (!Boolean.TRUE.equals(world.getGameRuleValue(GameRule.KEEP_INVENTORY))) {
            Location location = player.getLocation();
            for (ItemStack item : player.getInventory().getContents()) {
                if (item != null && !item.getType().isAir()) {
                    world.dropItemNaturally(location, item);
                }
            }
            player.getInventory().clear();
            int experience = Math.min(player.getLevel() * 7, 100);
            if (experience > 0) {
                world.spawn(location, ExperienceOrb.class, orb -> orb.setExperience(experience));
            }
            player.setLevel(0);
            player.setExp(0f);
        }
        player.setHealth(0);
    }

    public void clear() {
        plugin.getCache().snapshot().forEach((playerId, session) -> {
            session.cancel();
            Player player = plugin.getServer().getPlayer(playerId);
            if (player != null) {
                player.hideBossBar(session.bar());
            }
        });
        plugin.getCache().clear();
    }

    private void tick(Player player, CombatSession session) {
        long remaining = session.expiresAt() - System.currentTimeMillis();
        if (remaining <= 0) {
            release(player, CombatEndReason.EXPIRED, true);
            return;
        }
        session.bar().progress(Math.min(1f, (float) remaining / durationMillis));
        long seconds = (remaining + 999) / 1000;
        if (session.showSeconds(seconds)) {
            session.bar().name(title(seconds));
        }
    }

    private void apply(Player player, Player opponent) {
        if (player.hasPermission(BYPASS_PERMISSION) || disabledWorlds.contains(player.getWorld().getName())) {
            return;
        }
        if (!new CombatTagEvent(player, opponent).callEvent()) {
            return;
        }
        player.getScheduler().run(plugin, task -> player.leaveVehicle(), null);
        long expiresAt = System.currentTimeMillis() + durationMillis;
        plugin.getProxyBridge().send(player, durationMillis);
        BossBar bar = BossBar.bossBar(title(durationMillis / 1000), 1f, BossBar.Color.RED, BossBar.Overlay.PROGRESS);
        CombatSession created = new CombatSession(bar, expiresAt);
        CombatSession existing = plugin.getCache().putIfAbsent(player.getUniqueId(), created);
        if (existing != null) {
            existing.extendTo(expiresAt);
            return;
        }
        created.attach(player.getScheduler().runAtFixedRate(
            plugin,
            task -> tick(player, created),
            () -> plugin.getCache().remove(player.getUniqueId()),
            TICK_INTERVAL,
            TICK_INTERVAL));
        player.showBossBar(bar);
        player.sendMessage(plugin.getLanguage().component("messages.combat.start"));
    }

    private Component title(long seconds) {
        return plugin.getLanguage().component("bossbar.title", Placeholder.unparsed("seconds", String.valueOf(seconds)));
    }
}
