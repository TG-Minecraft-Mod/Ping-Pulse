package dev.guardians.pingpulse.neoforge;

import dev.guardians.pingpulse.core.PingPulse;
import dev.guardians.pingpulse.loader.SettingsButton;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = PingPulse.ID, dist = Dist.CLIENT)
public final class NeoForgeEntry {
    public NeoForgeEntry() {
        SettingsButton.add(null);
    }
}
