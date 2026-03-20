package me.tastywaffle.immortalendermite.endermite;

import me.tastywaffle.immortalendermite.EndermitePlugin;
import me.tastywaffle.immortalendermite.endermite.task.ImmortalEndermiteTask;
import me.tastywaffle.immortalendermite.util.LocationUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Endermite;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class EndermiteHandler {

    private List<ImmortalEndermite> endermiteList = new ArrayList<>();

    public EndermiteHandler() {
        Bukkit.getPluginManager().registerEvents(new EndermiteListener(this), EndermitePlugin.getInstance());
        new ImmortalEndermiteTask(this).runTaskTimer(EndermitePlugin.getInstance(), 1L, 1L);
    }

    public ImmortalEndermite getPlayerEndermite(Player player) {
        return endermiteList.stream().filter(e -> e.getTarget().getUniqueId() == player.getUniqueId()).findFirst().orElse(null);
    }

    public void addEndermite(ImmortalEndermite endermite) {
        endermiteList.add(endermite);
    }

    public void removeEndermite(ImmortalEndermite endermite) {
        endermiteList.remove(endermite);
    }

    public boolean isEndermiteImmortal(Endermite endermite) {
        return endermiteList.stream().filter(e -> e.getEndermite().getUniqueId() == endermite.getUniqueId()).findFirst().isPresent();
    }

    public void loadEndermite(Player player) {
        //Player has no endermite
        Location spawnLoc = null;
        long deathCooldown = 0;
        if (EndermitePlugin.getInstance().getConfig().getString("endermite." + player.getUniqueId().toString()) == null) {

            Vector backward = player.getLocation().getDirection().normalize().multiply(-20);
            spawnLoc = player.getLocation().clone().add(backward);

            // Ensure spawn location is on solid ground (optional)
            spawnLoc.setY(player.getWorld().getHighestBlockYAt(spawnLoc) + 1);

            player.sendMessage(ChatColor.DARK_PURPLE + "[Immortal Endermite] " + ChatColor.GRAY + "Welcome to the server! Since it is your first time joining, an Immortal Endermite has spawned 20 blocks behind you and will follow you forever no matter where you go. If it reaches you, you will die.");
        } else {
            spawnLoc = LocationUtil.getLocationFromString(EndermitePlugin.getInstance().getConfig().getString("endermite." + player.getUniqueId().toString() + ".location"));
            deathCooldown = EndermitePlugin.getInstance().getConfig().getLong("endermite." + player.getUniqueId().toString() + ".deathCooldown");
        }
        ImmortalEndermite immortalEndermite = new ImmortalEndermite(player);
        immortalEndermite.setCurrentLocation(spawnLoc);
        immortalEndermite.setDeathCooldown(deathCooldown);
        addEndermite(immortalEndermite);
    }

    public void saveEndermite(Player player) {
        ImmortalEndermite immortalEndermite = getPlayerEndermite(player);
        if (immortalEndermite.getEndermite() != null) {
            immortalEndermite.getEndermite().remove();
        }
        EndermitePlugin.getInstance().getConfig().set("endermite." + player.getUniqueId().toString() + ".location", LocationUtil.getStringFromLocation(immortalEndermite.getCurrentLocation()));
        EndermitePlugin.getInstance().getConfig().set("endermite." + player.getUniqueId().toString() + ".deathCooldown", immortalEndermite.getDeathCooldown());

        EndermitePlugin.getInstance().saveConfig();

        removeEndermite(immortalEndermite);
    }
}
