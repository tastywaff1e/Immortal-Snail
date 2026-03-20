package me.tastywaffle.immortalendermite;

import lombok.Getter;
import me.tastywaffle.immortalendermite.endermite.EndermiteHandler;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public final class EndermitePlugin extends JavaPlugin {

    @Getter
    private static EndermitePlugin instance;

    private EndermiteHandler endermiteHandler;

    @Override
    public void onEnable() {
        instance = this;

        getConfig().options().copyDefaults(true);
        saveConfig();

        registerHandlers();

        Bukkit.getOnlinePlayers().forEach(p -> endermiteHandler.loadEndermite(p));
    }

    @Override
    public void onDisable() {
        Bukkit.getOnlinePlayers().forEach(p -> endermiteHandler.saveEndermite(p));
    }

    private void registerHandlers() {
        endermiteHandler = new EndermiteHandler();
    }
}
