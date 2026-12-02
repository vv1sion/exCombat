package github.io.vv1sion.exCombat.api;

import java.util.UUID;
import org.bukkit.entity.Player;

public interface ExCombatApi {

    boolean isInCombat(UUID playerId);

    long remainingMillis(UUID playerId);

    void tag(Player player);

    void release(Player player);
}
