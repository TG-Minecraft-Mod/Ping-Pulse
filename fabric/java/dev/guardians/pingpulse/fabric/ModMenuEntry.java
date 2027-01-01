package dev.guardians.pingpulse.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.guardians.pingpulse.core.PingPulse;
import net.minecraft.client.gui.screens.Screen;

/** Exposes Ping Pulse settings to Mod Menu and OneConfig. */
public final class ModMenuEntry implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> (Screen) PingPulse.bridge().settings(parent);
    }
}
