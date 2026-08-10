package me.sasumo.countdown.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ColorUtil {

    private static final Pattern HEX_TAG = Pattern.compile("(?i)<#([0-9A-F]{6})>");
    private static final Pattern HEX_BARE = Pattern.compile("(?i)(?<!&)#([0-9A-F]{6})\\b");

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .build();

    private ColorUtil() {
    }

    public static Component translate(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        String normalized = HEX_TAG.matcher(input).replaceAll("&#$1");
        normalized = replaceBareHex(normalized);
        return SERIALIZER.deserialize(normalized);
    }

    private static String replaceBareHex(String input) {
        Matcher matcher = HEX_BARE.matcher(input);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(sb, Matcher.quoteReplacement("&#" + matcher.group(1)));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}