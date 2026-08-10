package me.sasumo.countdown.manager;

public enum DisplayMode {
    BOSSBAR,
    ACTIONBAR,
    BOTH;

    public static DisplayMode fromString(String raw) {
        if (raw == null) return null;
        try {
            return DisplayMode.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public boolean usesBossBar() {
        return this == BOSSBAR || this == BOTH;
    }

    public boolean usesActionBar() {
        return this == ACTIONBAR || this == BOTH;
    }
}
