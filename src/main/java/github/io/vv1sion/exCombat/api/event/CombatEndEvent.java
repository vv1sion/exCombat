package github.io.vv1sion.exCombat.api.event;

import github.io.vv1sion.exCombat.api.CombatEndReason;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public final class CombatEndEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final CombatEndReason reason;

    public CombatEndEvent(@NotNull Player player, @NotNull CombatEndReason reason) {
        this.player = player;
        this.reason = reason;
    }

    public @NotNull Player getPlayer() {
        return player;
    }

    public @NotNull CombatEndReason getReason() {
        return reason;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLERS;
    }
}
