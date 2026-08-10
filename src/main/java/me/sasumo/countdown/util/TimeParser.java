package me.sasumo.countdown.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parsea strings tipo "1h5m10s", "1h", "30m", "45s" a segundos totales.
 */
public final class TimeParser {

    public static final long MAX_SECONDS = 24 * 60 * 60L; // 24h

    private static final Pattern PATTERN =
            Pattern.compile("(?i)^(?:(\\d+)h)?(?:(\\d+)m)?(?:(\\d+)s)?$");

    private TimeParser() {
    }

    public static class TimeParseException extends Exception {
        public TimeParseException(String message) {
            super(message);
        }
    }

    /**
     * @param input texto tipo "1h5m10s"
     * @return segundos totales
     * @throws TimeParseException si el formato es invalido, es 0, o supera 24h
     */
    public static long parseSeconds(String input) throws TimeParseException {
        if (input == null || input.isEmpty()) {
            throw new TimeParseException("empty");
        }
        Matcher matcher = PATTERN.matcher(input.trim());
        if (!matcher.matches()) {
            throw new TimeParseException("format");
        }
        String h = matcher.group(1);
        String m = matcher.group(2);
        String s = matcher.group(3);

        if (h == null && m == null && s == null) {
            throw new TimeParseException("format");
        }

        long total = 0;
        try {
            if (h != null) total += Long.parseLong(h) * 3600L;
            if (m != null) total += Long.parseLong(m) * 60L;
            if (s != null) total += Long.parseLong(s);
        } catch (NumberFormatException ex) {
            throw new TimeParseException("format");
        }

        if (total == 0) {
            throw new TimeParseException("zero");
        }
        if (total > MAX_SECONDS) {
            throw new TimeParseException("max");
        }
        return total;
    }

    /**
     * Formatea segundos restantes como HH:mm:ss o mm:ss segun corresponda.
     */
    public static String format(long remainingSeconds, String pattern) {
        long h = remainingSeconds / 3600;
        long m = (remainingSeconds % 3600) / 60;
        long s = remainingSeconds % 60;

        return pattern
                .replace("HH", String.format("%02d", h))
                .replace("mm", String.format("%02d", m))
                .replace("ss", String.format("%02d", s));
    }
}
