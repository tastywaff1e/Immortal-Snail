package me.tastywaffle.immortalendermite.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.Vector;

public class LocationUtil {

    public static String getStringFromLocation(Location loc) {
        if (loc == null) {
            return "";
        }
        return loc.getWorld().getName() + ":" + loc.getX() + ":" + loc.getY() + ":" + loc.getZ() + ":" + loc.getYaw() + ":" + loc.getPitch();
    }

    public static Location getLocationFromString(String s) {
        if (s == null || s.trim() == "") {
            return null;
        }
        String[] parts = s.split(":");
        if (parts.length == 6) {
            World w = Bukkit.getServer().getWorld(parts[0]);
            double x = Double.parseDouble(parts[1]);
            double y = Double.parseDouble(parts[2]);
            double z = Double.parseDouble(parts[3]);
            float yaw = Float.parseFloat(parts[4]);
            float pitch = Float.parseFloat(parts[5]);
            return new Location(w, x, y, z, yaw, pitch);
        }
        return null;
    }

    public static String getLiteStringFromLocation(Location loc) {
        if (loc == null) {
            return "";
        }
        return loc.getWorld().getName() + ":" + loc.getBlockX() + ":" + loc.getBlockY() + ":" + loc.getBlockZ();
    }

    public static Location getLiteLocationFromString(String s) {
        if (s == null || s.trim() == "") {
            return null;
        }
        String[] parts = s.split(":");
        if (parts.length == 4) {
            World w = Bukkit.getServer().getWorld(parts[0]);
            double x = Double.parseDouble(parts[1]);
            double y = Double.parseDouble(parts[2]);
            double z = Double.parseDouble(parts[3]);
            return new Location(w, x, y, z);
        }
        return null;
    }

    public static Location findSafeSpawnLocation(Location origin) {
        Location check = origin.clone();

        for (int yOffset = 0; yOffset <= 2; yOffset++) {
            Location tryLoc = check.clone().add(0, yOffset, 0);
            if (isLocationSafe(tryLoc)) {
                return tryLoc;
            }
        }

        // If none are safe, return origin anyway (worst case)
        return origin;
    }

    public static boolean isLocationSafe(Location loc) {
        return loc.getBlock().isPassable() &&
                loc.clone().add(0, 1, 0).getBlock().isPassable();
    }

    public static Location findEscapeLocation(Location from, Vector direction) {
        World world = from.getWorld();
        Location candidate = from.clone();

        // Try to move up to escape
        for (int y = 1; y <= 5; y++) {
            candidate = from.clone().add(0, y, 0);
            if (isLocationSafe(candidate)) {
                return candidate.add(0.5, 0, 0.5);
            }
        }

        // Try to move forward in the current direction
        for (int d = 1; d <= 3; d++) {
            candidate = from.clone().add(direction.clone().multiply(d));
            if (isLocationSafe(candidate)) {
                return candidate.add(0.5, 0, 0.5);
            }
        }

        // Fallback: return original location
        return from.add(0.5, 0, 0.5);
    }

}
