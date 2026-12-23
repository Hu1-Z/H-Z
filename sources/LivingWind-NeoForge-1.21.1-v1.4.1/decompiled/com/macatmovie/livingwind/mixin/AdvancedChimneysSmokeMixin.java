package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.AdvancedChimneysSmokeWind;
import com.macatmovie.livingwind.client.access.WindParticleAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Pseudo
@Mixin(targets = "com.endertech.minecraft.mods.adchimneys.particles.AbstractSmokeParticle$Instance", remap = false)
public abstract class AdvancedChimneysSmokeMixin {
   @Shadow(remap = false)
   protected boolean insideChimney;
   @Unique
   private boolean livingwind$hasSmoothedWind;
   @Unique
   private double livingwind$smoothedWindX;
   @Unique
   private double livingwind$smoothedWindZ;

   @ModifyArgs(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lcom/endertech/minecraft/mods/adchimneys/particles/AbstractSmokeParticle$Instance;move(DDD)V", remap = false),
      require = 0,
      remap = false
   )
   private void livingwind$redirectOutdoorSmoke(Args args) {
      if (!this.insideChimney && AdvancedChimneysSmokeWind.active()) {
         WindParticleAccess particle = (WindParticleAccess)this;
         float exposure = AdvancedChimneysSmokeWind.exposure(particle);
         double desiredX = AdvancedChimneysSmokeWind.targetX(exposure);
         double desiredZ = AdvancedChimneysSmokeWind.targetZ(exposure);
         if (!this.livingwind$hasSmoothedWind) {
            this.livingwind$smoothedWindX = 0.0;
            this.livingwind$smoothedWindZ = 0.0;
            this.livingwind$hasSmoothedWind = true;
         }

         this.livingwind$smoothedWindX = this.livingwind$smoothedWindX + (desiredX - this.livingwind$smoothedWindX) * 0.35;
         this.livingwind$smoothedWindZ = this.livingwind$smoothedWindZ + (desiredZ - this.livingwind$smoothedWindZ) * 0.35;
         args.set(0, this.livingwind$smoothedWindX);
         args.set(2, this.livingwind$smoothedWindZ);
         particle.livingwind$setHorizontalVelocity(this.livingwind$smoothedWindX, this.livingwind$smoothedWindZ);
      } else {
         this.livingwind$hasSmoothedWind = false;
      }
   }
}
