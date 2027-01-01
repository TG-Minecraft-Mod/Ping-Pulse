package dev.guardians.pingpulse.core;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Self-drawn Ping Pulse settings screen with Simple & Advanced tabs, color picker,
 * adjustable HUD position/size/opacity, and a live Tablist + HUD preview.
 */
public final class Menu {
    public enum Key {
        BACKSPACE, ENTER, TAB, OTHER
    }

    public interface Host {
        void close();

        void clickSound();
    }

    private static final int BG_DIM = 0x99120820;
    private static final int PANEL_BG = 0xF21D1430;
    private static final int CARD_BG = 0xFF241939;
    private static final int BORDER = 0xFF4B3675;
    private static final int ACCENT = 0xFFB892FF;
    private static final int ACCENT_DIM = 0xFF5B3F94;
    private static final int TEXT = 0xFFF2F5FA;
    private static final int MUTED = 0xFFB5A7CE;
    private static final int BTN = 0xFF2B1F45;
    private static final int BTN_HOVER = 0xFF3C2B61;

    private static final int[] SWATCHES = {
        0x55FF55, 0x55FFFF, 0xFFFF55, 0xFFAA00, 0xFF5555, 0xD57BFF, 0xFFFFFF, 0x121622
    };

    private static final String[] SAMPLE_NAMES = {"CampKeeper", "Alex", "SkyBuilder", "VoidWalker", "[NPC] Banker"};
    private static final int[] SAMPLE_PINGS = {18, 94, 218, 420, 0};
    private static final int[] SAMPLE_HEADS = {0xFF4CC9F0, 0xFF72EFDD, 0xFFF4A261, 0xFFE76F51, 0xFF8D99AE};
    private static final UUID NPC_UUID = UUID.fromString("00000000-0000-2000-8000-000000000001");
    private static final UUID REAL_UUID = UUID.fromString("00000000-0000-4000-8000-000000000002");

    private final Config cfg;
    private final Host host;
    private final List<Box> clicks = new ArrayList<Box>();
    private final List<Slider> sliders = new ArrayList<Slider>();

    private Slider activeSlider;
    private int scroll;
    private int maxScroll;
    private int selectedColorSlot; // 0=Good,1=Fair,2=Warn,3=High,4=Custom,5=HudBg
    private boolean editingHex;
    private String hexBuffer = "";
    private int lastMouseX;
    private int lastMouseY;

    public Menu(Config cfg, Host host) {
        this.cfg = cfg;
        this.host = host;
    }

    public void render(Canvas c, int screenW, int screenH, int mouseX, int mouseY, long nowNanos) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        clicks.clear();
        sliders.clear();

        c.fill(0, 0, screenW, screenH, BG_DIM);

        int panelW = Math.min(444, Math.max(320, screenW - 24));
        int panelH = Math.min(276, Math.max(210, screenH - 20));
        int px = (screenW - panelW) / 2;
        int py = (screenH - panelH) / 2;

        // Outer panel
        c.fill(px, py, px + panelW, py + panelH, PANEL_BG);
        frame(c, px, py, panelW, panelH, BORDER);

        // Header
        int hh = 26;
        c.fill(px + 1, py + 1, px + panelW - 1, py + hh, 0xFF1F0D38);
        c.fill(px + 1, py + hh, px + panelW - 1, py + hh + 1, BORDER);

        c.fill(px + 10, py + 9, px + 16, py + 17, ACCENT);
        c.text("Ping Pulse", px + 21, py + 9, TEXT, true);

        // Mode tabs
        int tabX = px + 92;
        button(c, tabX, py + 5, 52, 16, "Simple", !cfg.advancedTab, () -> {
            cfg.advancedTab = false;
            scroll = 0;
            editingHex = false;
            cfg.save();
        });
        button(c, tabX + 56, py + 5, 62, 16, "Advanced", cfg.advancedTab, () -> {
            cfg.advancedTab = true;
            scroll = 0;
            editingHex = false;
            cfg.save();
        });

        // Header actions
        button(c, px + panelW - 96, py + 5, 42, 16, "Reset", false, () -> {
            editingHex = false;
            cfg.reset();
        });
        button(c, px + panelW - 50, py + 5, 42, 16, "Done", true, () -> {
            cfg.save();
            host.close();
        });

        // Split body: left controls, right live preview
        int bodyTop = py + hh + 6;
        int bodyH = panelH - hh - 12;
        int previewW = Math.min(176, Math.max(138, panelW * 40 / 100));
        int leftX = px + 8;
        int leftW = panelW - previewW - 22;
        int rightX = leftX + leftW + 8;

        renderControls(c, leftX, bodyTop, leftW, bodyH);
        renderPreview(c, rightX, bodyTop, previewW, bodyH, nowNanos);
    }

    private void renderControls(Canvas c, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, CARD_BG);
        frame(c, x, y, w, h, BORDER);

        int pad = 7;
        int innerX = x + pad;
        int innerW = w - pad * 2 - 4;
        int cursor = y + pad - scroll;
        int minY = y + 2;
        int maxY = y + h - 2;

        if (!cfg.advancedTab) {
            cursor = toggleRow(c, innerX, cursor, innerW, minY, maxY, "Mod Enabled", cfg.enabled, () -> {
                cfg.enabled = !cfg.enabled;
                cfg.save();
            });
            cursor = toggleRow(c, innerX, cursor, innerW, minY, maxY, "Tablist Numeric Ping", cfg.tablistEnabled, () -> {
                cfg.tablistEnabled = !cfg.tablistEnabled;
                cfg.save();
            });
            cursor = toggleRow(c, innerX, cursor, innerW, minY, maxY, "Show Vanilla Ping Bars", cfg.showPingBars, () -> {
                cfg.showPingBars = !cfg.showPingBars;
                cfg.save();
            });
            cursor = toggleRow(c, innerX, cursor, innerW, minY, maxY, "Hide Fake Players / NPCs", cfg.hideFakePlayers, () -> {
                cfg.hideFakePlayers = !cfg.hideFakePlayers;
                cfg.save();
            });
            cursor = toggleRow(c, innerX, cursor, innerW, minY, maxY, "HUD Ping Badge", cfg.hudEnabled, () -> {
                cfg.hudEnabled = !cfg.hudEnabled;
                cfg.save();
            });
            cursor = modeRow(c, innerX, cursor, innerW, minY, maxY);
            cursor = sliderRow(c, innerX, cursor, innerW, minY, maxY, "HUD Pos X",
                Math.round(cfg.hudX * 100) + "%", cfg.hudX, 0.0f, 1.0f, v -> {
                    cfg.hudX = v;
                    cfg.save();
                });
            cursor = sliderRow(c, innerX, cursor, innerW, minY, maxY, "HUD Pos Y",
                Math.round(cfg.hudY * 100) + "%", cfg.hudY, 0.0f, 1.0f, v -> {
                    cfg.hudY = v;
                    cfg.save();
                });
            cursor = sliderRow(c, innerX, cursor, innerW, minY, maxY, "HUD Size",
                String.format(java.util.Locale.ROOT, "%.2fx", cfg.hudScale), cfg.hudScale, 0.5f, 2.0f, v -> {
                    cfg.hudScale = v;
                    cfg.save();
                });
            cursor = sliderRow(c, innerX, cursor, innerW, minY, maxY, "HUD Opacity",
                Math.round(cfg.hudOpacity * 100) + "%", cfg.hudOpacity, 0.15f, 1.0f, v -> {
                    cfg.hudOpacity = v;
                    cfg.save();
                });
            cursor = sliderRow(c, innerX, cursor, innerW, minY, maxY, "Text Opacity",
                Math.round(cfg.textOpacity * 100) + "%", cfg.textOpacity, 0.25f, 1.0f, v -> {
                    cfg.textOpacity = v;
                    cfg.save();
                });
        } else {
            cursor = formatRow(c, innerX, cursor, innerW, minY, maxY);
            cursor = toggleRow(c, innerX, cursor, innerW, minY, maxY, "Text Drop Shadow", cfg.shadow, () -> {
                cfg.shadow = !cfg.shadow;
                cfg.save();
            });
            cursor = toggleRow(c, innerX, cursor, innerW, minY, maxY, "Show HUD in Singleplayer", cfg.hudShowInSingleplayer, () -> {
                cfg.hudShowInSingleplayer = !cfg.hudShowInSingleplayer;
                cfg.save();
            });
            cursor = sliderRow(c, innerX, cursor, innerW, minY, maxY, "Good Threshold",
                "<= " + cfg.goodMax + "ms", cfg.goodMax, 10, 300, v -> {
                    cfg.goodMax = Math.round(v);
                    cfg.normalizeThresholds();
                    cfg.save();
                });
            cursor = sliderRow(c, innerX, cursor, innerW, minY, maxY, "Fair Threshold",
                "<= " + cfg.fairMax + "ms", cfg.fairMax, 20, 500, v -> {
                    cfg.fairMax = Math.round(v);
                    cfg.normalizeThresholds();
                    cfg.save();
                });
            cursor = sliderRow(c, innerX, cursor, innerW, minY, maxY, "Warn Threshold",
                "<= " + cfg.warnMax + "ms", cfg.warnMax, 50, 1000, v -> {
                    cfg.warnMax = Math.round(v);
                    cfg.normalizeThresholds();
                    cfg.save();
                });
            cursor = colorSection(c, innerX, cursor, innerW, minY, maxY);
        }

        int contentH = (cursor + scroll) - (y + pad);
        maxScroll = Math.max(0, contentH - (h - pad * 2));
        if (scroll > maxScroll) scroll = maxScroll;
        if (maxScroll > 0) {
            int trackH = h - 10;
            int thumbH = Math.max(20, trackH * (h - pad * 2) / Math.max(1, contentH));
            int thumbY = y + 5 + (trackH - thumbH) * scroll / maxScroll;
            c.fill(x + w - 5, y + 5, x + w - 3, y + h - 5, 0xFF120820);
            c.fill(x + w - 5, thumbY, x + w - 3, thumbY + thumbH, ACCENT_DIM);
        }
    }

    private int toggleRow(Canvas c, int x, int y, int w, int minY, int maxY, String label, boolean on, Runnable action) {
        int rowH = 16;
        if (y >= minY && y + rowH <= maxY) {
            c.text(label, x, y + 4, TEXT, false);
            int bw = 36;
            int bx = x + w - bw;
            boolean hov = inside(lastMouseX, lastMouseY, bx, y + 1, bw, 14);
            int bg = on ? (hov ? 0xFF2E8B57 : 0xFF226F45) : (hov ? BTN_HOVER : BTN);
            c.fill(bx, y + 1, bx + bw, y + 15, bg);
            frame(c, bx, y + 1, bw, 14, on ? 0xFF55FF55 : BORDER);
            String val = on ? "ON" : "OFF";
            c.text(val, bx + (bw - c.textWidth(val)) / 2, y + 4, on ? 0xFFFFFFFF : MUTED, false);
            clicks.add(new Box(bx, y + 1, bw, 14, action));
        }
        return y + rowH + 2;
    }

    private int modeRow(Canvas c, int x, int y, int w, int minY, int maxY) {
        int rowH = 18;
        if (y >= minY && y + rowH <= maxY) {
            c.text("Color", x, y + 5, TEXT, false);
            Config.ColorMode[] modes = Config.ColorMode.values();
            int segW = 48;
            int startX = x + w - (segW * 3 + 4);
            for (int i = 0; i < modes.length; i++) {
                final Config.ColorMode m = modes[i];
                int bx = startX + i * (segW + 2);
                button(c, bx, y + 1, segW, 15, m.label, cfg.colorMode == m, () -> {
                    cfg.colorMode = m;
                    cfg.save();
                });
            }
        }
        return y + rowH + 2;
    }

    private int formatRow(Canvas c, int x, int y, int w, int minY, int maxY) {
        int rowH = 18;
        if (y >= minY && y + rowH <= maxY) {
            c.text("Format", x, y + 5, TEXT, false);
            int bw = 72;
            int bx = x + w - bw;
            button(c, bx, y + 1, bw, 15, cfg.format, false, () -> {
                int idx = 0;
                for (int i = 0; i < Config.FORMAT_PRESETS.length; i++) {
                    if (Config.FORMAT_PRESETS[i].equals(cfg.format)) {
                        idx = (i + 1) % Config.FORMAT_PRESETS.length;
                        break;
                    }
                }
                cfg.format = Config.FORMAT_PRESETS[idx];
                cfg.save();
            });
        }
        return y + rowH + 2;
    }

    private int sliderRow(Canvas c, int x, int y, int w, int minY, int maxY, String label, String valText,
                          float current, float min, float max, FloatConsumer onChange) {
        int rowH = 20;
        if (y >= minY && y + rowH <= maxY) {
            c.text(label, x, y + 1, TEXT, false);
            c.text(valText, x + w - c.textWidth(valText), y + 1, ACCENT, false);
            int sy = y + 11;
            int sh = 5;
            c.fill(x, sy, x + w, sy + sh, 0xFF120820);
            frame(c, x, sy, w, sh, BORDER);
            float t = Config.clamp((current - min) / Math.max(0.0001f, max - min), 0.0f, 1.0f);
            int fillW = Math.round((w - 2) * t);
            c.fill(x + 1, sy + 1, x + 1 + fillW, sy + sh - 1, ACCENT);
            int knobX = x + Math.round((w - 4) * t);
            c.fill(knobX, sy - 1, knobX + 4, sy + sh + 1, 0xFFFFFFFF);
            sliders.add(new Slider(x, sy - 3, w, sh + 6, min, max, onChange));
        }
        return y + rowH + 2;
    }

    private int colorSection(Canvas c, int x, int y, int w, int minY, int maxY) {
        int sectionH = 52;
        if (y >= minY && y + sectionH <= maxY) {
            c.text("Palette", x, y + 1, MUTED, false);
            String[] names = {"Good", "Fair", "Warn", "High", "Cust", "BG"};
            int bw = (w - 10) / 6;
            for (int i = 0; i < names.length; i++) {
                final int slot = i;
                int bx = x + i * (bw + 2);
                boolean sel = selectedColorSlot == i;
                c.fill(bx, y + 11, bx + bw, y + 25, sel ? ACCENT_DIM : BTN);
                frame(c, bx, y + 11, bw, 14, sel ? ACCENT : BORDER);
                c.fill(bx + 2, y + 13, bx + 5, y + 23, 0xFF000000 | colorSlot(i));
                c.text(names[i], bx + 7, y + 14, TEXT, false);
                clicks.add(new Box(bx, y + 11, bw, 14, () -> {
                    selectedColorSlot = slot;
                    editingHex = false;
                }));
            }
            // Swatches
            int sy = y + 29;
            for (int i = 0; i < SWATCHES.length; i++) {
                final int sw = SWATCHES[i];
                int sx = x + i * 16;
                c.fill(sx, sy, sx + 13, sy + 12, 0xFF000000 | sw);
                frame(c, sx, sy, 13, 12, colorSlot(selectedColorSlot) == sw ? 0xFFFFFFFF : BORDER);
                clicks.add(new Box(sx, sy, 13, 12, () -> {
                    setColorSlot(selectedColorSlot, sw);
                    editingHex = false;
                    cfg.save();
                }));
            }
            // Hex box
            int hx = x + SWATCHES.length * 16 + 4;
            int hw = Math.max(50, x + w - hx);
            c.fill(hx, sy, hx + hw, sy + 12, editingHex ? 0xFF120820 : BTN);
            frame(c, hx, sy, hw, 12, editingHex ? ACCENT : BORDER);
            String shown = "#" + (editingHex ? hexBuffer + "_" : Config.hex(colorSlot(selectedColorSlot)));
            c.text(shown, hx + 3, sy + 2, TEXT, false);
            clicks.add(new Box(hx, sy, hw, 12, () -> {
                editingHex = true;
                hexBuffer = Config.hex(colorSlot(selectedColorSlot));
            }));
            c.text("Click swatch or #hex to edit", x, y + 43, MUTED, false);
        }
        return y + sectionH + 2;
    }

    private void renderPreview(Canvas c, int x, int y, int w, int h, long nowNanos) {
        c.fill(x, y, x + w, y + h, CARD_BG);
        frame(c, x, y, w, h, BORDER);

        c.text("Live Preview", x + 7, y + 6, ACCENT, true);

        // Top: Tablist preview
        int tabX = x + 6;
        int tabY = y + 19;
        int tabW = w - 12;
        int rowH = 13;
        int tabH = SAMPLE_NAMES.length * rowH + 8;
        c.fill(tabX, tabY, tabX + tabW, tabY + tabH, 0xCC120820);
        frame(c, tabX, tabY, tabW, tabH, 0xFF4B3675);

        for (int i = 0; i < SAMPLE_NAMES.length; i++) {
            int ry = tabY + 4 + i * rowH;
            int slotX = tabX + 4;
            int slotW = tabW - 8;
            c.fill(slotX, ry, slotX + slotW, ry + 11, 0x663C2B61);
            // Mini player head icon
            c.fill(slotX + 2, ry + 2, slotX + 9, ry + 9, SAMPLE_HEADS[i]);
            c.text(SAMPLE_NAMES[i], slotX + 12, ry + 2, 0xFFE6ECF5, cfg.shadow);

            boolean isNpc = i == SAMPLE_NAMES.length - 1;
            boolean suppressBars = Renderer.drawTabPing(
                c, cfg, slotW - 2, slotX, ry + 2,
                SAMPLE_PINGS[i], isNpc ? NPC_UUID : REAL_UUID, i == 0
            );
            if (!suppressBars) {
                Renderer.drawMiniBars(c, slotX + slotW - 12, ry + 2, SAMPLE_PINGS[i]);
            }
        }

        // Bottom: HUD Badge preview
        int hudLabelY = tabY + tabH + 8;
        c.text("HUD Badge", x + 7, hudLabelY, MUTED, false);

        int boxX = x + 6;
        int boxY = hudLabelY + 12;
        int boxW = w - 12;
        int boxH = Math.max(46, y + h - boxY - 6);
        // Night-camp gradient backdrop
        int mid = boxY + boxH * 62 / 100;
        c.fill(boxX, boxY, boxX + boxW, mid, 0xFF1A1432);
        c.fill(boxX, mid, boxX + boxW, boxY + boxH, 0xFF13221D);
        frame(c, boxX, boxY, boxW, boxH, 0xFF4B3675);

        if (cfg.enabled && cfg.hudEnabled) {
            int pulseMs = 18 + (int) ((nowNanos / 1_200_000_000L) % 4) * 75;
            c.push();
            try {
                c.translate(boxX, boxY);
                Renderer.drawHudBadge(c, cfg, boxW, boxH, pulseMs, false);
            } finally {
                c.pop();
            }
        } else {
            String off = "HUD Hidden";
            c.text(off, boxX + (boxW - c.textWidth(off)) / 2, boxY + boxH / 2 - 4, MUTED, false);
        }
    }

    public boolean mouseDown(double x, double y, int button) {
        if (button != 0) return false;
        for (Slider s : sliders) {
            if (inside(x, y, s.x, s.y, s.w, s.h)) {
                activeSlider = s;
                editingHex = false;
                s.apply(x);
                host.clickSound();
                return true;
            }
        }
        for (Box b : clicks) {
            if (inside(x, y, b.x, b.y, b.w, b.h)) {
                b.action.run();
                host.clickSound();
                return true;
            }
        }
        editingHex = false;
        return false;
    }

    public boolean mouseDrag(double x) {
        if (activeSlider == null) return false;
        activeSlider.apply(x);
        return true;
    }

    public void mouseUp() {
        activeSlider = null;
    }

    public boolean scroll(double amount) {
        if (maxScroll <= 0 || amount == 0) return false;
        int step = amount > 0 ? -16 : 16;
        scroll = Config.clamp(scroll + step, 0, maxScroll);
        return true;
    }

    public boolean key(Key key) {
        if (key == Key.TAB && !editingHex) {
            cfg.advancedTab = !cfg.advancedTab;
            scroll = 0;
            cfg.save();
            host.clickSound();
            return true;
        }
        if (!editingHex) return false;
        if (key == Key.BACKSPACE) {
            if (!hexBuffer.isEmpty()) hexBuffer = hexBuffer.substring(0, hexBuffer.length() - 1);
            return true;
        }
        if (key == Key.ENTER) {
            commitHex();
            return true;
        }
        return false;
    }

    public boolean typed(char ch) {
        if (!editingHex) return false;
        char u = Character.toUpperCase(ch);
        if ((u >= '0' && u <= '9') || (u >= 'A' && u <= 'F')) {
            if (hexBuffer.length() < 6) hexBuffer += u;
            if (hexBuffer.length() == 6) commitHex();
            return true;
        }
        return false;
    }

    public void closed() {
        if (editingHex) commitHex();
        cfg.save();
    }

    private void commitHex() {
        if (hexBuffer.length() == 6) {
            setColorSlot(selectedColorSlot, Config.parseHex(hexBuffer, colorSlot(selectedColorSlot)));
            cfg.save();
        }
        editingHex = false;
    }

    private int colorSlot(int slot) {
        switch (slot) {
            case 0: return cfg.colorGood;
            case 1: return cfg.colorFair;
            case 2: return cfg.colorWarn;
            case 3: return cfg.colorHigh;
            case 4: return cfg.colorCustom;
            default: return cfg.hudBgColor;
        }
    }

    private void setColorSlot(int slot, int rgb) {
        switch (slot) {
            case 0: cfg.colorGood = rgb; break;
            case 1: cfg.colorFair = rgb; break;
            case 2: cfg.colorWarn = rgb; break;
            case 3: cfg.colorHigh = rgb; break;
            case 4: cfg.colorCustom = rgb; break;
            default: cfg.hudBgColor = rgb; break;
        }
    }

    private void button(Canvas c, int x, int y, int w, int h, String label, boolean active, Runnable action) {
        boolean hov = inside(lastMouseX, lastMouseY, x, y, w, h);
        int bg = active ? ACCENT_DIM : (hov ? BTN_HOVER : BTN);
        c.fill(x, y, x + w, y + h, bg);
        frame(c, x, y, w, h, active ? ACCENT : BORDER);
        c.text(label, x + (w - c.textWidth(label)) / 2, y + (h - 8) / 2, TEXT, false);
        clicks.add(new Box(x, y, w, h, action));
    }

    private static void frame(Canvas c, int x, int y, int w, int h, int color) {
        c.fill(x, y, x + w, y + 1, color);
        c.fill(x, y + h - 1, x + w, y + h, color);
        c.fill(x, y + 1, x + 1, y + h - 1, color);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private interface FloatConsumer {
        void accept(float v);
    }

    private static final class Box {
        final int x, y, w, h;
        final Runnable action;

        Box(int x, int y, int w, int h, Runnable action) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.action = action;
        }
    }

    private static final class Slider {
        final int x, y, w, h;
        final float min, max;
        final FloatConsumer onChange;

        Slider(int x, int y, int w, int h, float min, float max, FloatConsumer onChange) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
        }

        void apply(double mx) {
            float t = Config.clamp((float) ((mx - x) / Math.max(1, w)), 0.0f, 1.0f);
            onChange.accept(min + t * (max - min));
        }
    }
}
