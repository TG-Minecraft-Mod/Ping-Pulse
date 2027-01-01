package dev.guardians.pingpulse.fabric;

import dev.guardians.pingpulse.core.PingPulse;
import io.github.prospector.modmenu.api.ConfigScreenFactory;
import io.github.prospector.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;

public final class OldModMenuEntry implements ModMenuApi {
    @Override
    public String getModId() {
        return PingPulse.ID;
    }

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> (Screen) PingPulse.bridge().settings(parent);
    }
}
