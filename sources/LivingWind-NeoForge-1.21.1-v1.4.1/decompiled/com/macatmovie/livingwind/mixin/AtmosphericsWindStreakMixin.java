package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.ParticleWindFilter;
import com.macatmovie.livingwind.client.access.WindParticleAccess;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.beash.atmospherics.particle.WindStreakParticle", remap = false)
public abstract class AtmosphericsWindStreakMixin {
   @Shadow(remap = false)
   @Final
   @Mutable
   private double driftX;
   @Shadow(remap = false)
   @Final
   @Mutable
   private double driftZ;

   @Inject(method = "tick", at = @At("HEAD"), require = 0, remap = false)
   private void livingwind$steerStreak(CallbackInfo ci) {
      if (ParticleWindFilter.usesAtmosphericsStreakCompat(((WindParticleAccess)this).livingwind$getParticleType()) && ClientWindState.hasServerState()) {
         double speed = Math.hypot(this.driftX, this.driftZ);
         if (!(speed < 1.0E-8)) {
            double x = ClientWindState.altitudeWindX();
            double z = ClientWindState.altitudeWindZ();
            double magnitude = Math.hypot(x, z);
            if (!(magnitude < 1.0E-8)) {
               this.driftX = speed * x / magnitude;
               this.driftZ = speed * z / magnitude;
            }
         }
      }
   }

   @ModifyArg(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lcom/beash/atmospherics/particle/WindStreakParticle;renderRotatedQuad(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/client/Camera;Lorg/joml/Quaternionf;F)V",
         remap = false
      ),
      index = 2,
      require = 0,
      remap = false
   )
   private Quaternionf livingwind$rotateStreakQuad(Quaternionf original) {
      if (ParticleWindFilter.usesAtmosphericsStreakCompat(((WindParticleAccess)this).livingwind$getParticleType()) && ClientWindState.hasServerState()) {
         double x = this.driftX;
         double z = this.driftZ;
         return x * x + z * z < 1.0E-12 ? original : new Quaternionf().rotationY((float)Math.atan2(-z, x)).mul(original);
      } else {
         return original;
      }
   }
}
