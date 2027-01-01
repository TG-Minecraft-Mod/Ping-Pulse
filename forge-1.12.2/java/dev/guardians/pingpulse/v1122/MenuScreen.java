package dev.guardians.pingpulse.v1122;

import dev.guardians.pingpulse.core.Menu;
import dev.guardians.pingpulse.core.PingPulse;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class MenuScreen extends GuiScreen implements Menu.Host {
    private final GuiScreen parent;
    private final Menu menu;

    public MenuScreen(GuiScreen parent) {
        this.parent = parent;
        this.menu = new Menu(PingPulse.config(), this);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partial);
        menu.render(new GuiCanvas(fontRenderer), width, height, mouseX, mouseY, System.nanoTime());
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        if (!menu.mouseDown(x, y, button)) super.mouseClicked(x, y, button);
    }

    @Override
    protected void mouseClickMove(int x, int y, int button, long held) {
        menu.mouseDrag(x);
        super.mouseClickMove(x, y, button, held);
    }

    @Override
    protected void mouseReleased(int x, int y, int button) {
        menu.mouseUp();
        super.mouseReleased(x, y, button);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        menu.scroll(Mouse.getEventDWheel());
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE) {
            close();
            return;
        }
        boolean enter = key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER;
        Menu.Key k = key == Keyboard.KEY_BACK ? Menu.Key.BACKSPACE
            : enter ? Menu.Key.ENTER
            : key == Keyboard.KEY_TAB ? Menu.Key.TAB : Menu.Key.OTHER;
        menu.key(k);
        menu.typed(c);
    }

    @Override
    public void onGuiClosed() {
        menu.closed();
    }

    @Override
    public void close() {
        mc.displayGuiScreen(parent);
    }

    @Override
    public void clickSound() {
        Game.click();
    }
}
