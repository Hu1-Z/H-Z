package com.moulberry.axiom.mixin.fluid_opacity;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.hooks.SpriteContentsExt;
import com.moulberry.axiom.render.ChunkRenderOverrider;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.class_1044;
import net.minecraft.class_1058;
import net.minecraft.class_1059;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3610;
import net.minecraft.class_3611;
import net.minecraft.class_425;
import net.minecraft.class_4696;
import net.minecraft.class_7764;
import net.minecraft.class_7923;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1059.class)
public abstract class MixinTextureAtlas extends class_1044 {
   @Shadow
   @Final
   private class_2960 field_21749;
   @Shadow
   @Final
   @Deprecated
   public static class_2960 field_5275;
   @Unique
   private int lastOpacity = 255;
   @Unique
   private byte ticks = 0;

   @Inject(method = "method_4612", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1059;method_23207()V", shift = Shift.AFTER))
   public void cycleAnimationFrames(CallbackInfo ci) {
      if (this.field_21749.equals(field_5275)) {
         if (class_310.method_1551().field_1705.field_2035.method_18506() instanceof class_425) {
            this.ticks = 0;
            return;
         }

         if (this.ticks < 20) {
            this.ticks++;
            return;
         }

         int opacity = (int)(Axiom.configuration.visuals.liquidOpacity / 100.0F * 255.0F);
         if (this.lastOpacity == opacity && opacity >= 255) {
            return;
         }

         this.lastOpacity = opacity;

         for (class_3611 fluid : class_7923.field_41173) {
            FluidRenderHandler fluidRenderHandler = FluidRenderHandlerRegistry.INSTANCE.get(fluid);
            if (fluidRenderHandler != null) {
               class_3610 fluidState = fluid.method_15785();

               try {
                  if (ChunkRenderOverrider.AxiomChunkOverrideLayer.fromVanilla(class_4696.method_23680(fluidState)).isTranslucent) {
                     for (class_1058 sprite : fluidRenderHandler.getFluidSprites(null, null, fluidState)) {
                        try {
                           if (sprite != null) {
                              class_7764 contents = sprite.method_45851();
                              ((SpriteContentsExt)contents).axiom$setOpacity(opacity, sprite.method_35806(), sprite.method_35807());
                              if (contents.method_45817().count() <= 1L) {
                                 contents.method_45809(sprite.method_35806(), sprite.method_35807());
                              }
                           }
                        } catch (Exception var12) {
                        }
                     }
                  }
               } catch (Exception var13) {
               }
            }
         }
      }
   }
}
