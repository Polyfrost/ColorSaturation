package org.polyfrost.colorsaturation.mixin.client;

//? if >1.8.9 {
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
//?}
import net.minecraft.client.renderer.GameRenderer;
import org.polyfrost.colorsaturation.client.ColorSaturationConfig;
import org.polyfrost.colorsaturation.client.SaturationHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.2 {
import com.mojang.blaze3d.pipeline.RenderTarget;
import org.spongepowered.asm.mixin.Final;
//?}

@Mixin(GameRenderer.class)
public class Mixin_ApplySaturation {
    //? if >1.8.9
    @Shadow private Minecraft minecraft;
    //? if >=26.2
    @Shadow @Final private RenderTarget mainRenderTarget;

    //? if >1.8.9 {
    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    //~ if >=26.3 'doEntityOutline' -> 'blitEntityOutline'
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;blitEntityOutline()V"
            )
    )
    //?} else {
    /*@Inject(
            method = "render(FJ)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;renderEntityOutlines()V",
                    shift = At.Shift.AFTER
            )
    )
    *///?}
    //? if >=26.3 {
    private void colorsaturation$applySaturation(CallbackInfo ci) {
    //?} elif >1.8.9 {
    /*private void colorsaturation$applySaturation(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
    *///?} else {
    /*private void colorsaturation$applySaturation(float tickDelta, long startTime, CallbackInfo ci) {
    *///?}
        //? if >1.8.9 {
        if (!ColorSaturationConfig.isEnabled || !this.minecraft.isGameLoadFinished() || this.minecraft.level == null) {
        //?} else
        //if (!ColorSaturationConfig.isEnabled) {
            SaturationHandler.free();
            return;
        }

        //? if >=26.2 {
        SaturationHandler.render(this.mainRenderTarget);
        //?} elif >=1.21.2 {
        /*SaturationHandler.render(this.minecraft.getMainRenderTarget());
        *///?} elif >1.8.9 {
        /*SaturationHandler.update();
        SaturationHandler.render(deltaTracker.getGameTimeDeltaPartialTick(false));
        *///?} else {
        /*SaturationHandler.render(tickDelta);
        *///?}
    }

    //? if <1.21.2 {
    /*//~ if =1.8.9 '"reloadShaders"' -> '"reload"'
    @Inject(method = "reloadShaders", at = @At("HEAD"))
    private void colorsaturation$dropOutdatedShader(CallbackInfo ci) {
        SaturationHandler.free();
    }
    *///?}

    //? if =1.8.9 {
    /*@Inject(
            method = "render(FJ)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;renderWorld(FJ)V"
            )
    )
    private void colorsaturation$redirectWorld(float tickDelta, long startTime, CallbackInfo ci) {
        SaturationHandler.redirectWorld();
    }

    @Inject(method = "render(FJ)V", at = @At("RETURN"))
    private void colorsaturation$restoreMain(float tickDelta, long startTime, CallbackInfo ci) {
        SaturationHandler.restoreMain();
    }
    *///?}
}
