package github.io.vv1sion.exCombat.cache;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import github.io.vv1sion.exCombat.model.CombatSession;
import java.util.UUID;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CombatCacheTest {

    private CombatCache cache;
    private UUID playerId;
    private CombatSession session;

    @BeforeEach
    void setUp() {
        cache = new CombatCache();
        playerId = UUID.randomUUID();
        session = new CombatSession(BossBar.bossBar(Component.empty(), 1f, BossBar.Color.RED, BossBar.Overlay.PROGRESS), 1000L);
    }

    @Test
    void putMakesPlayerPresent() {
        cache.put(playerId, session);

        assertTrue(cache.contains(playerId));
        assertSame(session, cache.get(playerId));
    }

    @Test
    void unknownPlayerIsAbsent() {
        assertFalse(cache.contains(playerId));
        assertNull(cache.get(playerId));
        assertNull(cache.remove(playerId));
    }

    @Test
    void removeReturnsAndDeletesSession() {
        cache.put(playerId, session);

        assertSame(session, cache.remove(playerId));
        assertFalse(cache.contains(playerId));
    }

    @Test
    void snapshotIsDetachedAndImmutable() {
        cache.put(playerId, session);

        var snapshot = cache.snapshot();
        cache.remove(playerId);

        assertEquals(1, snapshot.size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.put(UUID.randomUUID(), session));
        assertFalse(cache.contains(playerId));
    }

    @Test
    void clearRemovesEverything() {
        cache.put(playerId, session);
        cache.put(UUID.randomUUID(), session);

        cache.clear();

        assertTrue(cache.snapshot().isEmpty());
    }
}
