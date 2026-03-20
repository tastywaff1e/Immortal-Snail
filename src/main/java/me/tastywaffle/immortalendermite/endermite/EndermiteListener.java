package me.tastywaffle.immortalendermite.endermite;

import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.entity.Endermite;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

@RequiredArgsConstructor
public class EndermiteListener implements Listener {

    private final EndermiteHandler endermiteHandler;

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Endermite)) return;

        Endermite endermite = (Endermite) event.getEntity();

        if (!endermiteHandler.isEndermiteImmortal(endermite)) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        endermiteHandler.loadEndermite(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        endermiteHandler.saveEndermite(player);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        ImmortalEndermite immortalEndermite = endermiteHandler.getPlayerEndermite(player);

        if (immortalEndermite != null && immortalEndermite.inKillRadius()) {
            event.setDeathMessage(player.getName() + " was reached by the " + ChatColor.DARK_PURPLE + "Immortal Endermite");
        }
    }
}
