package github.io.vv1sion.exCombat.safezone;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.flags.StateFlag;
import org.bukkit.Location;

public final class WorldGuardProvider implements SafezoneProvider {

    @Override
    public boolean isSafezone(Location location) {
        var query = WorldGuard.getInstance().getPlatform().getRegionContainer().createQuery();
        return query.queryState(BukkitAdapter.adapt(location), null, Flags.PVP) == StateFlag.State.DENY;
    }
}
