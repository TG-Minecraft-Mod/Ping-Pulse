package dev.guardians.pingpulse.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.guardians.pingpulse.core.PingPulse;
import net.minecraft.client.gui.screens.Screen;

public final class ModMenuEntry implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> (Screen) PingPulse.bridge().settings(parent);
    }
}
