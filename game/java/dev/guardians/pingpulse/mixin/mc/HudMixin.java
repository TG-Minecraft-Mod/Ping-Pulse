package dev.guardians.pingpulse.mixin.mc;

import dev.guardians.pingpulse.mc.Game;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#if MC<26.2
import net.minecraft.client.gui.Gui;
//#endif
//#if MC>=26.2
import net.minecraft.client.gui.Hud;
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
//#if MC>=1.21 && MC<26.4
import net.minecraft.client.DeltaTracker;
//#endif

/** Draws the optional HUD ping badge. */
//#if MC<26.2
@Mixin(Gui.class)
//#endif
//#if MC>=26.2
@Mixin(Hud.class)
//#endif
abstract class HudMixin {
    //#if MC<1.16
    @Inject(method = "render", at = @At("TAIL"))
    private void pp$hud(float partial, CallbackInfo ci) {
        Game.hud();
    }
    //#endif
    //#if MC>=1.16 && MC<1.20
    @Inject(method = "render", at = @At("TAIL"))
    private void pp$hud(PoseStack pose, float partial, CallbackInfo ci) {
        Game.hud(pose);
    }
    //#endif
    //#if MC>=1.20 && MC<1.21
    @Inject(method = "render", at = @At("TAIL"))
    private void pp$hud(GuiGraphics g, float partial, CallbackInfo ci) {
        Game.hud(g);
    }
    //#endif
    //#if MC>=1.21 && MC<26.1
    @Inject(method = "render", at = @At("TAIL"))
    private void pp$hud(GuiGraphics g, DeltaTracker time, CallbackInfo ci) {
        Game.hud(g);
    }
    //#endif
    //#if MC>=26.1 && MC<26.4
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void pp$hud(GuiGraphicsExtractor g, DeltaTracker time, CallbackInfo ci) {
        Game.hud(g);
    }
    //#endif
    //#if MC>=26.4
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void pp$hud(GuiGraphicsExtractor g, CallbackInfo ci) {
        Game.hud(g);
    }
    //#endif
}
