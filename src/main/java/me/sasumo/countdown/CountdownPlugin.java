package me.sasumo.countdown;

import me.sasumo.countdown.command.CountdownCommand;
import me.sasumo.countdown.config.ConfigManager;
import me.sasumo.countdown.manager.CountdownManager;
import org.bukkit.plugin.java.JavaPlugin;

public class CountdownPlugin extends JavaPlugin {

    private CountdownManager countdownManager;

    @Override
    public void onEnable() {
        ConfigManager configManager = new ConfigManager(this);
        configManager.load();

        countdownManager = new CountdownManager(this, configManager);
        getServer().getPluginManager().registerEvents(countdownManager, this);

        CountdownCommand executor = new CountdownCommand(configManager, countdownManager);
        var pluginCommand = getCommand("countdown");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(executor);
            pluginCommand.setTabCompleter(executor);
        }

        getLogger().info("Countdown habilitado.");
    }

    @Override
    public void onDisable() {
        if (countdownManager != null && countdownManager.isActive()) {
            countdownManager.stop();
        }
    }
}
