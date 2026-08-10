package me.sasumo.countdown.manager;

import me.sasumo.countdown.CountdownPlugin;
import me.sasumo.countdown.config.ConfigManager;
import me.sasumo.countdown.util.ColorUtil;
import me.sasumo.countdown.util.TimeParser;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

/**
 * Controla la (unica) cuenta atras activa del servidor.
 */
public class CountdownManager implements Listener {

    private final CountdownPlugin plugin;
    private final ConfigManager config;

    private BukkitTask task;
    private BossBar bossBar;

    private boolean active = false;
    private DisplayMode mode;
    private String alias;
    private long totalSeconds;
    private long endMillis;

    public CountdownManager(CountdownPlugin plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
    }

    public boolean isActive() {
        return active;
    }

    /**
     * Inicia una nueva cuenta atras. Devuelve false si ya habia una activa.
     */
    public boolean start(DisplayMode mode, long seconds, String alias) {
        if (active) {
            return false;
        }
        this.mode = mode;
        this.alias = alias == null ? "" : alias;
        this.totalSeconds = seconds;
        this.endMillis = System.currentTimeMillis() + (seconds * 1000L);
        this.active = true;

        if (mode.usesBossBar()) {
            bossBar = BossBar.bossBar(
                    Component.empty(),
                    1.0f,
                    config.getBossBarColor(),
                    config.getBossBarOverlay()
            );
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.showBossBar(bossBar);
            }
        }

        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 0L, 20L);
        return true;
    }

    /**
     * Detiene la cuenta atras activa (si la hay).
     */
    public boolean stop() {
        if (!active) {
            return false;
        }
        cleanup();
        return true;
    }

    private void tick() {
        long remainingMillis = endMillis - System.currentTimeMillis();
        long remainingSeconds = Math.max(0, Math.round(remainingMillis / 1000.0));

        if (remainingMillis <= 0) {
            finish();
            return;
        }

        boolean forceHours = totalSeconds >= 3600;
        String pattern = forceHours ? config.getTimeFormatHours() : config.getTimeFormatMinutes();
        String timeText = TimeParser.format(remainingSeconds, pattern);

        String rawFormat = (alias == null || alias.isEmpty())
                ? config.getDisplayFormatNoAlias()
                : config.getDisplayFormatWithAlias();

        String rendered = rawFormat
                .replace("{alias}", alias == null ? "" : alias)
                .replace("{time}", timeText);

        Component component = ColorUtil.translate(rendered);

        if (mode.usesBossBar() && bossBar != null) {
            bossBar.name(component);
            if (config.isBossBarProgressEnabled()) {
                float progress = totalSeconds <= 0 ? 0f
                        : (float) Math.clamp(remainingSeconds / (double) totalSeconds, 0.0, 1.0);
                bossBar.progress(progress);
            }
        }

        if (mode.usesActionBar()) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.sendActionBar(component);
            }
        }
    }

    private void finish() {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("alias", alias == null ? "" : alias);

        String key = (alias == null || alias.isEmpty()) ? "finished-no-alias" : "finished";
        String message = config.getMessage(key, placeholders);
        Bukkit.broadcast(ColorUtil.translate(message));

        cleanup();
    }

    private void cleanup() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        if (bossBar != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.hideBossBar(bossBar);
            }
            bossBar = null;
        }
        active = false;
        mode = null;
        alias = null;
        totalSeconds = 0;
        endMillis = 0;
    }

    // Muestra la bossbar a jugadores que se conectan mientras hay una cuenta atras activa
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (active && mode != null && mode.usesBossBar() && bossBar != null) {
            event.getPlayer().showBossBar(bossBar);
        }
    }
}