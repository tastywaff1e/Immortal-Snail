package me.tastywaffle.immortalendermite.endermite;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Endermite;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

@Getter
@Setter
@RequiredArgsConstructor
public class ImmortalEndermite {

    private final Player target;
    private Endermite endermite;
    private Location currentLocation;
    private Location lastLocation;
    private double speed = 0.0098D;
    private long ticksSinceLastMove;
    private long stuckTicks;
    private long deathCooldown;

    public void spawn(Location location) {
        this.endermite = location.getWorld().spawn(location, Endermite.class);
        endermite.setInvulnerable(true);
        endermite.setPersistent(true);
        endermite.setRemoveWhenFarAway(false);
        endermite.setCustomNameVisible(true);
        endermite.setCustomName(ChatColor.GRAY + "Following: " + ChatColor.LIGHT_PURPLE + target.getName());
        endermite.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, Integer.MAX_VALUE, 3, false, false));
    }

    public void tick() {
        Vector direction = target.getLocation().toVector().subtract(currentLocation.toVector()).normalize();

        Location nextLocation = currentLocation.clone().add(direction);
        Block block = nextLocation.getBlock();

        float hardness = block.getType().getHardness();
        double hardnessMultiplier = 1.0 + (hardness * 0.1);

        double adjustedSpeed = speed / hardnessMultiplier;

        Vector move = direction.multiply(adjustedSpeed);
        currentLocation.add(move);
    }

    public boolean isVisible() {
        return Bukkit.getOnlinePlayers().stream().filter(player -> !player.isDead() && player.getLocation().distanceSquared(currentLocation) <= 2500).findFirst().orElse(null) != null;
    }

    public boolean inKillRadius () {
        return currentLocation.distanceSquared(target.getLocation()) <= 1;
    }
}
