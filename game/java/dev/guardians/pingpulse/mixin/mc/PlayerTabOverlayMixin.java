package dev.guardians.pingpulse.mixin.mc;

import dev.guardians.pingpulse.mc.Game;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#if MC>=1.16 && MC<1.20
import com.mojang.blaze3d.vertex.PoseStack;
//#endif
//#if MC>=1.20 && MC<26.1
import net.minecraft.client.gui.GuiGraphics;
//#endif
//#if MC>=26.1
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif

/** Renders numeric ping readouts and expands tablist columns so text never overlaps names. */
@Mixin(PlayerTabOverlay.class)
abstract class PlayerTabOverlayMixin {
    //#if MC<26.1
    @ModifyConstant(method = "render", constant = @Constant(intValue = 13), require = 0)
    private int pp$expandWidth(int original) {
        return original + Game.extraTabWidth();
    }
    //#endif
    //#if MC>=26.1 && MC<26.4
    @ModifyConstant(method = "extractRenderState", constant = @Constant(intValue = 13), require = 0)
    private int pp$expandWidth(int original) {
        return original + Game.extraTabWidth();
    }
    //#endif
    //#if MC>=26.4
    @ModifyConstant(method = "extractContents", constant = @Constant(intValue = 13), require = 0)
    private int pp$expandWidth(int original) {
        return original + Game.extraTabWidth();
    }
    //#endif

    //#if MC<1.16
    @Inject(method = "renderPingIcon", at = @At("HEAD"), cancellable = true)
    private void pp$renderPing(int width, int x, int y, PlayerInfo info, CallbackInfo ci) {
        if (Game.tabPing(width, x, y, info)) ci.cancel();
    }
    //#endif
    //#if MC>=1.16 && MC<1.20
    @Inject(method = "renderPingIcon", at = @At("HEAD"), cancellable = true)
    private void pp$renderPing(PoseStack pose, int width, int x, int y, PlayerInfo info, CallbackInfo ci) {
        if (Game.tabPing(pose, width, x, y, info)) ci.cancel();
    }
    //#endif
    //#if MC>=1.20 && MC<26.1
    @Inject(method = "renderPingIcon", at = @At("HEAD"), cancellable = true)
    private void pp$renderPing(GuiGraphics g, int width, int x, int y, PlayerInfo info, CallbackInfo ci) {
        if (Game.tabPing(g, width, x, y, info)) ci.cancel();
    }
    //#endif
    //#if MC>=26.1
    @Inject(method = "extractPingIcon", at = @At("HEAD"), cancellable = true)
    private void pp$renderPing(GuiGraphicsExtractor g, int width, int x, int y, PlayerInfo info, CallbackInfo ci) {
        if (Game.tabPing(g, width, x, y, info)) ci.cancel();
    }
    //#endif
}
