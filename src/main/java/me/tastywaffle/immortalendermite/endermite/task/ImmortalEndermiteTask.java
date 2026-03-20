package me.tastywaffle.immortalendermite.endermite.task;

import lombok.RequiredArgsConstructor;
import me.tastywaffle.immortalendermite.endermite.EndermiteHandler;
import me.tastywaffle.immortalendermite.endermite.ImmortalEndermite;
import me.tastywaffle.immortalendermite.util.LocationUtil;
import org.bukkit.*;
import org.bukkit.entity.Endermite;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
public class ImmortalEndermiteTask extends BukkitRunnable {

    private final EndermiteHandler endermiteHandler;
    private Map<UUID, Location> lastLocationMap = new HashMap<>();
    private Map<UUID, Location> startLocationMap = new HashMap<>();
    private Map<UUID, Location> currentLocationMap = new HashMap<>();
    private Map<UUID, World> lastWorldMap = new HashMap<>();
    private Map<UUID, Vector> lastRelativeOffeset = new HashMap<>();
    private Map<UUID, Long> switchedDimensionsMap = new HashMap<>();

    int ticks = 0;

    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            ImmortalEndermite immortalEndermite = endermiteHandler.getPlayerEndermite(player);

            if (immortalEndermite == null || System.currentTimeMillis() - immortalEndermite.getDeathCooldown() <= 600_000) return;

            if (immortalEndermite.getDeathCooldown() != 0) {
                immortalEndermite.setDeathCooldown(0);

                player.sendMessage(ChatColor.DARK_PURPLE + "[Immortal Endermite] " + ChatColor.GRAY + "The Immortal Snail is now hunting you! It will start from the location you previously died at.");
            }

            Player target = immortalEndermite.getTarget();
            Endermite endermite = immortalEndermite.getEndermite();

            currentLocationMap.put(player.getUniqueId(), immortalEndermite.getCurrentLocation());
            Location currentLocation = currentLocationMap.get(player.getUniqueId());

            // Handle world change and keep relative position
            if (lastWorldMap.containsKey(player.getUniqueId()) && !player.getWorld().equals(lastWorldMap.get(player.getUniqueId()))) {
                if (lastRelativeOffeset.containsKey(player.getUniqueId())) {
                    Location newLocation = player.getLocation().clone().subtract(lastRelativeOffeset.get(player.getUniqueId()));
                    Location safeLoc = LocationUtil.findSafeSpawnLocation(newLocation);
                    immortalEndermite.setCurrentLocation(safeLoc);
                    if (endermite != null) {
                        endermite.teleport(safeLoc);
                    }
                    switchedDimensionsMap.put(player.getUniqueId(), System.currentTimeMillis());
                }
            }

            // Store offset and world
            lastRelativeOffeset.put(player.getUniqueId(), player.getLocation().toVector().subtract(currentLocation.toVector()));
            lastWorldMap.put(player.getUniqueId(), player.getWorld());

            Vector direction = target.getLocation().toVector().subtract(currentLocation.toVector()).normalize();

            if (ticks == 0) {
                startLocationMap.put(player.getUniqueId(), currentLocation.clone());
            } else if (ticks == 20) {
                ticks = -1;
            }

            if (System.currentTimeMillis() - switchedDimensionsMap.getOrDefault(player.getUniqueId(), 0L) <= 120_000L) {
                if (endermite != null) {
                    endermite.remove();
                    immortalEndermite.setEndermite(null);
                    endermite = null;
                }
                return;
            }

            if (!immortalEndermite.isVisible()) {
                immortalEndermite.tick();

                if (endermite != null) {
                    endermite.remove();
                    immortalEndermite.setEndermite(null);
                    endermite = null;
                }
            } else {
                if (immortalEndermite.getEndermite() == null) {
                    immortalEndermite.spawn(LocationUtil.findSafeSpawnLocation(immortalEndermite.getCurrentLocation()));
                } else {
                    if (ticks % 10 == 0) {
                        endermite.getWorld().spawnParticle(
                                Particle.SOUL_FIRE_FLAME,
                                endermite.getLocation().add(0, 0.2, 0),
                                8, 0.2, 0.2, 0.2, 0.01
                        );
                    }

                    endermite.setTarget(target);
                    immortalEndermite.setCurrentLocation(endermite.getLocation());

                    if (lastLocationMap.containsKey(player.getUniqueId()) && lastLocationMap.get(player.getUniqueId()).getWorld() == currentLocation.getWorld() && currentLocationMap.get(player.getUniqueId()).distanceSquared(lastLocationMap.get(player.getUniqueId())) == 0.0) {
                        immortalEndermite.setStuckTicks(immortalEndermite.getStuckTicks() + 1);
                    } else {
                        immortalEndermite.setStuckTicks(0);
                    }
                    lastLocationMap.put(player.getUniqueId(), currentLocation.clone());

                    if (immortalEndermite.getStuckTicks() >= 20) {
                        Location escape = tryPhaseThrough(player.getUniqueId(), direction);
                        if (escape != null) {
                            currentLocationMap.put(player.getUniqueId(), escape);
                            endermite.teleport(escape.add(0.5, 0, 0.5));
                        }
                        immortalEndermite.setStuckTicks(0);
                        return;
                    }
                    if (!LocationUtil.isLocationSafe(currentLocation)) {
                        Location escape = LocationUtil.findEscapeLocation(currentLocation, direction);
                        currentLocationMap.put(player.getUniqueId(), escape);
                        endermite.teleport(escape);
                        return;
                    }

                    if (immortalEndermite.inKillRadius()) {
                        player.setHealth(0);
                        immortalEndermite.setDeathCooldown(System.currentTimeMillis());
                        immortalEndermite.setEndermite(null);
                        endermite.remove();

                        player.sendMessage(ChatColor.DARK_PURPLE + "[Immortal Endermite] " + ChatColor.GRAY + "You now have a 5 minute cooldown before the Immortal Endermite will hunt you again.");
                    }
                }
            }
            ticks++;
        }
    }

    private Location tryPhaseThrough(UUID uuid, Vector direction) {
        Location base = currentLocationMap.get(uuid).clone();

        for (int i = 1; i <= 4; i++) {
            Location offset = base.clone().add(direction.clone().multiply(i));

            for (int y = -1; y <= 2; y++) { // Try one block below to two blocks above
                Location testLoc = offset.clone().add(0, y, 0);
                if (LocationUtil.isLocationSafe(testLoc)) {
                    return testLoc;
                }
            }
        }
        return null;
    }
}
