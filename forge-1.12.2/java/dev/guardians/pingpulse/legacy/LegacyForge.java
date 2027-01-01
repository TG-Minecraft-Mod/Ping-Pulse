package dev.guardians.pingpulse.legacy;

import dev.guardians.pingpulse.core.PingPulse;
import dev.guardians.pingpulse.v1122.Game;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Forge 1.12.2 client-only entrypoint. */
@Mod(modid = PingPulse.ID, name = "Ping Pulse", version = "@VERSION@", clientSideOnly = true,
    acceptedMinecraftVersions = "[1.12.2]", acceptableRemoteVersions = "*",
    guiFactory = "dev.guardians.pingpulse.legacy.GuiFactory")
public final class LegacyForge {
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        PingPulse.bridge();
        ClientRegistry.registerKeyBinding(Game.KEY);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) Game.tick();
    }

    @SubscribeEvent
    public void hudPost(RenderGameOverlayEvent.Post event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.ALL) Game.hud();
    }

    @SubscribeEvent
    public void tabPre(RenderGameOverlayEvent.Pre event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.PLAYER_LIST) Game.ensureTabHook();
    }
}
