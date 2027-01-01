package dev.guardians.pingpulse.mc;

import com.mojang.authlib.GameProfile;
import dev.guardians.pingpulse.core.Bridge;
import dev.guardians.pingpulse.core.Config;
import dev.guardians.pingpulse.core.PingMath;
import dev.guardians.pingpulse.core.PingPulse;
import dev.guardians.pingpulse.core.Renderer;
import java.io.File;
import java.lang.reflect.Method;
import java.util.UUID;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
//#if MC>=1.16 && MC<1.20
import com.mojang.blaze3d.vertex.PoseStack;
//#endif
//#if MC>=1.20 && MC<26.1
import net.minecraft.client.gui.GuiGraphics;
//#endif
//#if MC>=26.1
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif

/** Minecraft bridge for 1.14.4 through 26.4.1. */
public final class Game implements Bridge {
    private static final int KEY_RBRACKET = 93;
    private static KeyMapping key;
    private static boolean brokenHud;
    private static boolean brokenTab;
    private static Method profileIdMethod;
    private static boolean profileIdResolved;

    @Override
    public File gameDir() {
        return Minecraft.getInstance().gameDirectory;
    }

    @Override
    public Object settings(Object parent) {
        return new MenuScreen((Screen) parent);
    }

    public static KeyMapping[] withKey(KeyMapping[] all) {
        for (KeyMapping k : all) {
            if (k == key && k != null) return all;
        }
        if (key == null) {
            //#if MC<1.21.9
            key = new KeyMapping(PingPulse.KEY_NAME, KEY_RBRACKET, "key.categories.misc");
            //#endif
            //#if MC>=1.21.9
            // Minecraft 26.4 changed its key numbers, so use its own constant instead of 93.
            key = new KeyMapping(PingPulse.KEY_NAME, com.mojang.blaze3d.platform.InputConstants.KEY_RBRACKET, KeyMapping.Category.MISC);
            //#endif
        }
        KeyMapping[] more = java.util.Arrays.copyOf(all, all.length + 1);
        more[all.length] = key;
        return more;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (key != null) {
            boolean pressed = false;
            while (key.consumeClick()) pressed = true;
            if (pressed && screen(mc) == null) show(new MenuScreen(null));
        }
    }

    static Screen screen(Minecraft mc) {
        //#if MC<26.2
        return mc.screen;
        //#endif
        //#if MC>=26.2
        return mc.gui.screen();
        //#endif
    }

    static void show(Screen s) {
        //#if MC<26.2
        Minecraft.getInstance().setScreen(s);
        //#endif
        //#if MC>=26.2
        Minecraft.getInstance().gui.setScreen(s);
        //#endif
    }

    static void click() {
        //#if MC<26.4
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        //#endif
        //#if MC>=26.4
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
        //#endif
    }

    private static boolean hudHidden(Minecraft mc) {
        //#if MC<26.2
        return mc.options.hideGui;
        //#endif
        //#if MC>=26.2
        return mc.gui.hud.isHidden();
        //#endif
    }

    private static int guiWidth(Minecraft mc) {
        //#if MC<1.15
        return mc.window.getGuiScaledWidth();
        //#endif
        //#if MC>=1.15
        return mc.getWindow().getGuiScaledWidth();
        //#endif
    }

    private static int guiHeight(Minecraft mc) {
        //#if MC<1.15
        return mc.window.getGuiScaledHeight();
        //#endif
        //#if MC>=1.15
        return mc.getWindow().getGuiScaledHeight();
        //#endif
    }

    private static UUID profileId(GameProfile profile) {
        if (profile == null) return null;
        if (!profileIdResolved) {
            profileIdResolved = true;
            try {
                profileIdMethod = GameProfile.class.getMethod("id");
            } catch (NoSuchMethodException older) {
                try {
                    profileIdMethod = GameProfile.class.getMethod("getId");
                } catch (NoSuchMethodException ignored) {
                    profileIdMethod = null;
                }
            }
        }
        if (profileIdMethod == null) return null;
        try {
            return (UUID) profileIdMethod.invoke(profile);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static int extraTabWidth() {
        if (brokenTab) return 0;
        try {
            Minecraft mc = Minecraft.getInstance();
            Config cfg = PingPulse.config();
            if (!cfg.enabled || !cfg.tablistEnabled || mc.font == null) return 0;
            String sample = PingMath.formatPing(cfg.format, 999);
            return PingMath.extraTabWidth(cfg, mc.font.width(sample));
        } catch (RuntimeException e) {
            return 0;
        }
    }

    //#if MC<1.16
    public static boolean tabPing(int width, int x, int y, PlayerInfo info) {
        return drawTab(new GuiCanvas(Minecraft.getInstance().font), width, x, y, info);
    }
    //#endif
    //#if MC>=1.16 && MC<1.20
    public static boolean tabPing(PoseStack pose, int width, int x, int y, PlayerInfo info) {
        return drawTab(new GuiCanvas(Minecraft.getInstance().font, pose), width, x, y, info);
    }
    //#endif
    //#if MC>=1.20 && MC<26.1
    public static boolean tabPing(GuiGraphics g, int width, int x, int y, PlayerInfo info) {
        return drawTab(new GuiCanvas(Minecraft.getInstance().font, g), width, x, y, info);
    }
    //#endif
    //#if MC>=26.1
    public static boolean tabPing(GuiGraphicsExtractor g, int width, int x, int y, PlayerInfo info) {
        return drawTab(new GuiCanvas(Minecraft.getInstance().font, g), width, x, y, info);
    }
    //#endif

    private static boolean drawTab(GuiCanvas c, int width, int x, int y, PlayerInfo info) {
        if (brokenTab || info == null) return false;
        try {
            Minecraft mc = Minecraft.getInstance();
            Config cfg = PingPulse.config();
            UUID id = profileId(info.getProfile());
            boolean isSelf = mc.player != null && id != null && id.equals(mc.player.getUUID());
            return Renderer.drawTabPing(c, cfg, width, x, y, info.getLatency(), id, isSelf);
        } catch (RuntimeException e) {
            brokenTab = true;
            System.err.println("[Ping Pulse] Stopped tablist ping after an error:");
            e.printStackTrace();
            return false;
        }
    }

    private static boolean canDrawHud(Minecraft mc, Config cfg) {
        return !brokenHud && cfg.enabled && cfg.hudEnabled && mc.level != null && mc.player != null
            && !hudHidden(mc) && !(screen(mc) instanceof MenuScreen);
    }

    private static int localPing(Minecraft mc) {
        ClientPacketListener conn = mc.getConnection();
        if (conn == null || mc.player == null) return 0;
        PlayerInfo self = conn.getPlayerInfo(mc.player.getUUID());
        return self == null ? 0 : self.getLatency();
    }

    //#if MC<1.16
    public static void hud() {
        Minecraft mc = Minecraft.getInstance();
        Config cfg = PingPulse.config();
        if (!canDrawHud(mc, cfg)) return;
        drawHud(mc, cfg, new GuiCanvas(mc.font));
    }
    //#endif
    //#if MC>=1.16 && MC<1.20
    public static void hud(PoseStack pose) {
        Minecraft mc = Minecraft.getInstance();
        Config cfg = PingPulse.config();
        if (!canDrawHud(mc, cfg)) return;
        drawHud(mc, cfg, new GuiCanvas(mc.font, pose));
    }
    //#endif
    //#if MC>=1.20 && MC<26.1
    public static void hud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config cfg = PingPulse.config();
        if (!canDrawHud(mc, cfg)) return;
        //#if MC<1.21.2
        g.drawManaged(() -> drawHud(mc, cfg, new GuiCanvas(mc.font, g)));
        //#endif
        //#if MC>=1.21.2
        drawHud(mc, cfg, new GuiCanvas(mc.font, g));
        //#endif
    }
    //#endif
    //#if MC>=26.1
    public static void hud(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        Config cfg = PingPulse.config();
        if (!canDrawHud(mc, cfg)) return;
        drawHud(mc, cfg, new GuiCanvas(mc.font, g));
    }
    //#endif

    private static void drawHud(Minecraft mc, Config cfg, GuiCanvas c) {
        try {
            boolean sp = mc.isLocalServer();
            int ping = localPing(mc);
            Renderer.drawHudBadge(c, cfg, guiWidth(mc), guiHeight(mc), ping, sp);
            c.resetColor();
        } catch (RuntimeException e) {
            brokenHud = true;
            System.err.println("[Ping Pulse] Stopped HUD badge after an error:");
            e.printStackTrace();
        }
    }
}
