package dev.guardians.pingpulse.core;

import java.util.UUID;

/** Pure formatting, fake-player detection, and color math for Ping Pulse. */
public final class PingMath {
    private PingMath() {
    }

    /**
     * Sanitizes user format strings so invalid printf tokens can never crash rendering.
     * Supports %d and {ping}; falls back to "%dms" if blank or missing a placeholder.
     */
    public static String sanitizeFormat(String raw) {
        if (raw == null) return "%dms";
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > 16) return "%dms";
        if (!trimmed.contains("%d") && !trimmed.contains("{ping}")) return "%dms";
        return trimmed;
    }

    /** Formats a latency value in milliseconds without ever throwing IllegalFormatException. */
    public static String formatPing(String format, int pingMs) {
        int safePing = Math.max(0, Math.min(pingMs, 99999));
        String f = sanitizeFormat(format);
        String num = Integer.toString(safePing);
        String out = f.replace("{ping}", num).replace("%d", num);
        return out.replace("%%", "%");
    }

    /**
     * Detects NPC/fake tablist rows (Citizens/Hypixel SkyBlock/TAB dummy entries):
     * - negative latency
     * - UUID version 2 (standard NPC/fake-player marker)
     * - 0ms latency for non-self players (real remote players have >0ms latency)
     */
    public static boolean isFakeEntry(int pingMs, UUID uuid, boolean isSelf, boolean hideFakePlayers) {
        if (!hideFakePlayers) return false;
        if (pingMs < 0) return true;
        if (uuid != null && uuid.version() == 2) return true;
        return pingMs == 0 && !isSelf;
    }

    /** Returns ARGB text color for the given latency according to the active color mode. */
    public static int colorFor(Config cfg, int pingMs) {
        int rgb;
        int ms = Math.max(0, pingMs);
        if (cfg.colorMode == Config.ColorMode.CUSTOM) {
            rgb = cfg.colorCustom;
        } else if (cfg.colorMode == Config.ColorMode.GRADIENT) {
            rgb = gradientRgb(cfg, ms);
        } else {
            if (ms <= cfg.goodMax) rgb = cfg.colorGood;
            else if (ms <= cfg.fairMax) rgb = cfg.colorFair;
            else if (ms <= cfg.warnMax) rgb = cfg.colorWarn;
            else rgb = cfg.colorHigh;
        }
        return withAlpha(rgb, cfg.textOpacity);
    }

    public static int signalBars(Config cfg, int pingMs) {
        if (pingMs < 0) return 0;
        if (pingMs <= cfg.goodMax) return 3;
        if (pingMs <= cfg.fairMax) return 2;
        return 1;
    }

    public static int withAlpha(int rgb, float opacity) {
        int a = Math.round(Config.clamp(opacity, 0.0f, 1.0f) * 255.0f);
        if (a < 0x10) a = 0x10;
        if (a > 0xFF) a = 0xFF;
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    private static int gradientRgb(Config cfg, int ms) {
        if (ms <= cfg.goodMax) return cfg.colorGood;
        if (ms <= cfg.fairMax) {
            float t = (float) (ms - cfg.goodMax) / Math.max(1, cfg.fairMax - cfg.goodMax);
            return lerpRgb(cfg.colorGood, cfg.colorFair, t);
        }
        if (ms <= cfg.warnMax) {
            float t = (float) (ms - cfg.fairMax) / Math.max(1, cfg.warnMax - cfg.fairMax);
            return lerpRgb(cfg.colorFair, cfg.colorWarn, t);
        }
        int highCap = Math.max(cfg.warnMax + 100, (int) (cfg.warnMax * 1.5f));
        float t = Math.min(1.0f, (float) (ms - cfg.warnMax) / Math.max(1, highCap - cfg.warnMax));
        return lerpRgb(cfg.colorWarn, cfg.colorHigh, t);
    }

    public static int lerpRgb(int a, int b, float t) {
        float c = Config.clamp(t, 0.0f, 1.0f);
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int r = Math.round(ar + (br - ar) * c);
        int g = Math.round(ag + (bg - ag) * c);
        int bl = Math.round(ab + (bb - ab) * c);
        return (r << 16) | (g << 8) | bl;
    }

    /** Extra horizontal width needed in vanilla PlayerTabOverlay columns beyond the default 13px slot. */
    public static int extraTabWidth(Config cfg, int sampleTextWidth) {
        if (!cfg.enabled || !cfg.tablistEnabled) return 0;
        int needed = sampleTextWidth + (cfg.showPingBars ? 14 : 4);
        return Math.max(0, needed - 13);
    }
}
