package dev.guardians.pingpulse.mc;

import dev.guardians.pingpulse.core.Menu;
import dev.guardians.pingpulse.core.PingPulse;
import net.minecraft.client.gui.screens.Screen;
//#if MC<1.19
import net.minecraft.network.chat.TextComponent;
//#endif
//#if MC>=1.19
import net.minecraft.network.chat.Component;
//#endif
//#if MC>=1.16 && MC<1.20
import com.mojang.blaze3d.vertex.PoseStack;
//#endif
//#if MC>=1.20 && MC<26.1
import net.minecraft.client.gui.GuiGraphics;
//#endif
//#if MC>=26.1
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
//#if MC>=1.21.9
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//#endif

/** Minecraft Screen adapter for the shared Ping Pulse settings menu. */
public final class MenuScreen extends Screen implements Menu.Host {
    private final Screen parent;
    private final Menu menu;

    MenuScreen(Screen parent) {
        //#if MC<1.19
        super(new TextComponent("Ping Pulse"));
        //#endif
        //#if MC>=1.19
        super(Component.literal("Ping Pulse"));
        //#endif
        this.parent = parent;
        this.menu = new Menu(PingPulse.config(), this);
    }

    //#if MC<1.16
    @Override
    public void render(int mouseX, int mouseY, float partial) {
        renderBackground();
        super.render(mouseX, mouseY, partial);
        draw(new GuiCanvas(font), mouseX, mouseY);
    }
    //#endif
    //#if MC>=1.16 && MC<1.20
    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partial) {
        renderBackground(pose);
        super.render(pose, mouseX, mouseY, partial);
        draw(new GuiCanvas(font, pose), mouseX, mouseY);
    }
    //#endif
    //#if MC>=1.20 && MC<26.1
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        //#if MC<1.20.2
        renderBackground(g);
        //#endif
        super.render(g, mouseX, mouseY, partial);
        //#if MC<1.21.2
        g.drawManaged(() -> draw(new GuiCanvas(font, g), mouseX, mouseY));
        //#endif
        //#if MC>=1.21.2
        draw(new GuiCanvas(font, g), mouseX, mouseY);
        //#endif
    }
    //#endif
    //#if MC>=26.1 && MC<26.4
    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        super.extractRenderState(g, mouseX, mouseY, partial);
        draw(new GuiCanvas(font, g), mouseX, mouseY);
    }
    //#endif
    //#if MC>=26.4
    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        draw(new GuiCanvas(font, g), g.mouseX(), g.mouseY());
    }
    //#endif

    private void draw(GuiCanvas c, int mouseX, int mouseY) {
        menu.render(c, width, height, mouseX, mouseY, System.nanoTime());
    }

    //#if MC<1.21.9
    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return menu.mouseDown(x, y, button) || super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return menu.mouseDrag(x) || super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        menu.mouseUp();
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        Menu.Key k = key == 259 ? Menu.Key.BACKSPACE
            : (key == 257 || key == 335) ? Menu.Key.ENTER
            : key == 258 ? Menu.Key.TAB : Menu.Key.OTHER;
        return key != 256 && menu.key(k) || super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        return menu.typed(c) || super.charTyped(c, mods);
    }
    //#endif
    //#if MC>=1.21.9
    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        int button = e.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT ? 0 : 1;
        return menu.mouseDown(e.x(), e.y(), button) || super.mouseClicked(e, doubled);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        return menu.mouseDrag(e.x()) || super.mouseDragged(e, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        if (e.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) menu.mouseUp();
        return super.mouseReleased(e);
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        int key = e.key();
        Menu.Key k = key == com.mojang.blaze3d.platform.InputConstants.KEY_BACKSPACE ? Menu.Key.BACKSPACE
            : (key == com.mojang.blaze3d.platform.InputConstants.KEY_RETURN
                || key == com.mojang.blaze3d.platform.InputConstants.KEY_NUMPADENTER) ? Menu.Key.ENTER
            : key == com.mojang.blaze3d.platform.InputConstants.KEY_TAB ? Menu.Key.TAB : Menu.Key.OTHER;
        return key != com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE && menu.key(k)
            || super.keyPressed(e);
    }

    @Override
    public boolean charTyped(CharacterEvent e) {
        return (e.codepoint() < 128 && menu.typed((char) e.codepoint())) || super.charTyped(e);
    }
    //#endif

    //#if MC<1.20.2
    @Override
    public boolean mouseScrolled(double x, double y, double amount) {
        return menu.scroll(amount) || super.mouseScrolled(x, y, amount);
    }
    //#endif
    //#if MC>=1.20.2
    @Override
    public boolean mouseScrolled(double x, double y, double side, double amount) {
        return menu.scroll(amount) || super.mouseScrolled(x, y, side, amount);
    }
    //#endif

    @Override
    public void removed() {
        menu.closed();
        super.removed();
    }

    @Override
    public void onClose() {
        Game.show(parent);
    }

    @Override
    public void close() {
        Game.show(parent);
    }

    @Override
    public void clickSound() {
        Game.click();
    }
}
