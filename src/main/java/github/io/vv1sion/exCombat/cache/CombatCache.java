package github.io.vv1sion.exCombat.cache;

import github.io.vv1sion.exCombat.model.CombatSession;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CombatCache {

    private final Map<UUID, CombatSession> sessions = new ConcurrentHashMap<>();

    public void put(UUID playerId, CombatSession session) {
        sessions.put(playerId, session);
    }

    public CombatSession putIfAbsent(UUID playerId, CombatSession session) {
        return sessions.putIfAbsent(playerId, session);
    }

    public CombatSession get(UUID playerId) {
        return sessions.get(playerId);
    }

    public CombatSession remove(UUID playerId) {
        return sessions.remove(playerId);
    }

    public boolean contains(UUID playerId) {
        return sessions.containsKey(playerId);
    }

    public Map<UUID, CombatSession> snapshot() {
        return Map.copyOf(sessions);
    }

    public void clear() {
        sessions.clear();
    }
}
