package github.io.vv1sion.exCombat.model;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.bossbar.BossBar;

public final class CombatSession {

    private final BossBar bar;
    private volatile long expiresAt;
    private volatile long shownSeconds = -1;
    private volatile ScheduledTask task;

    public CombatSession(BossBar bar, long expiresAt) {
        this.bar = bar;
        this.expiresAt = expiresAt;
    }

    public BossBar bar() {
        return bar;
    }

    public long expiresAt() {
        return expiresAt;
    }

    public void extendTo(long expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean showSeconds(long seconds) {
        if (seconds == shownSeconds) {
            return false;
        }
        shownSeconds = seconds;
        return true;
    }

    public void attach(ScheduledTask task) {
        this.task = task;
    }

    public void cancel() {
        ScheduledTask current = task;
        if (current != null) {
            current.cancel();
        }
    }
}
