package me.sasumo.countdown.config;

import me.sasumo.countdown.CountdownPlugin;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.Map;

public class ConfigManager {

    private final CountdownPlugin plugin;
    private File langFile;
    private FileConfiguration lang;

    public ConfigManager(CountdownPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();

        langFile = new File(plugin.getDataFolder(), "lang.yml");
        if (!langFile.exists()) {
            plugin.saveResource("lang.yml", false);
        }
        lang = YamlConfiguration.loadConfiguration(langFile);
    }

    public void reload() {
        plugin.reloadConfig();
        lang = YamlConfiguration.loadConfiguration(langFile);
    }

    // ---------- config.yml ----------

    public BossBar.Color getBossBarColor() {
        String raw = plugin.getConfig().getString("bossbar.color", "BLUE");
        try {
            return BossBar.Color.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning("Color de bossbar invalido en config.yml: " + raw + ". Usando BLUE.");
            return BossBar.Color.BLUE;
        }
    }

    public BossBar.Overlay getBossBarOverlay() {
        String raw = plugin.getConfig().getString("bossbar.style", "SOLID");
        return switch (raw.toUpperCase()) {
            case "SEGMENTED_6" -> BossBar.Overlay.NOTCHED_6;
            case "SEGMENTED_10" -> BossBar.Overlay.NOTCHED_10;
            case "SEGMENTED_12" -> BossBar.Overlay.NOTCHED_12;
            case "SEGMENTED_20" -> BossBar.Overlay.NOTCHED_20;
            default -> BossBar.Overlay.PROGRESS;
        };
    }

    public boolean isBossBarProgressEnabled() {
        return plugin.getConfig().getBoolean("bossbar.progress", true);
    }

    public String getTimeFormatHours() {
        return plugin.getConfig().getString("time-format-hours", "HH:mm:ss");
    }

    public String getTimeFormatMinutes() {
        return plugin.getConfig().getString("time-format-minutes", "mm:ss");
    }

    // ---------- lang.yml ----------

    public String getPrefix() {
        return lang.getString("prefix", "&8[&bCountdown&8] &7");
    }

    /**
     * Devuelve un mensaje de messages.<key> con {prefix} reemplazado
     * y los placeholders adicionales aplicados.
     */
    public String getMessage(String key, Map<String, String> placeholders) {
        String raw = lang.getString("messages." + key, key);
        raw = raw.replace("{prefix}", getPrefix());
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                raw = raw.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }
        return raw;
    }

    public String getMessage(String key) {
        return getMessage(key, null);
    }

    public String getDisplayFormatWithAlias() {
        return lang.getString("display-format-with-alias", "&e{alias} &7- &f{time}");
    }

    public String getDisplayFormatNoAlias() {
        return lang.getString("display-format-no-alias", "&f{time}");
    }
}
