package dev.guardians.pingpulse.mixin.mc;

import dev.guardians.pingpulse.mc.Game;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Registers the Ping Pulse settings key before Minecraft reads saved keybinds. */
@Mixin(Options.class)
abstract class OptionsMixin {
    @Mutable
    @Final
    @Shadow
    public KeyMapping[] keyMappings;

    @Inject(method = "load()V", at = @At("HEAD"))
    private void pp$addKey(CallbackInfo ci) {
        keyMappings = Game.withKey(keyMappings);
    }
}
