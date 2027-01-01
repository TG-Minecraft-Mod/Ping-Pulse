package dev.guardians.pingpulse.forge;

import dev.guardians.pingpulse.core.PingPulse;
import dev.guardians.pingpulse.loader.SettingsButton;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(PingPulse.ID)
public final class ForgeEntry {
    public ForgeEntry(FMLJavaModLoadingContext context) {
        SettingsButton.add(context);
    }

    public ForgeEntry() {
        SettingsButton.add(null);
    }
}
