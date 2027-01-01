package dev.guardians.pingpulse.core;

import java.util.UUID;

/** Shared rendering for tablist numeric ping and the customizable HUD ping badge. */
public final class Renderer {
    private Renderer() {
    }

    /**
     * Draws numeric ping inside a tablist slot.
     *
     * @return true if vanilla ping bars should be suppressed (either replaced by text or hidden for fake players).
     */
    public static boolean drawTabPing(Canvas c, Config cfg, int slotWidth, int x, int y,
                                      int pingMs, UUID uuid, boolean isSelf) {
        if (!cfg.enabled || !cfg.tablistEnabled) return false;
        if (PingMath.isFakeEntry(pingMs, uuid, isSelf, cfg.hideFakePlayers)) {
            return true;
        }
        String text = PingMath.formatPing(cfg.format, pingMs);
        int textW = c.textWidth(text);
        int argb = PingMath.colorFor(cfg, pingMs);
        int rightEdge = x + slotWidth - (cfg.showPingBars ? 13 : 1);
        c.text(text, rightEdge - textW, y, argb, cfg.shadow);
        return !cfg.showPingBars;
    }

    /** Draws the optional HUD ping badge anchored within screen bounds. */
    public static void drawHudBadge(Canvas c, Config cfg, int screenW, int screenH,
                                    int pingMs, boolean singleplayer) {
        if (!cfg.enabled || !cfg.hudEnabled) return;
        if (singleplayer && !cfg.hudShowInSingleplayer) return;

        String label = singleplayer && pingMs <= 0 ? "Local" : PingMath.formatPing(cfg.format, pingMs);
        int color = singleplayer && pingMs <= 0
            ? PingMath.withAlpha(cfg.colorGood, cfg.textOpacity)
            : PingMath.colorFor(cfg, pingMs);
        int bars = singleplayer && pingMs <= 0 ? 3 : PingMath.signalBars(cfg, pingMs);

        int textW = c.textWidth(label);
        int iconW = 11;
        int padX = 5;
        int padY = 4;
        int boxW = padX + iconW + 4 + textW + padX;
        int boxH = padY + 8 + padY;

        float scale = cfg.hudScale;
        float scaledW = boxW * scale;
        float scaledH = boxH * scale;
        int margin = 4;
        float availW = Math.max(0.0f, screenW - scaledW - margin * 2);
        float availH = Math.max(0.0f, screenH - scaledH - margin * 2);
        float drawX = margin + cfg.hudX * availW;
        float drawY = margin + cfg.hudY * availH;

        int bg = PingMath.withAlpha(cfg.hudBgColor, cfg.hudOpacity);
        int border = PingMath.withAlpha(color & 0xFFFFFF, Math.min(1.0f, cfg.hudOpacity * 0.85f));
        int barOff = PingMath.withAlpha(0x3A4154, cfg.textOpacity * 0.65f);

        c.push();
        try {
            c.translate(drawX, drawY);
            c.scale(scale);
            c.fill(0, 0, boxW, boxH, bg);
            // Crisp 1px accent frame
            c.fill(0, 0, boxW, 1, border);
            c.fill(0, boxH - 1, boxW, boxH, border);
            c.fill(0, 1, 1, boxH - 1, border);
            c.fill(boxW - 1, 1, boxW, boxH - 1, border);

            // 3-bar signal icon
            int bx = padX;
            int baseY = boxH - padY;
            c.fill(bx, baseY - 3, bx + 2, baseY, bars >= 1 ? color : barOff);
            c.fill(bx + 3, baseY - 5, bx + 5, baseY, bars >= 2 ? color : barOff);
            c.fill(bx + 6, baseY - 8, bx + 8, baseY, bars >= 3 ? color : barOff);

            c.text(label, padX + iconW + 2, padY, color, cfg.shadow);
        } finally {
            c.pop();
        }
    }

    /** Mini vanilla-style 5-bar icon used inside the Settings live tablist preview. */
    static void drawMiniBars(Canvas c, int x, int y, int pingMs) {
        int active = pingMs < 0 ? 0 : pingMs < 150 ? 5 : pingMs < 300 ? 4 : pingMs < 600 ? 3 : 2;
        int on = 0xFF55FF55;
        int off = 0xFF3E4452;
        for (int i = 0; i < 5; i++) {
            int h = 2 + i;
            int bx = x + i * 2;
            c.fill(bx, y + 7 - h, bx + 1, y + 7, i < active ? on : off);
        }
    }
}
