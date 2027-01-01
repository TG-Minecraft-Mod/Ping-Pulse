import dev.guardians.pingpulse.core.Canvas;
import dev.guardians.pingpulse.core.Config;
import dev.guardians.pingpulse.core.Menu;
import dev.guardians.pingpulse.core.PingMath;
import dev.guardians.pingpulse.core.Renderer;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Headless unit tests for Ping Pulse core logic. */
public final class CoreTest {
    private static int passed;

    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError("FAIL: " + msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        // 1. Safe format validation (prevents invalid-arg crashes like Better Ping Display #62)
        check("42ms".equals(PingMath.formatPing("%dms", 42)), "default format");
        check("42 ms".equals(PingMath.formatPing("%d ms", 42)), "spaced format");
        check("[120ms]".equals(PingMath.formatPing("[{ping}ms]", 120)), "brace format");
        check("88ms".equals(PingMath.formatPing("%s %z broken", 88)), "invalid printf falls back safely");
        check("88ms".equals(PingMath.formatPing("", 88)), "empty format falls back safely");
        check("0ms".equals(PingMath.formatPing("%dms", -5)), "negative ping clamped");

        // 2. Fake player / NPC detection (Better Ping Display #48)
        UUID realUuid = UUID.fromString("00000000-0000-4000-8000-000000000001");
        UUID npcUuid = UUID.fromString("00000000-0000-2000-8000-000000000002");
        check(PingMath.isFakeEntry(0, realUuid, false, true), "0ms non-self is fake when filter on");
        check(!PingMath.isFakeEntry(0, realUuid, true, true), "0ms self is kept");
        check(PingMath.isFakeEntry(25, npcUuid, false, true), "UUID v2 NPC is fake");
        check(PingMath.isFakeEntry(-1, realUuid, false, true), "negative latency is fake");
        check(!PingMath.isFakeEntry(25, realUuid, false, true), "normal remote player is real");
        check(!PingMath.isFakeEntry(0, npcUuid, false, false), "filter off keeps all entries");

        // 3. Threshold & gradient color modes
        Config cfg = new Config(null);
        check((PingMath.colorFor(cfg, 20) & 0xFFFFFF) == cfg.colorGood, "auto good color");
        check((PingMath.colorFor(cfg, 100) & 0xFFFFFF) == cfg.colorFair, "auto fair color");
        check((PingMath.colorFor(cfg, 220) & 0xFFFFFF) == cfg.colorWarn, "auto warn color");
        check((PingMath.colorFor(cfg, 500) & 0xFFFFFF) == cfg.colorHigh, "auto high color");
        cfg.colorMode = Config.ColorMode.CUSTOM;
        check((PingMath.colorFor(cfg, 500) & 0xFFFFFF) == cfg.colorCustom, "custom color mode");
        cfg.colorMode = Config.ColorMode.GRADIENT;
        int mid = PingMath.colorFor(cfg, 112) & 0xFFFFFF;
        check(mid != cfg.colorGood && mid != cfg.colorFair, "gradient interpolates");

        // 4. Tablist rendering & suppression return value
        cfg.reset();
        MockCanvas mc = new MockCanvas();
        boolean cancelReal = Renderer.drawTabPing(mc, cfg, 100, 10, 20, 45, realUuid, false);
        check(cancelReal, "cancels vanilla bars when showPingBars=false");
        check(mc.texts.contains("45ms"), "renders formatted ping text");

        mc.texts.clear();
        cfg.showPingBars = true;
        boolean cancelWithBars = Renderer.drawTabPing(mc, cfg, 100, 10, 20, 45, realUuid, false);
        check(!cancelWithBars, "keeps vanilla bars when showPingBars=true");
        check(mc.texts.contains("45ms"), "renders ping text alongside bars");

        mc.texts.clear();
        boolean cancelNpc = Renderer.drawTabPing(mc, cfg, 100, 20, 20, 0, npcUuid, false);
        check(cancelNpc && mc.texts.isEmpty(), "suppresses fake NPC completely");

        // 5. HUD badge rendering
        mc.texts.clear();
        mc.fills = 0;
        Renderer.drawHudBadge(mc, cfg, 480, 270, 32, false);
        check(mc.texts.contains("32ms") && mc.fills >= 5, "draws HUD badge");

        mc.texts.clear();
        Renderer.drawHudBadge(mc, cfg, 480, 270, 0, true);
        check(mc.texts.contains("Local"), "draws Local label in singleplayer");

        // 6. Config save/load roundtrip
        File tmp = Files.createTempFile("ping_pulse_test", ".properties").toFile();
        try {
            Config saved = new Config(tmp);
            saved.showPingBars = true;
            saved.hudScale = 1.45f;
            saved.colorGood = 0x11EE88;
            saved.format = "[%dms]";
            saved.save();

            Config loaded = Config.load(tmp);
            check(loaded.showPingBars, "loaded showPingBars");
            check(Math.abs(loaded.hudScale - 1.45f) < 0.01f, "loaded hudScale");
            check(loaded.colorGood == 0x11EE88, "loaded colorGood");
            check("[%dms]".equals(loaded.format), "loaded format");

            Files.write(tmp.toPath(), "enabled=false\nformat=\\uZZZZ".getBytes("ISO-8859-1"));
            check(Config.load(tmp).enabled, "malformed Unicode escapes fall back to defaults");
        } finally {
            tmp.delete();
        }

        // 7. Settings UI renders both tabs cleanly
        Menu menu = new Menu(cfg, new Menu.Host() {
            @Override public void close() {}
            @Override public void clickSound() {}
        });
        mc.texts.clear();
        menu.render(mc, 480, 270, 100, 100, 1_000_000_000L);
        check(mc.texts.contains("Ping Pulse") && mc.texts.contains("Live Preview"), "Simple tab renders");
        cfg.advancedTab = true;
        mc.texts.clear();
        menu.render(mc, 480, 270, 100, 100, 2_000_000_000L);
        check(mc.texts.contains("Palette"), "Advanced tab renders");

        System.out.println("CoreTest PASSED (" + passed + " checks)");
    }

    private static final class MockCanvas implements Canvas {
        final List<String> texts = new ArrayList<String>();
        int fills;

        @Override public void fill(int x1, int y1, int x2, int y2, int argb) { fills++; }
        @Override public void text(String text, int x, int y, int argb, boolean shadow) { texts.add(text); }
        @Override public int textWidth(String text) { return text.length() * 6; }
        @Override public void push() {}
        @Override public void pop() {}
        @Override public void translate(float x, float y) {}
        @Override public void scale(float factor) {}
    }
}
