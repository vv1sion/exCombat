package github.io.vv1sion.exCombat.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CombatSessionTest {

    private BossBar bar;
    private CombatSession session;

    @BeforeEach
    void setUp() {
        bar = BossBar.bossBar(Component.empty(), 1f, BossBar.Color.RED, BossBar.Overlay.PROGRESS);
        session = new CombatSession(bar, 5000L);
    }

    @Test
    void exposesBarAndExpiry() {
        assertSame(bar, session.bar());
        assertEquals(5000L, session.expiresAt());
    }

    @Test
    void extendToReplacesExpiry() {
        session.extendTo(9000L);

        assertEquals(9000L, session.expiresAt());
    }

    @Test
    void showSecondsReportsOnlyChanges() {
        assertTrue(session.showSeconds(15));
        assertFalse(session.showSeconds(15));
        assertTrue(session.showSeconds(14));
        assertTrue(session.showSeconds(15));
    }
}
