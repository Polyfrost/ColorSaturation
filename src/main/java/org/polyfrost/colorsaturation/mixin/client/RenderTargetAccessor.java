package org.polyfrost.colorsaturation.mixin.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import org.spongepowered.asm.mixin.Mixin;

//? if =1.21.1
//import org.spongepowered.asm.mixin.gen.Accessor;

// Only 1.21.1 needs to set RenderTarget#colorTextureId; the empty mixin elsewhere keeps the mixin config shared
@Mixin(RenderTarget.class)
public interface RenderTargetAccessor {
    //? if =1.21.1 {
    /*@Accessor("colorTextureId")
    void setColorTextureId(int id);
    *///?}
}
