package dev.guardians.pingpulse.v1122;

import dev.guardians.pingpulse.core.Bridge;
import dev.guardians.pingpulse.core.Config;
import dev.guardians.pingpulse.core.PingPulse;
import dev.guardians.pingpulse.core.Renderer;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.init.SoundEvents;
import org.lwjgl.input.Keyboard;

/** Minecraft 1.12.2 client bridge for Ping Pulse. */
public final class Game implements Bridge {
    public static final KeyBinding KEY = new KeyBinding(PingPulse.KEY_NAME, Keyboard.KEY_RBRACKET, "key.categories.misc");
    private static boolean brokenHud;
    private static boolean tabHookTried;

    @Override
    public File gameDir() {
        return Minecraft.getMinecraft().gameDir;
    }

    @Override
    public Object settings(Object parent) {
        return new MenuScreen((GuiScreen) parent);
    }

    static void click() {
        Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    public static void tick() {
        Minecraft mc = Minecraft.getMinecraft();
        boolean pressed = false;
        while (KEY.isPressed()) pressed = true;
        if (pressed && mc.currentScreen == null) mc.displayGuiScreen(new MenuScreen(null));
    }

    public static void ensureTabHook() {
        if (tabHookTried) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.ingameGUI == null) return;
        tabHookTried = true;
        try {
            GuiPlayerTabOverlay current = mc.ingameGUI.getTabList();
            if (current instanceof PingTabOverlay) return;
            Field target = null;
            for (Field f : GuiIngame.class.getDeclaredFields()) {
                if (GuiPlayerTabOverlay.class.isAssignableFrom(f.getType())) {
                    target = f;
                    break;
                }
            }
            if (target == null) return;
            target.setAccessible(true);
            Field mods = Field.class.getDeclaredField("modifiers");
            mods.setAccessible(true);
            mods.setInt(target, target.getModifiers() & ~Modifier.FINAL);
            target.set(mc.ingameGUI, new PingTabOverlay(mc, mc.ingameGUI));
        } catch (Throwable ignored) {
            // Fall back to HUD badge if another mod locks overlayPlayerList.
        }
    }

    public static void hud() {
        if (brokenHud) return;
        Minecraft mc = Minecraft.getMinecraft();
        Config cfg = PingPulse.config();
        if (!cfg.enabled || !cfg.hudEnabled || mc.world == null || mc.player == null || mc.gameSettings.hideGUI) return;
        if (mc.currentScreen instanceof MenuScreen) return;
        try {
            ScaledResolution res = new ScaledResolution(mc);
            int ping = localPing(mc);
            boolean sp = mc.isIntegratedServerRunning();
            GuiCanvas c = new GuiCanvas(mc.fontRenderer);
            Renderer.drawHudBadge(c, cfg, res.getScaledWidth(), res.getScaledHeight(), ping, sp);
            c.resetColor();
        } catch (RuntimeException e) {
            brokenHud = true;
            System.err.println("[Ping Pulse] Stopped 1.12.2 HUD badge after an error:");
            e.printStackTrace();
        }
    }

    private static int localPing(Minecraft mc) {
        NetHandlerPlayClient conn = mc.getConnection();
        if (conn == null || mc.player == null) return 0;
        NetworkPlayerInfo info = conn.getPlayerInfo(mc.player.getUniqueID());
        return info == null ? 0 : info.getResponseTime();
    }

    static final class PingTabOverlay extends GuiPlayerTabOverlay {
        private final Minecraft mc;

        PingTabOverlay(Minecraft mc, GuiIngame ingame) {
            super(mc, ingame);
            this.mc = mc;
        }

        @Override
        protected void drawPing(int slotWidth, int x, int y, NetworkPlayerInfo info) {
            Config cfg = PingPulse.config();
            if (!cfg.enabled || !cfg.tablistEnabled || info == null) {
                super.drawPing(slotWidth, x, y, info);
                return;
            }
            UUID id = info.getGameProfile() == null ? null : info.getGameProfile().getId();
            boolean isSelf = mc.player != null && id != null && id.equals(mc.player.getUniqueID());
            GuiCanvas c = new GuiCanvas(mc.fontRenderer);
            boolean suppress = Renderer.drawTabPing(c, cfg, slotWidth, x, y, info.getResponseTime(), id, isSelf);
            c.resetColor();
            if (!suppress) super.drawPing(slotWidth, x, y, info);
        }
    }
}
