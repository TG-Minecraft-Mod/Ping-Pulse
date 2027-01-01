package dev.guardians.pingpulse.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/** Client settings for Ping Pulse, stored as a plain .properties file. */
public final class Config {
    public enum ColorMode {
        AUTO("Auto"),
        GRADIENT("Gradient"),
        CUSTOM("Custom");

        public final String label;

        ColorMode(String label) {
            this.label = label;
        }

        public static ColorMode parse(String value) {
            if (value == null) return AUTO;
            for (ColorMode m : values()) {
                if (m.name().equalsIgnoreCase(value.trim())) return m;
            }
            return AUTO;
        }
    }

    public static final String[] FORMAT_PRESETS = {"%dms", "%d ms", "[%dms]", "(%d)"};

    private final File file;

    public boolean enabled = true;
    public boolean tablistEnabled = true;
    public boolean showPingBars = false;
    public boolean hideFakePlayers = true;
    public boolean hudEnabled = true;
    public boolean hudShowInSingleplayer = true;
    public boolean shadow = true;
    public boolean advancedTab = false;

    public ColorMode colorMode = ColorMode.AUTO;
    public String format = "%dms";

    public float hudX = 0.985f;
    public float hudY = 0.03f;
    public float hudScale = 1.0f;
    public float hudOpacity = 0.78f;
    public float textOpacity = 1.0f;

    public int goodMax = 75;
    public int fairMax = 150;
    public int warnMax = 300;

    public int colorGood = 0x55FF55;
    public int colorFair = 0xFFFF55;
    public int colorWarn = 0xFFAA00;
    public int colorHigh = 0xFF5555;
    public int colorCustom = 0x55FFFF;
    public int hudBgColor = 0x121622;

    public Config(File file) {
        this.file = file;
    }

    public static Config load(File file) {
        Config cfg = new Config(file);
        if (file == null || !file.isFile()) return cfg;
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream(file)) {
            p.load(in);
        } catch (IOException | IllegalArgumentException ignored) {
            // Properties.load throws IllegalArgumentException for malformed Unicode escapes.
            return cfg;
        }
        cfg.enabled = bool(p, "enabled", cfg.enabled);
        cfg.tablistEnabled = bool(p, "tablistEnabled", cfg.tablistEnabled);
        cfg.showPingBars = bool(p, "showPingBars", cfg.showPingBars);
        cfg.hideFakePlayers = bool(p, "hideFakePlayers", cfg.hideFakePlayers);
        cfg.hudEnabled = bool(p, "hudEnabled", cfg.hudEnabled);
        cfg.hudShowInSingleplayer = bool(p, "hudShowInSingleplayer", cfg.hudShowInSingleplayer);
        cfg.shadow = bool(p, "shadow", cfg.shadow);
        cfg.advancedTab = bool(p, "advancedTab", cfg.advancedTab);

        cfg.colorMode = ColorMode.parse(p.getProperty("colorMode"));
        cfg.format = PingMath.sanitizeFormat(p.getProperty("format", cfg.format));

        cfg.hudX = clamp(flt(p, "hudX", cfg.hudX), 0.0f, 1.0f);
        cfg.hudY = clamp(flt(p, "hudY", cfg.hudY), 0.0f, 1.0f);
        cfg.hudScale = clamp(flt(p, "hudScale", cfg.hudScale), 0.5f, 2.0f);
        cfg.hudOpacity = clamp(flt(p, "hudOpacity", cfg.hudOpacity), 0.15f, 1.0f);
        cfg.textOpacity = clamp(flt(p, "textOpacity", cfg.textOpacity), 0.25f, 1.0f);

        cfg.goodMax = clamp(num(p, "goodMax", cfg.goodMax), 10, 300);
        cfg.fairMax = clamp(num(p, "fairMax", cfg.fairMax), cfg.goodMax + 10, 500);
        cfg.warnMax = clamp(num(p, "warnMax", cfg.warnMax), cfg.fairMax + 10, 1000);

        cfg.colorGood = rgb(p, "colorGood", cfg.colorGood);
        cfg.colorFair = rgb(p, "colorFair", cfg.colorFair);
        cfg.colorWarn = rgb(p, "colorWarn", cfg.colorWarn);
        cfg.colorHigh = rgb(p, "colorHigh", cfg.colorHigh);
        cfg.colorCustom = rgb(p, "colorCustom", cfg.colorCustom);
        cfg.hudBgColor = rgb(p, "hudBgColor", cfg.hudBgColor);
        return cfg;
    }

    public void reset() {
        enabled = true;
        tablistEnabled = true;
        showPingBars = false;
        hideFakePlayers = true;
        hudEnabled = true;
        hudShowInSingleplayer = true;
        shadow = true;
        colorMode = ColorMode.AUTO;
        format = "%dms";
        hudX = 0.985f;
        hudY = 0.03f;
        hudScale = 1.0f;
        hudOpacity = 0.78f;
        textOpacity = 1.0f;
        goodMax = 75;
        fairMax = 150;
        warnMax = 300;
        colorGood = 0x55FF55;
        colorFair = 0xFFFF55;
        colorWarn = 0xFFAA00;
        colorHigh = 0xFF5555;
        colorCustom = 0x55FFFF;
        hudBgColor = 0x121622;
        save();
    }

    public void normalizeThresholds() {
        goodMax = clamp(goodMax, 10, 300);
        fairMax = clamp(fairMax, goodMax + 10, 500);
        warnMax = clamp(warnMax, fairMax + 10, 1000);
    }

    public void save() {
        if (file == null) return;
        normalizeThresholds();
        format = PingMath.sanitizeFormat(format);
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("tablistEnabled", Boolean.toString(tablistEnabled));
        p.setProperty("showPingBars", Boolean.toString(showPingBars));
        p.setProperty("hideFakePlayers", Boolean.toString(hideFakePlayers));
        p.setProperty("hudEnabled", Boolean.toString(hudEnabled));
        p.setProperty("hudShowInSingleplayer", Boolean.toString(hudShowInSingleplayer));
        p.setProperty("shadow", Boolean.toString(shadow));
        p.setProperty("advancedTab", Boolean.toString(advancedTab));
        p.setProperty("colorMode", colorMode.name());
        p.setProperty("format", format);
        p.setProperty("hudX", String.format(java.util.Locale.ROOT, "%.3f", hudX));
        p.setProperty("hudY", String.format(java.util.Locale.ROOT, "%.3f", hudY));
        p.setProperty("hudScale", String.format(java.util.Locale.ROOT, "%.2f", hudScale));
        p.setProperty("hudOpacity", String.format(java.util.Locale.ROOT, "%.2f", hudOpacity));
        p.setProperty("textOpacity", String.format(java.util.Locale.ROOT, "%.2f", textOpacity));
        p.setProperty("goodMax", Integer.toString(goodMax));
        p.setProperty("fairMax", Integer.toString(fairMax));
        p.setProperty("warnMax", Integer.toString(warnMax));
        p.setProperty("colorGood", hex(colorGood));
        p.setProperty("colorFair", hex(colorFair));
        p.setProperty("colorWarn", hex(colorWarn));
        p.setProperty("colorHigh", hex(colorHigh));
        p.setProperty("colorCustom", hex(colorCustom));
        p.setProperty("hudBgColor", hex(hudBgColor));

        File parent = file.getParentFile();
        if (parent != null) parent.mkdirs();
        File part = new File(file.getPath() + ".part");
        try (FileOutputStream out = new FileOutputStream(part)) {
            p.store(out, "Ping Pulse configuration");
        } catch (IOException ignored) {
            return;
        }
        try {
            Files.move(part.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException fallback) {
            try {
                Files.move(part.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                // Keep gameplay smooth if filesystem is read-only.
            }
        }
    }

    public static String hex(int rgb) {
        return String.format(java.util.Locale.ROOT, "%06X", rgb & 0xFFFFFF);
    }

    public static int parseHex(String text, int fallback) {
        if (text == null) return fallback;
        String clean = text.trim();
        if (clean.startsWith("#")) clean = clean.substring(1);
        if (clean.length() != 6) return fallback;
        try {
            return Integer.parseInt(clean, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static boolean bool(Properties p, String k, boolean d) {
        String v = p.getProperty(k);
        return v == null ? d : Boolean.parseBoolean(v.trim());
    }

    private static int num(Properties p, String k, int d) {
        String v = p.getProperty(k);
        if (v == null) return d;
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return d;
        }
    }

    private static float flt(Properties p, String k, float d) {
        String v = p.getProperty(k);
        if (v == null) return d;
        try {
            float parsed = Float.parseFloat(v.trim());
            return Float.isNaN(parsed) || Float.isInfinite(parsed) ? d : parsed;
        } catch (NumberFormatException e) {
            return d;
        }
    }

    private static int rgb(Properties p, String k, int d) {
        return parseHex(p.getProperty(k), d);
    }

    static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}
