package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.ParticleWindFilter;
import com.macatmovie.livingwind.client.access.WindParticleAccess;
import net.minecraft.client.particle.Particle;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "fuzs.fallingleavesplus.common.client.particle.CustomFallingLeavesParticle", remap = false)
public abstract class FallingLeavesPlusParticleMixin {
   @Unique
   private boolean livingwind$replacedWind;
   @Unique
   private float livingwind$nativeWind;
   @Unique
   private double livingwind$nativeFlowX;
   @Unique
   private double livingwind$nativeFlowZ;

   @Unique
   private boolean livingwind$shouldReplaceWind() {
      Particle particle = (Particle)this;
      ResourceLocation id = ((WindParticleAccess)particle).livingwind$getParticleType();
      return ParticleWindFilter.controlsFallingLeavesPlusWind(id, particle);
   }

   @Inject(method = "tick", at = @At("HEAD"), require = 0, remap = false)
   private void livingwind$neutralizeNativeWind(CallbackInfo ci) {
      this.livingwind$replacedWind = this.livingwind$shouldReplaceWind();
      if (this.livingwind$replacedWind) {
         FallingLeavesPlusWindAccess access = (FallingLeavesPlusWindAccess)this;
         this.livingwind$nativeWind = access.livingwind$getNativeWind();
         this.livingwind$nativeFlowX = access.livingwind$getNativeFlowX();
         this.livingwind$nativeFlowZ = access.livingwind$getNativeFlowZ();
         access.livingwind$setNativeWind(0.0F);
         access.livingwind$setNativeFlowX(0.0);
         access.livingwind$setNativeFlowZ(0.0);
         ((WindParticleAccess)this).livingwind$setHorizontalVelocity(0.0, 0.0);
      }
   }

   @Inject(method = "tick", at = @At("RETURN"), require = 0, remap = false)
   private void livingwind$restoreNativeWind(CallbackInfo ci) {
      if (this.livingwind$replacedWind) {
         FallingLeavesPlusWindAccess access = (FallingLeavesPlusWindAccess)this;
         access.livingwind$setNativeWind(this.livingwind$nativeWind);
         access.livingwind$setNativeFlowX(this.livingwind$nativeFlowX);
         access.livingwind$setNativeFlowZ(this.livingwind$nativeFlowZ);
         this.livingwind$replacedWind = false;
      }
   }

   @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0, remap = false)
   private double livingwind$applyLeafWindX(double movementX) {
      if (this.livingwind$shouldReplaceWind() && !((WindParticleAccess)this).livingwind$isOnGround()) {
         Particle particle = (Particle)this;
         ResourceLocation id = ((WindParticleAccess)particle).livingwind$getParticleType();
         return movementX + ParticleWindFilter.offsetX(id, particle);
      } else {
         return movementX;
      }
   }

   @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true, ordinal = 2, require = 0, remap = false)
   private double livingwind$applyLeafWindZ(double movementZ) {
      if (this.livingwind$shouldReplaceWind() && !((WindParticleAccess)this).livingwind$isOnGround()) {
         Particle particle = (Particle)this;
         ResourceLocation id = ((WindParticleAccess)particle).livingwind$getParticleType();
         return movementZ + ParticleWindFilter.offsetZ(id, particle);
      } else {
         return movementZ;
      }
   }
}
