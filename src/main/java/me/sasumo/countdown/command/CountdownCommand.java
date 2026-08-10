package me.sasumo.countdown.command;

import me.sasumo.countdown.config.ConfigManager;
import me.sasumo.countdown.manager.CountdownManager;
import me.sasumo.countdown.manager.DisplayMode;
import me.sasumo.countdown.util.ColorUtil;
import me.sasumo.countdown.util.TimeParser;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CountdownCommand implements CommandExecutor, TabCompleter {

    private final ConfigManager config;
    private final CountdownManager manager;

    public CountdownCommand(ConfigManager config, CountdownManager manager) {
        this.config = config;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NonNull String label, String[] args) {
        if (args.length == 0) {
            send(sender, config.getMessage("usage"));
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("countdown.reload")) {
                send(sender, config.getMessage("no-permission"));
                return true;
            }
            config.reload();
            send(sender, config.getMessage("reloaded"));
            return true;
        }

        if (args[0].equalsIgnoreCase("stop")) {
            if (!sender.hasPermission("countdown.stop")) {
                send(sender, config.getMessage("no-permission"));
                return true;
            }
            if (!manager.stop()) {
                send(sender, config.getMessage("no-active"));
            } else {
                send(sender, config.getMessage("stopped"));
            }
            return true;
        }

        if (!sender.hasPermission("countdown.use")) {
            send(sender, config.getMessage("no-permission"));
            return true;
        }

        DisplayMode mode = DisplayMode.fromString(args[0]);
        if (mode == null) {
            send(sender, config.getMessage("invalid-mode"));
            return true;
        }

        if (args.length < 2) {
            send(sender, config.getMessage("usage"));
            return true;
        }

        if (manager.isActive()) {
            send(sender, config.getMessage("already-active"));
            return true;
        }

        long seconds;
        try {
            seconds = TimeParser.parseSeconds(args[1]);
        } catch (TimeParser.TimeParseException ex) {
            switch (ex.getMessage()) {
                case "max" -> send(sender, config.getMessage("time-too-long"));
                case "zero" -> send(sender, config.getMessage("time-zero"));
                default -> send(sender, config.getMessage("invalid-time"));
            }
            return true;
        }

        String alias = null;
        if (args.length > 2) {
            alias = String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length));
        }

        boolean started = manager.start(mode, seconds, alias);
        if (!started) {
            send(sender, config.getMessage("already-active"));
            return true;
        }

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("mode", mode.name().toLowerCase());
        placeholders.put("time", args[1]);
        send(sender, config.getMessage("started", placeholders));
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String[] args) {
        if (args.length == 1) {
            return filter(List.of("bossbar", "actionbar", "both", "stop", "reload"), args[0]);
        }
        if (args.length == 2 && !args[0].equalsIgnoreCase("stop")) {
            return filter(List.of("30s", "1m", "5m", "10m", "1h"), args[1]);
        }
        return new ArrayList<>();
    }

    private List<String> filter(List<String> options, String current) {
        return options.stream()
                .filter(o -> o.toLowerCase().startsWith(current.toLowerCase()))
                .collect(Collectors.toList());
    }

    private void send(CommandSender sender, String rawMessage) {
        sender.sendMessage(ColorUtil.translate(rawMessage));
    }
}
