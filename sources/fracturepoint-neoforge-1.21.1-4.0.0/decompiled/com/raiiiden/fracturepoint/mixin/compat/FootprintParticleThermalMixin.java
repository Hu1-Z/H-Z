package com.raiiiden.fracturepoint.mixin.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.fracturepoint.client.vision.ThermalFootprintSprite;
import com.raiiiden.fracturepoint.client.vision.ThermalRender;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "forge.com.rimo.footprintparticle.particle.FootprintParticle", remap = false)
public abstract class FootprintParticleThermalMixin extends TextureSheetParticle {
   @Unique
   private static final int fracturepoint$THERMAL_LIFETIME = 400;
   @Shadow
   protected float startAlpha;
   @Unique
   private int fracturepoint$visibleLifetime;

   private FootprintParticleThermalMixin(ClientLevel level, double x, double y, double z) {
      super(level, x, y, z);
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void fracturepoint$keepAliveForHeat(CallbackInfo ci) {
      if (this.fracturepoint$visibleLifetime == 0) {
         this.fracturepoint$visibleLifetime = this.lifetime;
         if (this.lifetime < 400) {
            this.lifetime = 400;
         }
      }
   }

   protected float getU0() {
      TextureAtlasSprite heat = fracturepoint$heatSprite();
      return heat != null ? heat.getU0() : super.getU0();
   }

   protected float getU1() {
      TextureAtlasSprite heat = fracturepoint$heatSprite();
      return heat != null ? heat.getU1() : super.getU1();
   }

   protected float getV0() {
      TextureAtlasSprite heat = fracturepoint$heatSprite();
      return heat != null ? heat.getV0() : super.getV0();
   }

   protected float getV1() {
      TextureAtlasSprite heat = fracturepoint$heatSprite();
      return heat != null ? heat.getV1() : super.getV1();
   }

   @Unique
   private static TextureAtlasSprite fracturepoint$heatSprite() {
      return ThermalRender.isRendering() ? ThermalFootprintSprite.get() : null;
   }

   protected int getLightColor(float partialTick) {
      return ThermalRender.isRendering() ? 15728880 : super.getLightColor(partialTick);
   }

   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void fracturepoint$heatSignature(VertexConsumer buffer, Camera camera, float partialTick, CallbackInfo ci) {
      int visibleLifetime = this.fracturepoint$visibleLifetime > 0 ? this.fracturepoint$visibleLifetime : this.lifetime;
      if (!ThermalRender.isRendering()) {
         if (this.age >= visibleLifetime) {
            ci.cancel();
         } else {
            this.rCol = 1.0F;
            this.gCol = 1.0F;
            this.bCol = 1.0F;
            this.alpha = this.fracturepoint$visibleAlpha(visibleLifetime);
         }
      } else {
         float heat = 1.0F - this.age / 400.0F;
         if (heat <= 0.0F) {
            ci.cancel();
         } else {
            this.rCol = 1.0F;
            this.gCol = 1.0F;
            this.bCol = 1.0F;
            this.alpha = heat;
         }
      }
   }

   @Unique
   private float fracturepoint$visibleAlpha(int visibleLifetime) {
      float half = visibleLifetime / 2.0F;
      return this.age <= half ? this.startAlpha : this.startAlpha - this.startAlpha * (this.age - half) / half;
   }
}
