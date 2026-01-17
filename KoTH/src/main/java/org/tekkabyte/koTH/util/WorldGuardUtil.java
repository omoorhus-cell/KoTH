package org.tekkabyte.koTH.util;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Location;
import org.bukkit.World;

public class WorldGuardUtil {

    public static ProtectedRegion getRegion(World world, String regionId) {
        RegionManager rm = WorldGuard.getInstance().getPlatform().getRegionContainer()
                .get(BukkitAdapter.adapt(world));
        if (rm == null) return null;
        return rm.getRegion(regionId);
    }

    public static boolean contains(ProtectedRegion region, Location loc) {
        if (region == null || loc == null) return false;
        BlockVector3 v = BlockVector3.at(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
        return region.contains(v);
    }

    public static Location centerLocation(World world, ProtectedRegion region) {
        BlockVector3 min = region.getMinimumPoint();
        BlockVector3 max = region.getMaximumPoint();

        int cx = (min.x() + max.x()) / 2;
        int cz = (min.z() + max.z()) / 2;

        int y = world.getHighestBlockYAt(cx, cz) + 1;
        return new Location(world, cx + 0.5, y, cz + 0.5);
    }
}
